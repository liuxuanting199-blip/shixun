from app.config import Settings
from app.rag import RagService


class ProviderStub:
    pass


class StoreStub:
    pass


def service(chunk_size: int = 80, overlap: int = 10) -> RagService:
    settings = Settings(chunk_size=chunk_size, chunk_overlap=overlap)
    return RagService(settings, ProviderStub(), StoreStub())


def test_split_preserves_short_paragraphs() -> None:
    result = service()._split("First paragraph.\n\nSecond paragraph.")
    assert result == ["First paragraph.\n\nSecond paragraph."]


def test_split_limits_chunk_size() -> None:
    result = service(chunk_size=40, overlap=5)._split("word " * 40)
    assert len(result) > 1
    assert all(len(chunk) <= 40 for chunk in result)


def test_rrf_rewards_items_found_by_both_retrievers() -> None:
    lexical = [{"chunk_id": "shared", "text": "a"}, {"chunk_id": "lexical", "text": "b"}]
    semantic = [{"chunk_id": "shared", "text": "a"}, {"chunk_id": "semantic", "text": "c"}]
    ranked = RagService._rrf(lexical, semantic)
    assert ranked[0]["chunk_id"] == "shared"
    assert ranked[0]["score"] > ranked[1]["score"]


def test_lite_result_selection_uses_semantic_results_without_rrf() -> None:
    semantic = [{"chunk_id": "semantic", "text": "Lite result"}]
    lexical = [{"chunk_id": "lexical", "text": "ES result"}]

    result = RagService._select_results("milvus_lite", semantic, lexical, top_k=1)

    assert result == semantic
