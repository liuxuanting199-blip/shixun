from pathlib import Path


ROOT = Path(__file__).resolve().parents[2]


def test_lite_compose_only_publishes_the_web_port_and_uses_local_vector_storage() -> None:
    compose = (ROOT / "docker-compose.lite.yml").read_text(encoding="utf-8")

    assert "  mysql:" in compose
    assert "  backend:" in compose
    assert "  rag:" in compose
    assert "  web:" in compose
    assert "  elasticsearch:" not in compose
    assert "  redis:" not in compose
    assert "  minio:" not in compose
    assert "  etcd:" not in compose
    assert "  milvus:" not in compose
    assert "RETRIEVAL_MODE: milvus_lite" in compose
    assert "MILVUS_LITE_PATH: /data/milvus/lexical_spark.db" in compose
    assert '"80:80"' in compose
    assert '"3000:3000"' not in compose
    assert '"8000:8000"' not in compose
    assert '"3306:3306"' not in compose
    assert "milvus-lite-data:" in compose


def test_lite_compose_passes_browser_digital_human_settings_only_at_web_build_time() -> None:
    compose = (ROOT / "docker-compose.lite.yml").read_text(encoding="utf-8")
    dockerfile = (ROOT / "docker" / "frontend.Dockerfile").read_text(encoding="utf-8")
    env_example = (ROOT / "docker" / "lite.env.example").read_text(encoding="utf-8")

    for name in (
        "VITE_BAIDU_DH_TOKEN",
        "VITE_BAIDU_DH_FIGURE_ID",
        "VITE_BAIDU_DH_TTS_PERSON",
        "VITE_BAIDU_DH_BACKGROUND_URL",
        "VITE_BAIDU_DH_DEBUGGER",
    ):
        assert f"{name}: ${{{name}:-}}" in compose
        assert f"ARG {name}" in dockerfile
        assert f"ENV {name}=${{{name}}}" in dockerfile
        assert f"{name}=" in env_example


def test_lite_runbook_references_lite_compose_without_heavy_runtime_services() -> None:
    runbook = (ROOT / "docs" / "guides" / "LITE_ECS_DEPLOYMENT.md").read_text(encoding="utf-8")

    assert "docker-compose.lite.yml" in runbook
    assert "Elasticsearch、Redis、etcd、MinIO、Milvus Standalone" in runbook


def test_nginx_delegates_microphone_only_to_baidu_digital_human() -> None:
    nginx = (ROOT / "docker" / "nginx.conf").read_text(encoding="utf-8")

    assert 'microphone=(self \\"https://open.xiling.baidu.com\\")' in nginx
