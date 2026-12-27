package com.lexical.spark.entity;

import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "ai_trial_usage", uniqueConstraints = @UniqueConstraint(
        name = "uk_ai_trial_user_feature", columnNames = {"user_id", "feature_code"}))
public class AiTrialUsage {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "user_id", nullable = false) private Long userId;
    @Column(name = "feature_code", nullable = false, length = 50) private String featureCode;
    @Column(name = "used_units", nullable = false) private Integer usedUnits = 0;
    @UpdateTimestamp @Column(name = "updated_at", nullable = false) private LocalDateTime updatedAt;
}
