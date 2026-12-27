from typing import Any, Literal

from pydantic import BaseModel, ConfigDict, Field
from pydantic.alias_generators import to_camel


class ApiModel(BaseModel):
    model_config = ConfigDict(alias_generator=to_camel, populate_by_name=True)


class SourceDocument(ApiModel):
    document_id: str = Field(min_length=1, max_length=128)
    version: str = Field(min_length=1, max_length=64)
    title: str = Field(min_length=1, max_length=255)
    text: str = Field(min_length=1)
    source_type: str = Field(default="chapter", max_length=30)
    story_id: int | None = None
    chapter_id: int | None = None
    language: str = Field(default="en", max_length=10)
    license_code: str | None = Field(default=None, max_length=100)
    metadata: dict[str, Any] = Field(default_factory=dict)


class IngestRequest(ApiModel):
    documents: list[SourceDocument] = Field(min_length=1, max_length=100)
    replace_document_versions: bool = True


class IngestResponse(ApiModel):
    documents: int
    chunks: int
    embedding_model: str


class RetrieveRequest(ApiModel):
    query: str = Field(min_length=1, max_length=2000)
    top_k: int = Field(default=6, ge=1, le=20)
    story_id: int | None = None
    chapter_id: int | None = None
    language: str = Field(default="en", max_length=10)


class Citation(ApiModel):
    chunk_id: str
    document_id: str
    version: str
    title: str
    text: str
    score: float
    source_type: str
    story_id: int | None = None
    chapter_id: int | None = None
    license_code: str | None = None


class RetrieveResponse(ApiModel):
    query: str
    retrieval_mode: Literal["hybrid", "milvus_lite"] = "hybrid"
    citations: list[Citation]
    warnings: list[str] = Field(default_factory=list)


class PronunciationResponse(ApiModel):
    transcript: str
    reference: str
    accuracy: int
    missing_words: list[str]
    extra_words: list[str]
    provider: str
    level: str
    recommendation: str
    assessment_type: Literal["basic_transcript_match", "professional_pronunciation"] = "basic_transcript_match"
    dimensions: dict[str, int | float | None] = Field(default_factory=dict)
    evidence_available: bool = False
    limitations: list[str] = Field(default_factory=list)

