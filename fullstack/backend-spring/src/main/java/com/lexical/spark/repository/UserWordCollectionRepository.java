package com.lexical.spark.repository;

import com.lexical.spark.entity.UserWordCollection;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface UserWordCollectionRepository extends JpaRepository<UserWordCollection, Long> {
    List<UserWordCollection> findByUserId(Long userId);
    Page<UserWordCollection> findByUserId(Long userId, Pageable pageable);
    Page<UserWordCollection> findByUserIdAndSourceType(Long userId, String sourceType, Pageable pageable);
    @Query("""
            SELECT c FROM UserWordCollection c
            WHERE c.userId = :userId
              AND (:source IS NULL OR c.sourceType = :source)
              AND (:keyword IS NULL OR EXISTS (
                  SELECT v.id FROM Vocabulary v WHERE v.id = c.vocabularyId
                  AND (LOWER(v.word) LIKE LOWER(CONCAT('%', :keyword, '%'))
                       OR LOWER(v.meaningCn) LIKE LOWER(CONCAT('%', :keyword, '%'))
                       OR LOWER(v.meaningEn) LIKE LOWER(CONCAT('%', :keyword, '%')))))
            """)
    Page<UserWordCollection> searchForUser(@Param("userId") Long userId, @Param("source") String source,
                                           @Param("keyword") String keyword, Pageable pageable);
    Optional<UserWordCollection> findByUserIdAndVocabularyId(Long userId, Long vocabularyId);
    Optional<UserWordCollection> findByIdAndUserId(Long id, Long userId);
    void deleteByUserIdAndVocabularyId(Long userId, Long vocabularyId);

    long countByUserId(Long userId);
    long countByUserIdAndIsReviewed(Long userId, Integer isReviewed);
    long countByUserIdAndNextReviewAtBefore(Long userId, LocalDateTime before);
    long countByUserIdAndCollectedAtGreaterThanEqualAndCollectedAtLessThan(Long userId, LocalDateTime start, LocalDateTime end);

    List<UserWordCollection> findByUserIdAndNextReviewAtBefore(Long userId, LocalDateTime before);
}
