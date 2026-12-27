from functools import lru_cache
from typing import Literal

from pydantic import Field
from pydantic_settings import BaseSettings, SettingsConfigDict


class Settings(BaseSettings):
    # Secrets are intentionally read from the process/system environment only.
    # Do not load a project .env file in production or local IDE runs.
    model_config = SettingsConfigDict(extra="ignore")

    app_name: str = "lexical-spark-rag"
    environment: str = "development"
    service_token: str = Field(default="", alias="RAG_SERVICE_TOKEN")

    retrieval_mode: Literal["hybrid", "milvus_lite"] = Field(default="hybrid", alias="RETRIEVAL_MODE")
    milvus_uri: str = Field(default="http://localhost:19530", alias="MILVUS_URI")
    milvus_lite_path: str = Field(default="/data/milvus/lexical_spark.db", alias="MILVUS_LITE_PATH")
    milvus_collection: str = Field(default="lexical_spark_chunks", alias="MILVUS_COLLECTION")
    elasticsearch_url: str = Field(default="http://localhost:9200", alias="ELASTICSEARCH_URL")
    elasticsearch_index: str = Field(default="lexical_spark_content", alias="ELASTICSEARCH_INDEX")
    # Remote Elasticsearch deployments usually require either an API key or
    # basic authentication. Leave all three values empty for the local Docker
    # Elasticsearch service, which intentionally has security disabled.
    elasticsearch_api_key: str = Field(default="", alias="ELASTICSEARCH_API_KEY")
    elasticsearch_username: str = Field(default="", alias="ELASTICSEARCH_USERNAME")
    elasticsearch_password: str = Field(default="", alias="ELASTICSEARCH_PASSWORD")

    # A local Milvus Standalone instance needs no token. Managed services such
    # as Zilliz Cloud authenticate requests with an API key/token.
    milvus_token: str = Field(default="", alias="MILVUS_TOKEN")
    milvus_db_name: str = Field(default="default", alias="MILVUS_DB_NAME")

    ai_api_key: str = Field(default="", alias="AI_API_KEY")
    ai_base_url: str = Field(default="https://api.openai.com", alias="AI_BASE_URL")
    dashscope_base_url: str = Field(default="https://dashscope.aliyuncs.com", alias="DASHSCOPE_BASE_URL")
    embedding_model: str = Field(default="text-embedding-3-small", alias="AI_EMBEDDING_MODEL")
    embedding_dimension: int = Field(default=1536, alias="AI_EMBEDDING_DIMENSION")
    embedding_batch_size: int = Field(default=10, ge=1, le=10, alias="AI_EMBEDDING_BATCH_SIZE")
    asr_model: str = Field(default="qwen3-asr-flash", alias="AI_ASR_MODEL")
    tts_model: str = Field(default="cosyvoice-v3-flash", alias="AI_TTS_MODEL")
    tts_voice: str = Field(default="longanyang", alias="AI_TTS_VOICE")

    chunk_size: int = 700
    chunk_overlap: int = 120
    request_timeout_seconds: float = 45.0


@lru_cache
def get_settings() -> Settings:
    return Settings()

