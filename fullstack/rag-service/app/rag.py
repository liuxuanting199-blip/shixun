from __future__ import annotations

import hashlib
import re
from collections import defaultdict
from typing import Any

from .config import Settings
from .providers import ModelProvider
from .schemas import Citation, IngestRequest, IngestResponse, RetrieveRequest, RetrieveResponse
from .stores import SearchStores


class RagService:
    def __init__(self, settings: Settings, provider: ModelProvider, stores: SearchStores):
        self.settings = settings
        self.provider = provider
        self.stores = stores

    async def ingest(self, request: IngestRequest) -> IngestResponse:
        self.stores.ensure_indexes()
        pending: list[dict[str, Any]] = []
        for document in request.documents:
            if request.replace_document_versions:
                self.stores.delete_document(document.document_id)
            for index, text in enumerate(self._split(document.text)):
                digest = hashlib.sha256(
                    f"{document.document_id}:{document.version}:{index}:{text}".encode("utf-8")
                ).hexdigest()
                pending.append({
                    "chunk_id": digest,
                    "document_id": document.document_id,
                    "version": document.version,
                    "title": document.title,
                    "text": text,
                    "language": document.language,
                    "source_type": document.source_type,
                    "story_id": document.story_id,
                    "chapter_id": document.chapter_id,
                    "license_code": document.license_code,
                    **document.metadata,
                })
        vectors = await self.provider.embed([chunk["text"] for chunk in pending])
        for chunk, vector in zip(pending, vectors, strict=True):
            chunk["vector"] = vector
        if pending:
            self.stores.index_chunks(pending)
        return IngestResponse(
            documents=len(request.documents),
            chunks=len(pending),
            embedding_model=self.settings.embedding_model if self.settings.ai_api_key else "development-hash",
        )

    async def retrieve(self, request: RetrieveRequest) -> RetrieveResponse:
        self.stores.ensure_indexes()
        vector = (await self.provider.embed([request.query]))[0]
        milvus_filters = [f'language == "{request.language}"']
        es_filters: list[dict[str, Any]] = [{"term": {"language": request.language}}]
        if request.story_id is not None:
            es_filters.append({"term": {"story_id": request.story_id}})
            milvus_filters.append(f"story_id == {request.story_id}")
        if request.chapter_id is not None:
            es_filters.append({"term": {"chapter_id": request.chapter_id}})
            milvus_filters.append(f"chapter_id == {request.chapter_id}")
        candidate_count = max(request.top_k * 3, 12)
        semantic = self.stores.vector_search(vector, candidate_count, " and ".join(milvus_filters))
        lexical = [] if self.settings.retrieval_mode == "milvus_lite" else self.stores.lexical_search(
            request.query, candidate_count, es_filters,
        )
        fused = self._select_results(self.settings.retrieval_mode, semantic, lexical, request.top_k)
        warnings = []
        if not self.settings.ai_api_key:
            warnings.append("Development hash embeddings are active; configure AI_API_KEY before production.")
        return RetrieveResponse(
            query=request.query,
            retrieval_mode=self.settings.retrieval_mode,
            citations=[Citation(**row) for row in fused],
            warnings=warnings,
        )

    def _split(self, text: str) -> list[str]:
        paragraphs = [part.strip() for part in re.split(r"\n\s*\n", text) if part.strip()]
        chunks: list[str] = []
        current = ""
        for paragraph in paragraphs:
            candidate = f"{current}\n\n{paragraph}".strip()
            if len(candidate) <= self.settings.chunk_size:
                current = candidate
                continue
            if current:
                chunks.append(current)
            prefix = current[-self.settings.chunk_overlap:] if current else ""
            current = f"{prefix} {paragraph}".strip()
            while len(current) > self.settings.chunk_size:
                chunks.append(current[: self.settings.chunk_size])
                current = current[self.settings.chunk_size - self.settings.chunk_overlap :]
        if current:
            chunks.append(current)
        return chunks or [text[: self.settings.chunk_size]]

    @staticmethod
    def _rrf(*rankings: list[dict[str, Any]], k: int = 60) -> list[dict[str, Any]]:
        scores: dict[str, float] = defaultdict(float)
        items: dict[str, dict[str, Any]] = {}
        for ranking in rankings:
            for rank, row in enumerate(ranking, start=1):
                chunk_id = str(row["chunk_id"])
                scores[chunk_id] += 1.0 / (k + rank)
                items[chunk_id] = row
        return [
            {**items[chunk_id], "score": score}
            for chunk_id, score in sorted(scores.items(), key=lambda pair: pair[1], reverse=True)
        ]

    @staticmethod
    def _select_results(
        retrieval_mode: str,
        semantic: list[dict[str, Any]],
        lexical: list[dict[str, Any]],
        top_k: int,
    ) -> list[dict[str, Any]]:
        if retrieval_mode == "milvus_lite":
            return semantic[:top_k]
        return RagService._rrf(lexical, semantic)[:top_k]

