import importlib
import sys

import pytest


def test_speech_api_can_start_without_connecting_search_databases(
    monkeypatch: pytest.MonkeyPatch,
) -> None:
    """ASR/TTS must remain available when Milvus is offline."""

    def reject_eager_connection(*_args: object, **_kwargs: object) -> None:
        raise AssertionError("search database connected during API startup")

    monkeypatch.setattr("app.stores.MilvusClient", reject_eager_connection)
    sys.modules.pop("app.main", None)

    module = importlib.import_module("app.main")

    assert module.app.title == "Lexical Spark RAG Service"
