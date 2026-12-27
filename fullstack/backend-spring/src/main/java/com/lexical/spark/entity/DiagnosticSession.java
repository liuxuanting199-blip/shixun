package com.lexical.spark.entity;

import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.CreationTimestamp;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "diagnostic_sessions")
public class DiagnosticSession {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @Column(name = "user_id", nullable = false) private Long userId;
    @Column(name = "cefr_level", nullable = false, length = 2) private String cefrLevel;
    @Column(name = "correct_count", nullable = false) private Integer correctCount;
    @Column(name = "total_count", nullable = false) private Integer totalCount;
    @Column(nullable = false) private Integer accuracy;
    @Column(name = "duration_seconds") private Integer durationSeconds;
    @CreationTimestamp @Column(name = "created_at", nullable = false, updatable = false) private LocalDateTime createdAt;
}
