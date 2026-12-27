package com.lexical.spark.entity;

import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "user_stories")
public class UserStory {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_id", nullable = false)
    private Long userId;

    @Column(nullable = false, length = 30)
    private String theme;

    @Column(name = "cefr_level", nullable = false, length = 2)
    private String cefrLevel;

    @Column(nullable = false, length = 255)
    private String title;

    @Column(name = "title_cn", nullable = false, length = 255)
    private String titleCn;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String premise;

    @Column(name = "opening_english", nullable = false, columnDefinition = "TEXT")
    private String openingEnglish;

    @Column(name = "opening_chinese", nullable = false, columnDefinition = "TEXT")
    private String openingChinese;

    @Column(name = "learning_goal", length = 500)
    private String learningGoal;

    @Column(name = "target_phrases", nullable = false, columnDefinition = "JSON")
    private String targetPhrases = "[]";

    @Column(name = "opening_choices", nullable = false, columnDefinition = "JSON")
    private String openingChoices = "[]";

    @Column(name = "learning_items", nullable = false, columnDefinition = "JSON")
    private String learningItems = "[]";

    @Column(nullable = false, columnDefinition = "JSON")
    private String turns = "[]";

    @Column(name = "is_completed", nullable = false)
    private Boolean completed = false;

    @Column(nullable = false, length = 24)
    private String status = "private";

    @Column(name = "review_feedback", length = 1000)
    private String reviewFeedback;

    @Column(name = "submitted_at")
    private LocalDateTime submittedAt;

    @Column(name = "reviewed_at")
    private LocalDateTime reviewedAt;

    @Column(name = "published_story_id")
    private Long publishedStoryId;

    @Version
    @Column(name = "row_version", nullable = false)
    private Long rowVersion = 0L;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
}
