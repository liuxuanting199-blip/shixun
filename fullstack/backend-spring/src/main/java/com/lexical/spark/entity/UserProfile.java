package com.lexical.spark.entity;

import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;
import java.time.LocalDate;

@Data
@Entity
@Table(name = "user_profiles")
public class UserProfile {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_id", nullable = false)
    private Long userId;

    @Column(name = "display_name", length = 100)
    private String displayName;

    @Column(columnDefinition = "TEXT")
    private String bio;

    @Column(length = 20)
    private String gender;

    private LocalDate birthday;

    @Column(name = "native_language", length = 20)
    private String nativeLanguage;

    @Column(name = "target_language", length = 20)
    private String targetLanguage;

    @Column(name = "subscription_type", length = 20)
    private String subscriptionType;

    @Column(name = "subscription_expires_at")
    private LocalDateTime subscriptionExpiresAt;

    @Column(name = "reading_ability")
    private Integer readingAbility;

    @Column(name = "listening_ability")
    private Integer listeningAbility;

    @Column(name = "speaking_ability")
    private Integer speakingAbility;

    @Column(name = "writing_ability")
    private Integer writingAbility;

    @Column(name = "vocabulary_mastered")
    private Integer vocabularyMastered;

    @Column(name = "total_chapters_completed")
    private Integer totalChaptersCompleted;

    @Column(name = "total_stories_completed")
    private Integer totalStoriesCompleted;

    @Column(name = "daily_word_goal")
    private Integer dailyWordGoal;

    @Column(name = "daily_study_goal_minutes")
    private Integer dailyStudyGoalMinutes;

    @Column(name = "weekly_study_goal_days")
    private Integer weeklyStudyGoalDays;

    @Column(name = "streak_goal_days")
    private Integer streakGoalDays;

    @Column(name = "daily_reminder", nullable = false)
    private Boolean dailyReminder = true;

    @Column(name = "reminder_time", length = 5)
    private String reminderTime;

    @Column(name = "achievement_notify", nullable = false)
    private Boolean achievementNotify = true;

    @Column(name = "weekly_report", nullable = false)
    private Boolean weeklyReport = false;

    @Column(name = "preferred_tags", columnDefinition = "JSON")
    private String preferredTags;

    @Column(name = "difficulty_preference", length = 20)
    private String difficultyPreference;

    @Column(name = "ai_grading_enabled", nullable = false)
    private Boolean aiGradingEnabled = true;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
}
