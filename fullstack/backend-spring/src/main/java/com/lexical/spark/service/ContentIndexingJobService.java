package com.lexical.spark.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.util.List;

/** Keeps the search index eventually consistent with published chapter content. */
@Service
public class ContentIndexingJobService {
    private static final Logger log = LoggerFactory.getLogger(ContentIndexingJobService.class);
    private final ContentIndexingService indexingService;
    private final JdbcTemplate jdbcTemplate;

    public ContentIndexingJobService(ContentIndexingService indexingService, JdbcTemplate jdbcTemplate) {
        this.indexingService = indexingService;
        this.jdbcTemplate = jdbcTemplate;
    }

    @Async
    public void indexPublishedChapter(Long chapterId) {
        try {
            indexingService.indexChapter(chapterId);
        } catch (Exception error) {
            jdbcTemplate.update("UPDATE content_versions SET index_status = 'failed' WHERE chapter_id = ?", chapterId);
            log.warn("Chapter {} indexing failed: {}", chapterId, error.getMessage());
        }
    }

    @Scheduled(fixedDelayString = "${lexical.rag.retry-delay-ms:300000}")
    public void retryPendingOrFailed() {
        List<Long> chapters = jdbcTemplate.queryForList("""
                SELECT DISTINCT chapter_id FROM content_versions
                WHERE chapter_id IS NOT NULL AND index_status IN ('pending', 'failed')
                ORDER BY chapter_id LIMIT 25
                """, Long.class);
        chapters.forEach(this::indexPublishedChapter);
    }
}
