package com.lexical.spark.entity;

import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "user_study_records")
public class UserStudyRecord {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_id", nullable = false)
    private Long userId;

    @Column(name = "story_id")
    private Long storyId;

    @Column(name = "chapter_id")
    private Long chapterId;

    @Column(name = "activity_type", length = 30, nullable = false)
    private String activityType;

    @Column(name = "activity_details", columnDefinition = "JSON")
    private String activityDetails;

    @Column(name = "duration_minutes", nullable = false)
    private Integer durationMinutes = 0;

    @Column(name = "study_date", nullable = false)
    private LocalDate studyDate;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
}