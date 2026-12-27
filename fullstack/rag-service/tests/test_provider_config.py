import pytest

from app.config import Settings
from app.providers import ModelProvider, build_asr_options
from app.stores import SearchStores


def test_dashscope_audio_defaults_are_safe_for_the_platform() -> None:
    settings = Settings()
    assert settings.embedding_dimension == 1536
    assert settings.asr_model == "qwen3-asr-flash"
    assert settings.tts_model == "cosyvoice-v3-flash"
    assert settings.tts_voice == "longanyang"


def test_settings_do_not_read_project_env_file(monkeypatch: pytest.MonkeyPatch) -> None:
    monkeypatch.delenv("AI_API_KEY", raising=False)
    assert Settings().ai_api_key == ""


def test_asr_auto_language_lets_provider_detect_chinese_or_english() -> None:
    assert build_asr_options("auto") == {"enable_itn": True}
    assert build_asr_options("en") == {"enable_itn": True, "language": "en"}


@pytest.mark.asyncio
async def test_asr_requires_a_key_before_calling_provider() -> None:
    provider = ModelProvider(Settings(ai_api_key=""))
    try:
        with pytest.raises(Exception, match="ASR provider is not configured"):
            await provider.transcribe(None)  # type: ignore[arg-type]
    finally:
        await provider.close()


def test_remote_store_credentials_are_forwarded_without_connecting(monkeypatch: pytest.MonkeyPatch) -> None:
    captured: dict[str, object] = {}

    class FakeElasticsearch:
        def __init__(self, url: str, **kwargs: object) -> None:
            captured["es_url"] = url
            captured["es_options"] = kwargs

    class FakeMilvusClient:
        def __init__(self, **kwargs: object) -> None:
            captured["milvus_options"] = kwargs

    monkeypatch.setattr("app.stores.Elasticsearch", FakeElasticsearch)
    monkeypatch.setattr("app.stores.MilvusClient", FakeMilvusClient)

    SearchStores(Settings(
        ELASTICSEARCH_URL="https://example.es.io",
        ELASTICSEARCH_API_KEY="es-api-key",
        MILVUS_URI="https://example.zillizcloud.com",
        MILVUS_TOKEN="milvus-token",
        MILVUS_DB_NAME="lexical_spark",
    ))

    assert captured["es_url"] == "https://example.es.io"
    assert captured["es_options"] == {"request_timeout": 20, "api_key": "es-api-key"}
    assert captured["milvus_options"] == {
        "uri": "https://example.zillizcloud.com",
        "token": "milvus-token",
        "db_name": "lexical_spark",
    }


def test_lite_store_uses_only_its_local_milvus_path(monkeypatch: pytest.MonkeyPatch) -> None:
    captured: dict[str, object] = {}

    class FakeMilvusClient:
        def __init__(self, uri: str, **kwargs: object) -> None:
            captured["uri"] = uri
            captured["options"] = kwargs

    def unexpected_elasticsearch(*_args: object, **_kwargs: object) -> None:
        raise AssertionError("Lite mode must not create an Elasticsearch client")

    monkeypatch.setattr("app.stores.MilvusClient", FakeMilvusClient)
    monkeypatch.setattr("app.stores.Elasticsearch", unexpected_elasticsearch)

    SearchStores(Settings(
        RETRIEVAL_MODE="milvus_lite",
        MILVUS_LITE_PATH="/data/milvus/lexical_spark.db",
    ))

    assert captured == {
        "uri": "/data/milvus/lexical_spark.db",
        "options": {},
    }
