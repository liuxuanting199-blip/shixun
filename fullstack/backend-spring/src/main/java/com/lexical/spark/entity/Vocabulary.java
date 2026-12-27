package com.lexical.spark.entity;

import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "vocabulary")
public class Vocabulary {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String word;

    @Column(length = 100)
    private String phonetic;

    @Column(name = "word_type", length = 20)
    private String wordType;

    @Column(name = "cefr_level", length = 2)
    private String cefrLevel;

    @Column(name = "meaning_cn", length = 255)
    private String meaningCn;

    @Column(name = "meaning_en", columnDefinition = "TEXT")
    private String meaningEn;

    @Column(name = "example_sentence", columnDefinition = "TEXT")
    private String exampleSentence;

    @Column(name = "example_translation", columnDefinition = "TEXT")
    private String exampleTranslation;

    @Column(columnDefinition = "JSON")
    private String collocations;

    @Column(columnDefinition = "JSON")
    private String synonyms;

    @Column(name = "audio_url", length = 500)
    private String audioUrl;

    @Column(name = "story_id")
    private Long storyId;

    @Column(name = "chapter_id")
    private Long chapterId;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
}