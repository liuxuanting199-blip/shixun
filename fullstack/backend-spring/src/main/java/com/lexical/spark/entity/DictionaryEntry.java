package com.lexical.spark.entity;

import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "dictionary_entries")
public class DictionaryEntry {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String lemma;

    @Column(name = "normalized_lemma", nullable = false, length = 100)
    private String normalizedLemma;

    @Column(nullable = false, length = 10)
    private String language = "en";

    @Column(name = "phonetic_us", length = 100)
    private String phoneticUs;

    @Column(name = "phonetic_uk", length = 100)
    private String phoneticUk;

    @Column(name = "part_of_speech", length = 50)
    private String partOfSpeech;

    @Column(name = "meaning_cn", columnDefinition = "TEXT")
    private String meaningCn;

    @Column(name = "meaning_en", columnDefinition = "TEXT")
    private String meaningEn;

    @Column(columnDefinition = "JSON")
    private String synonyms;

    @Column(columnDefinition = "JSON")
    private String antonyms;

    @Column(columnDefinition = "JSON")
    private String examples;

    @Column(name = "audio_us_url", length = 500)
    private String audioUsUrl;

    @Column(name = "audio_uk_url", length = 500)
    private String audioUkUrl;

    @Column(name = "source_name", nullable = false, length = 100)
    private String sourceName;

    @Column(name = "source_url", length = 500)
    private String sourceUrl;

    @Column(name = "license_code", length = 100)
    private String licenseCode;

    @Column(name = "source_version", length = 100)
    private String sourceVersion;

    @Column(name = "review_status", nullable = false, length = 20)
    private String reviewStatus = "pending";

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
}
