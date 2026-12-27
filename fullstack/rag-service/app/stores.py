from __future__ import annotations

import hashlib
from threading import Lock
from typing import Any

from elasticsearch import Elasticsearch, helpers
from pymilvus import MilvusClient

from .config import Settings


class SearchStores:
    def __init__(self, settings: Settings):
        self.settings = settings
        self._is_lite = settings.retrieval_mode == "milvus_lite"
        self._write_lock = Lock()
        if self._is_lite:
            self.es = None
            self.milvus = MilvusClient(settings.milvus_lite_path)
        else:
            self.es = Elasticsearch(settings.elasticsearch_url, **self._elasticsearch_options(settings))
            milvus_options: dict[str, Any] = {
                "uri": settings.milvus_uri,
                "db_name": settings.milvus_db_name,
            }
            if settings.milvus_token:
                milvus_options["token"] = settings.milvus_token
            self.milvus = MilvusClient(**milvus_options)

    @staticmethod
    def _elasticsearch_options(settings: Settings) -> dict[str, Any]:
        """Build non-secret client options for local or managed Elasticsearch."""
        options: dict[str, Any] = {"request_timeout": 20}
        if settings.elasticsearch_api_key:
            options["api_key"] = settings.elasticsearch_api_key
        elif settings.elasticsearch_username and settings.elasticsearch_password:
            options["basic_auth"] = (
                settings.elasticsearch_username,
                settings.elasticsearch_password,
            )
        return options

    def ensure_indexes(self) -> None:
        if self.es is not None and not self.es.indices.exists(index=self.settings.elasticsearch_index):
            self.es.indices.create(
                index=self.settings.elasticsearch_index,
                mappings={
                    "properties": {
                        "chunk_id": {"type": "keyword"},
                        "document_id": {"type": "keyword"},
                        "version": {"type": "keyword"},
                        "title": {"type": "text"},
                        "text": {"type": "text"},
                        "language": {"type": "keyword"},
                        "source_type": {"type": "keyword"},
                        "story_id": {"type": "long"},
                        "chapter_id": {"type": "long"},
                        "license_code": {"type": "keyword"},
                    }
                },
            )
        if not self.milvus.has_collection(self.settings.milvus_collection):
            self.milvus.create_collection(
                collection_name=self.settings.milvus_collection,
                dimension=self.settings.embedding_dimension,
                metric_type="COSINE",
                consistency_level="Bounded",
            )

    def delete_document(self, document_id: str) -> None:
        if self.es is not None:
            query = {"bool": {"filter": [{"term": {"document_id": document_id}}]}}
            self.es.delete_by_query(index=self.settings.elasticsearch_index, query=query, conflicts="proceed", refresh=True)
        safe_document = document_id.replace('"', '\\"')
        self.milvus.delete(
            collection_name=self.settings.milvus_collection,
            filter=f'document_id == "{safe_document}"',
        )

    def index_chunks(self, chunks: list[dict[str, Any]]) -> None:
        with self._write_lock:
            if self.es is not None:
                helpers.bulk(
                    self.es,
                    ({
                        "_op_type": "index",
                        "_index": self.settings.elasticsearch_index,
                        "_id": chunk["chunk_id"],
                        "_source": {key: value for key, value in chunk.items() if key != "vector"},
                    } for chunk in chunks),
                    refresh=True,
                )
            self.milvus.insert(
                collection_name=self.settings.milvus_collection,
                data=[{
                    "id": self.numeric_id(chunk["chunk_id"]),
                    "vector": chunk["vector"],
                    **{key: value for key, value in chunk.items() if key != "vector"},
                } for chunk in chunks],
            )

    def lexical_search(self, query: str, top_k: int, filters: list[dict[str, Any]]) -> list[dict[str, Any]]:
        if self.es is None:
            return []
        response = self.es.search(
            index=self.settings.elasticsearch_index,
            size=top_k,
            query={"bool": {
                "must": [{"multi_match": {"query": query, "fields": ["title^2", "text"]}}],
                "filter": filters,
            }},
        )
        return [{**hit["_source"], "score": float(hit["_score"] or 0)} for hit in response["hits"]["hits"]]

    def vector_search(self, vector: list[float], top_k: int, filter_expression: str) -> list[dict[str, Any]]:
        rows = self.milvus.search(
            collection_name=self.settings.milvus_collection,
            data=[vector],
            limit=top_k,
            filter=filter_expression,
            output_fields=["chunk_id", "document_id", "version", "title", "text", "source_type",
                           "story_id", "chapter_id", "license_code"],
        )[0]
        return [{**row.get("entity", {}), "score": float(row.get("distance", 0))} for row in rows]

    def health(self) -> dict[str, bool]:
        if self.es is None:
            return {"milvus": bool(self.milvus.list_collections() is not None)}
        return {
            "elasticsearch": bool(self.es.ping()),
            "milvus": bool(self.milvus.list_collections() is not None),
        }

    @staticmethod
    def numeric_id(chunk_id: str) -> int:
        return int.from_bytes(hashlib.sha256(chunk_id.encode("utf-8")).digest()[:8], "big") & ((1 << 63) - 1)

