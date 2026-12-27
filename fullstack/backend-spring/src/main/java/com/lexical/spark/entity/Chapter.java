package com.lexical.spark.entity;

import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "chapters")
public class Chapter {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "story_id", nullable = false)
    private Long storyId;

    @Column(name = "chapter_number", nullable = false)
    private Integer chapterNumber;

    @Column(length = 255)
    private String title;

    @Column(name = "title_cn", length = 255)
    private String titleCn;

    @Column(name = "order_index", nullable = false)
    private Integer orderIndex;

    @Column(name = "reading_content_en", columnDefinition = "TEXT")
    private String readingContentEn;

    @Column(name = "reading_content_cn", columnDefinition = "TEXT")
    private String readingContentCn;

    @Column(name = "audio_url", length = 500)
    private String audioUrl;

    @Column(name = "subtitle_url", length = 500)
    private String subtitleUrl;

    @Column(name = "ai_context_insight", columnDefinition = "TEXT")
    private String aiContextInsight;

    @Column(name = "cultural_tips", columnDefinition = "TEXT")
    private String culturalTips;

    @Column(name = "estimated_minutes", nullable = false)
    private Integer estimatedMinutes = 15;

    @Column(nullable = false)
    private Integer status = 1;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    @Transient
    private Boolean rightsConfirmed;
}
