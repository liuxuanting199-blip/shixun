package com.lexical.spark.service;

import com.lexical.spark.entity.Chapter;
import com.lexical.spark.entity.Story;
import com.lexical.spark.exception.BusinessException;
import com.lexical.spark.repository.ChapterRepository;
import com.lexical.spark.repository.StoryRepository;
import org.springframework.stereotype.Service;
import org.springframework.jdbc.core.JdbcTemplate;

import java.time.ZoneOffset;
import java.util.List;
import java.util.Map;

@Service
public class ContentIndexingService {
    private final ChapterRepository chapterRepository;
    private final StoryRepository storyRepository;
    private final RagClient ragClient;
    private final JdbcTemplate jdbcTemplate;

    public ContentIndexingService(ChapterRepository chapterRepository,
                                  StoryRepository storyRepository,
                                  RagClient ragClient,
                                  JdbcTemplate jdbcTemplate) {
        this.chapterRepository = chapterRepository;
        this.storyRepository = storyRepository;
        this.ragClient = ragClient;
        this.jdbcTemplate = jdbcTemplate;
    }

    public RagClient.IngestResponse indexChapter(Long chapterId) {
        Chapter chapter = chapterRepository.findById(chapterId)
                .orElseThrow(() -> BusinessException.notFound("章节不存在"));
        if (chapter.getStatus() != 2) throw BusinessException.badRequest("只能索引已发布章节");
        Story story = storyRepository.findById(chapter.getStoryId())
                .orElseThrow(() -> BusinessException.notFound("故事不存在"));
        RagClient.IngestResponse response = ragClient.ingest(List.of(toDocument(story, chapter)));
        markIndexed(chapter.getId(), response.embeddingModel());
        return response;
    }

    public RagClient.IngestResponse indexAllPublished() {
        List<RagClient.SourceDocument> documents = chapterRepository.findAll().stream()
                .filter(chapter -> chapter.getStatus() == 2)
                .limit(500)
                .map(chapter -> storyRepository.findById(chapter.getStoryId())
                        .filter(story -> story.getStatus() == 2)
                        .map(story -> toDocument(story, chapter))
                        .orElse(null))
                .filter(java.util.Objects::nonNull)
                .toList();
        int chunks = 0;
        String embeddingModel = "";
        for (int start = 0; start < documents.size(); start += 100) {
            RagClient.IngestResponse response = ragClient.ingest(
                    documents.subList(start, Math.min(start + 100, documents.size())));
            chunks += response.chunks();
            embeddingModel = response.embeddingModel();
        }
        for (RagClient.SourceDocument document : documents) {
            if (document.chapterId() != null) markIndexed(document.chapterId(), embeddingModel);
        }
        return new RagClient.IngestResponse(documents.size(), chunks, embeddingModel);
    }

    private RagClient.SourceDocument toDocument(Story story, Chapter chapter) {
        String text = chapter.getReadingContentEn();
        if (text == null || text.isBlank()) throw BusinessException.badRequest("章节英文正文为空");
        String version = chapter.getUpdatedAt() == null
                ? "1"
                : Long.toString(chapter.getUpdatedAt().toInstant(ZoneOffset.UTC).toEpochMilli());
        return new RagClient.SourceDocument(
                "chapter-" + chapter.getId(), version,
                story.getTitle() + " · " + chapter.getTitle(), text, "chapter",
                story.getId(), chapter.getId(), "en", "platform-owned",
                Map.of("cefrLevel", story.getCefrLevel(), "category", story.getCategory())
        );
    }

    private void markIndexed(Long chapterId, String embeddingModel) {
        jdbcTemplate.update("""
                UPDATE content_versions SET index_status = 'indexed', embedding_model = ?
                WHERE chapter_id = ? ORDER BY id DESC LIMIT 1
                """, embeddingModel, chapterId);
    }
}
