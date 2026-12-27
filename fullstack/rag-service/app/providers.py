import hashlib
import base64
import math
import re
from dataclasses import dataclass

import httpx
from fastapi import HTTPException, UploadFile, status
from tenacity import retry, stop_after_attempt, wait_exponential

from .config import Settings


@dataclass(frozen=True)
class AudioPayload:
    data: bytes
    media_type: str
    provider: str


def build_asr_options(language: str | None) -> dict[str, object]:
    options: dict[str, object] = {"enable_itn": True}
    if language and language.lower() not in {"auto", "automatic"}:
        options["language"] = language
    return options


class ModelProvider:
    """DashScope provider: OpenAI-compatible text/embedding plus native audio APIs.

    The deterministic embedding fallback exists only so local infrastructure can be
    smoke-tested without a paid key. Production must configure AI_API_KEY.
    """

    def __init__(self, settings: Settings):
        self.settings = settings
        self._client: httpx.AsyncClient | None = None

    def _client_instance(self) -> httpx.AsyncClient:
        """Create the HTTP client only when a configured provider is called."""
        if self._client is None:
            self._client = httpx.AsyncClient(
                base_url=self.settings.ai_base_url.rstrip("/"),
                timeout=self.settings.request_timeout_seconds,
                # IDE processes can inherit HTTP_PROXY/HTTPS_PROXY from Windows or
                # proxy tools.  DashScope is an explicitly configured upstream, so
                # silently routing it through an unrelated system proxy makes every
                # AI capability fail during the TLS handshake.
                trust_env=False,
            )
        return self._client

    async def embed(self, texts: list[str]) -> list[list[float]]:
        if not self.settings.ai_api_key:
            return [self._development_embedding(text) for text in texts]
        vectors: list[list[float]] = []
        batch_size = self.settings.embedding_batch_size
        for start in range(0, len(texts), batch_size):
            vectors.extend(await self._embed_batch(texts[start:start + batch_size]))
        return vectors

    @retry(
        stop=stop_after_attempt(3),
        wait=wait_exponential(multiplier=0.5, min=0.5, max=4),
        reraise=True,
    )
    async def _embed_batch(self, texts: list[str]) -> list[list[float]]:
        response = await self._client_instance().post(
            "/v1/embeddings",
            headers=self._headers(),
            json={"model": self.settings.embedding_model, "input": texts},
        )
        response.raise_for_status()
        rows = sorted(response.json()["data"], key=lambda row: row["index"])
        vectors = [row["embedding"] for row in rows]
        if vectors and len(vectors[0]) != self.settings.embedding_dimension:
            raise RuntimeError(
                f"Embedding dimension mismatch: configured={self.settings.embedding_dimension}, "
                f"provider={len(vectors[0])}"
            )
        return vectors

    async def transcribe(self, audio: UploadFile, language: str = "en") -> str:
        self._require_key("ASR")
        content = await audio.read()
        # qwen-audio ASR is exposed through DashScope's OpenAI-compatible
        # chat endpoint, not OpenAI's /audio/transcriptions endpoint.
        mime_type = audio.content_type or "audio/webm"
        data_url = "data:" + mime_type + ";base64," + base64.b64encode(content).decode("ascii")
        asr_options = build_asr_options(language)
        response = await self._client_instance().post(
            "/v1/chat/completions",
            headers=self._headers(),
            json={
                "model": self.settings.asr_model,
                "messages": [{"role": "user", "content": [{
                    "type": "input_audio",
                    "input_audio": {"data": data_url},
                }]}],
                "stream": False,
                "asr_options": asr_options,
            },
        )
        self._raise_provider_error(response, "ASR")
        content = response.json().get("choices", [{}])[0].get("message", {}).get("content", "")
        if isinstance(content, list):
            content = "".join(str(part.get("text", "")) for part in content if isinstance(part, dict))
        transcript = str(content).strip()
        if not transcript:
            raise HTTPException(status_code=status.HTTP_502_BAD_GATEWAY, detail="ASR provider returned empty transcript")
        return transcript

    async def synthesize(self, text: str, voice: str | None = None, speed: float = 1.0) -> AudioPayload:
        self._require_key("TTS")
        # DashScope TTS uses its native SpeechSynthesizer endpoint.  It returns a
        # temporary audio URL which is then downloaded server-side so the API key
        # and provider URL never reach the browser.
        response = await self._client_instance().post(
            self.settings.dashscope_base_url.rstrip("/") + "/api/v1/services/audio/tts/SpeechSynthesizer",
            headers=self._headers(),
            json={
                "model": self.settings.tts_model,
                "input": {
                    "text": text,
                    "voice": voice or self.settings.tts_voice,
                    "format": "mp3",
                    "rate": max(0.5, min(2.0, speed)),
                },
            },
        )
        self._raise_provider_error(response, "TTS")
        payload = response.json()
        audio_url = payload.get("output", {}).get("audio", {}).get("url")
        if not audio_url:
            raise HTTPException(status_code=status.HTTP_502_BAD_GATEWAY, detail="TTS provider returned no audio URL")
        audio_response = await self._client_instance().get(audio_url)
        self._raise_provider_error(audio_response, "TTS audio download")
        return AudioPayload(audio_response.content, audio_response.headers.get("content-type", "audio/mpeg"), "dashscope-tts")

    async def close(self) -> None:
        if self._client is not None:
            await self._client.aclose()
            self._client = None

    def _headers(self) -> dict[str, str]:
        return {"Authorization": f"Bearer {self.settings.ai_api_key}"}

    @staticmethod
    def _raise_provider_error(response: httpx.Response, capability: str) -> None:
        if response.is_success:
            return
        try:
            body = response.json()
            error = body.get("error", {}) if isinstance(body, dict) else {}
            provider_message = body.get("message") if isinstance(body, dict) else ""
            provider_message = provider_message or (error.get("message") if isinstance(error, dict) else "")
        except ValueError:
            provider_message = response.text[:300]
        raise HTTPException(
            status_code=status.HTTP_502_BAD_GATEWAY,
            detail=f"{capability} provider failed ({response.status_code}): {provider_message or 'unknown provider error'}",
        )

    def _require_key(self, capability: str) -> None:
        if not self.settings.ai_api_key:
            raise HTTPException(
                status_code=status.HTTP_503_SERVICE_UNAVAILABLE,
                detail=f"{capability} provider is not configured",
            )

    def _development_embedding(self, text: str) -> list[float]:
        vector = [0.0] * self.settings.embedding_dimension
        for token in re.findall(r"[a-z0-9']+", text.lower()):
            digest = hashlib.sha256(token.encode("utf-8")).digest()
            index = int.from_bytes(digest[:4], "big") % len(vector)
            vector[index] += -1.0 if digest[4] & 1 else 1.0
        norm = math.sqrt(sum(value * value for value in vector)) or 1.0
        return [value / norm for value in vector]

