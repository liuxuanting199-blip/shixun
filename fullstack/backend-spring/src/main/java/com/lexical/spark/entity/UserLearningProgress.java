package com.lexical.spark.entity;

import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "user_learning_progress")
public class UserLearningProgress {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_id", nullable = false)
    private Long userId;

    @Column(name = "story_id", nullable = false)
    private Long storyId;

    @Column(name = "chapter_id", nullable = false)
    private Long chapterId;

    @Column(name = "current_step", length = 50)
    private String currentStep;

    @Column(name = "progress_percentage", nullable = false)
    private Integer progressPercentage = 0;

    @Column(name = "reading_completed", nullable = false)
    private Integer readingCompleted = 0;

    @Column(name = "listening_completed", nullable = false)
    private Integer listeningCompleted = 0;

    @Column(name = "speaking_completed", nullable = false)
    private Integer speakingCompleted = 0;

    @Column(name = "writing_completed", nullable = false)
    private Integer writingCompleted = 0;

    @Column(name = "listening_score")
    private Integer listeningScore;

    @Column(name = "speaking_score")
    private Integer speakingScore;

    @Column(name = "writing_score")
    private Integer writingScore;

    @Column(name = "time_spent_minutes", nullable = false)
    private Integer timeSpentMinutes = 0;

    @Column(name = "started_at", nullable = false)
    private LocalDateTime startedAt;

    @Column(name = "completed_at")
    private LocalDateTime completedAt;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
}
