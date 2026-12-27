package com.lexical.spark.repository;

import com.lexical.spark.entity.DictionaryEntry;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface DictionaryEntryRepository extends JpaRepository<DictionaryEntry, Long> {
    List<DictionaryEntry> findByNormalizedLemmaAndLanguageAndReviewStatusOrderByIdAsc(
            String normalizedLemma, String language, String reviewStatus);

    /** Includes reviewed entries and cache entries generated from the configured AI dictionary fallback. */
    List<DictionaryEntry> findByNormalizedLemmaAndLanguageOrderByIdAsc(String normalizedLemma, String language);
}
