package com.lexical.spark.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "user_achievements")
public class UserAchievement {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_id", nullable = false)
    private Long userId;

    @Column(name = "achievement_id", nullable = false, length = 20)
    private String achievementId;

    @Column(nullable = false, length = 20)
    private String state = "locked";

    @Column(nullable = false)
    private Integer progress = 0;

    @Column(name = "obtained_at")
    private LocalDateTime obtainedAt;
}