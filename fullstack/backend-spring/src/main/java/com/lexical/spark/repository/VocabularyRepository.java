package com.lexical.spark.repository;

import com.lexical.spark.entity.Vocabulary;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface VocabularyRepository extends JpaRepository<Vocabulary, Long> {
    Page<Vocabulary> findByStoryId(Long storyId, Pageable pageable);
    Page<Vocabulary> findByChapterId(Long chapterId, Pageable pageable);
    Page<Vocabulary> findByCefrLevel(String cefrLevel, Pageable pageable);

    /**
     * 不分页查询: 按故事过滤词汇
     */
    List<Vocabulary> findByStoryId(Long storyId);
    List<Vocabulary> findByChapterIdOrderByIdAsc(Long chapterId);
    void deleteByChapterId(Long chapterId);

    /**
     * 不分页关键字搜索
     */
    List<Vocabulary> findByWordContainingIgnoreCase(String keyword);
    Optional<Vocabulary> findFirstByWordIgnoreCase(String word);

    @Query("""
            SELECT v FROM Vocabulary v
            WHERE LOWER(v.word) LIKE LOWER(CONCAT('%', :query, '%'))
               OR LOWER(COALESCE(v.meaningCn, '')) LIKE LOWER(CONCAT('%', :query, '%'))
               OR LOWER(COALESCE(v.meaningEn, '')) LIKE LOWER(CONCAT('%', :query, '%'))
            ORDER BY v.word ASC
            """)
    List<Vocabulary> search(@Param("query") String query, Pageable pageable);
}
