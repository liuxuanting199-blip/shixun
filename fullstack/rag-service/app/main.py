import re
import logging
from contextlib import asynccontextmanager

import httpx
from fastapi import Depends, FastAPI, File, Form, HTTPException, Request, UploadFile
from fastapi.exceptions import RequestValidationError
from fastapi.responses import JSONResponse, Response

from .config import get_settings
from .providers import ModelProvider
from .rag import RagService
from .schemas import IngestRequest, IngestResponse, PronunciationResponse, RetrieveRequest, RetrieveResponse
from .security import require_service_token
from .stores import SearchStores

settings = get_settings()
logger = logging.getLogger("lexical_spark_rag")
provider = ModelProvider(settings)
stores: SearchStores | None = None
rag: RagService | None = None


def get_rag_service() -> RagService:
    """Initialize retrieval infrastructure only when a RAG route needs it.

    Speech recognition and synthesis do not use Elasticsearch or Milvus, so
    those databases must not prevent the audio API from starting.
    """
    global stores, rag
    if rag is None:
        stores = SearchStores(settings)
        rag = RagService(settings, provider, stores)
    return rag


@asynccontextmanager
async def lifespan(_: FastAPI):
    yield
    await provider.close()


app = FastAPI(title="Lexical Spark RAG Service", version="1.0.0", lifespan=lifespan)


@app.exception_handler(RequestValidationError)
async def validation_exception_handler(_: Request, exc: RequestValidationError) -> JSONResponse:
    # A 422 means request shape validation failed before any model call.  Keep
    # details in the local service log so Java/frontend requests can be fixed
    # without exposing secrets or request bodies.
    logger.warning("Request validation failed: %s", exc.errors())
    return JSONResponse(status_code=422, content={"detail": exc.errors()})


@app.get("/health")
def health() -> dict:
    if stores is None:
        dependencies = {"elasticsearch": False, "milvus": False}
    else:
        try:
            dependencies = stores.health()
        except Exception:
            dependencies = {"elasticsearch": False, "milvus": False}
    return {
        "status": "ok" if all(dependencies.values()) else "degraded",
        "dependencies": dependencies,
        # Safe, non-secret runtime diagnostics. These values prove which model
        # names the current Uvicorn process actually loaded at startup.
        "models": {
            "embedding": settings.embedding_model,
            "asr": settings.asr_model,
            "tts": settings.tts_model,
            "tts_voice": settings.tts_voice,
        },
        "ai_configured": bool(settings.ai_api_key),
    }


@app.post("/v1/ingest", response_model=IngestResponse, dependencies=[Depends(require_service_token)])
async def ingest(request: IngestRequest) -> IngestResponse:
    try:
        return await get_rag_service().ingest(request)
    except Exception as exc:
        logger.warning("Ingestion failed: %s", type(exc).__name__)
        raise HTTPException(status_code=502, detail="ingestion dependency failed") from exc


@app.post("/v1/retrieve", response_model=RetrieveResponse, dependencies=[Depends(require_service_token)])
async def retrieve(request: RetrieveRequest) -> RetrieveResponse:
    try:
        return await get_rag_service().retrieve(request)
    except Exception as exc:
        logger.warning("Retrieval failed: %s", type(exc).__name__)
        raise HTTPException(status_code=502, detail="retrieval dependency failed") from exc


@app.post("/v1/speech/transcribe", response_model=PronunciationResponse,
          dependencies=[Depends(require_service_token)])
async def transcribe(
    audio: UploadFile = File(...),
    reference: str = Form(default=""),
    language: str = Form(default="en"),
) -> PronunciationResponse:
    try:
        transcript = await provider.transcribe(audio, language)
    except httpx.HTTPError as exc:
        logger.warning("ASR provider connection failed: %s", type(exc).__name__)
        raise HTTPException(status_code=502, detail="ASR provider connection failed") from exc
    ref_words = re.findall(r"[a-z']+", reference.lower())
    actual_words = re.findall(r"[a-z']+", transcript.lower())
    ref_set, actual_set = set(ref_words), set(actual_words)
    matched = len(ref_set & actual_set)
    accuracy = round(100 * matched / max(1, len(ref_set)))
    if accuracy >= 90:
        level, recommendation = "优秀", "发音与目标文本高度一致，可以继续练习语调和连读。"
    elif accuracy >= 75:
        level, recommendation = "流利", "整体清晰，请重点复练标出的漏词。"
    elif accuracy >= 60:
        level, recommendation = "可理解", "建议放慢语速，逐句跟读后再次录音。"
    else:
        level, recommendation = "练习中", "先把句子拆成短语，听一句、跟读一句。"
    return PronunciationResponse(
        transcript=transcript,
        reference=reference,
        accuracy=accuracy,
        missing_words=sorted(ref_set - actual_set),
        extra_words=sorted(actual_set - ref_set),
        # This score is transcript similarity, not phoneme-level assessment.
        # A configured AIoral adapter should replace it for production scoring.
        provider="dashscope-qwen-asr-transcript-similarity",
        level=level,
        recommendation=recommendation,
        assessment_type="basic_transcript_match",
        # These metrics are explicitly based on ASR transcript comparison, not
        # acoustic/phoneme inference. Keep unavailable dimensions null rather
        # than fabricating a premium pronunciation report.
        dimensions={
            "transcriptMatch": accuracy,
            "completeness": accuracy,
            "fluency": None,
            "speechRateWpm": None,
            "stressIntonation": None,
            "pronunciationAccuracy": None,
        },
        evidence_available=False,
        limitations=[
            "当前为转写文本匹配基础评测，不能判断音素、重音或语调。",
            "接入专业发音评测供应商后才会返回音素级证据和流利度指标。",
        ],
    )


@app.post("/v1/speech/tts", dependencies=[Depends(require_service_token)])
async def tts(text: str = Form(...), voice: str | None = Form(default=None), speed: float = Form(default=1.0)) -> Response:
    if not text.strip() or len(text) > 5000:
        raise HTTPException(status_code=400, detail="text must contain 1-5000 characters")
    try:
        audio = await provider.synthesize(text, voice, speed)
    except httpx.HTTPError as exc:
        logger.warning("TTS provider connection failed: %s", type(exc).__name__)
        raise HTTPException(status_code=502, detail="TTS provider connection failed") from exc
    return Response(content=audio.data, media_type=audio.media_type, headers={"X-AI-Provider": audio.provider})

