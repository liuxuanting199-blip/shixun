package com.lexical.spark.repository;

import com.lexical.spark.entity.AiTrialUsage;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface AiTrialUsageRepository extends JpaRepository<AiTrialUsage, Long> {
    @Modifying
    @Query(value = "INSERT IGNORE INTO ai_trial_usage (user_id, feature_code, used_units, updated_at) VALUES (:userId, :featureCode, 0, CURRENT_TIMESTAMP)", nativeQuery = true)
    void ensureRow(@Param("userId") Long userId, @Param("featureCode") String featureCode);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<AiTrialUsage> findByUserIdAndFeatureCode(Long userId, String featureCode);
}
