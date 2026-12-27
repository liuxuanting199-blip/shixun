package com.lexical.spark.repository;

import com.lexical.spark.entity.Chapter;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

public interface ChapterRepository extends JpaRepository<Chapter, Long> {
    List<Chapter> findByStoryIdOrderByOrderIndexAsc(Long storyId);
    List<Chapter> findByStoryIdAndStatusOrderByOrderIndexAsc(Long storyId, Integer status);
    long countByStoryId(Long storyId);

    /**
     * 通过 storyId 和 chapterNumber (章节序号) 查找章节
     * 用于前端 /api/v1/stories/{storyId}/chapters/{chapterNumber} 接口
     */
    Optional<Chapter> findByStoryIdAndChapterNumber(Long storyId, Integer chapterNumber);
    Optional<Chapter> findByStoryIdAndChapterNumberAndStatus(Long storyId, Integer chapterNumber, Integer status);

    @Query("""
            SELECT c FROM Chapter c, Story s
            WHERE c.storyId = s.id AND c.status = 2 AND s.status = 2 AND (
                LOWER(c.title) LIKE LOWER(CONCAT('%', :query, '%')) OR
                LOWER(c.readingContentEn) LIKE LOWER(CONCAT('%', :query, '%'))
            )
            ORDER BY c.updatedAt DESC
            """)
    List<Chapter> searchPublished(@Param("query") String query, Pageable pageable);
}
