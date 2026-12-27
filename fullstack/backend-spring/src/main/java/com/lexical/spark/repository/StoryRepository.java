package com.lexical.spark.repository;

import com.lexical.spark.entity.Story;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface StoryRepository extends JpaRepository<Story, Long> {
    boolean existsByIdAndStatus(Long id, Integer status);
    Page<Story> findByStatus(Integer status, Pageable pageable);
    Page<Story> findByStatusAndCefrLevel(Integer status, String cefrLevel, Pageable pageable);
    Page<Story> findByStatusAndCategory(Integer status, String category, Pageable pageable);
    Page<Story> findByCefrLevel(String cefrLevel, Pageable pageable);
    Page<Story> findByCategory(String category, Pageable pageable);

    /**
     * 管理端关键字搜索 (标题或中文标题)
     */
    Page<Story> findByTitleContainingIgnoreCaseOrTitleCnContainingIgnoreCase(
            String titleKeyword, String titleCnKeyword, Pageable pageable);

    long countByStatus(Integer status);

    @Query("""
            SELECT s FROM Story s
            WHERE s.status = 2 AND (
                LOWER(s.title) LIKE LOWER(CONCAT('%', :query, '%')) OR
                LOWER(COALESCE(s.titleCn, '')) LIKE LOWER(CONCAT('%', :query, '%')) OR
                LOWER(COALESCE(s.description, '')) LIKE LOWER(CONCAT('%', :query, '%'))
            )
            ORDER BY s.publishedAt DESC, s.updatedAt DESC
            """)
    List<Story> searchPublished(@Param("query") String query, Pageable pageable);

    @Query("SELECT COUNT(s) FROM Story s WHERE s.status = :status AND s.createdAt >= :since")
    long countByStatusAndCreatedAtAfter(@Param("status") Integer status, @Param("since") LocalDateTime since);
}
