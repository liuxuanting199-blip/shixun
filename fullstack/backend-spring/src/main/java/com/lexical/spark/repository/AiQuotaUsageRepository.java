package com.lexical.spark.repository;

import com.lexical.spark.entity.AiQuotaUsage;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.Optional;

public interface AiQuotaUsageRepository extends JpaRepository<AiQuotaUsage, Long> {
    @Modifying
    @Query(value = """
            INSERT IGNORE INTO ai_quota_usage
                (user_id, feature_code, usage_date, used_units, updated_at)
            VALUES (:userId, :featureCode, :usageDate, 0, CURRENT_TIMESTAMP)
            """, nativeQuery = true)
    void ensureUsageRow(@Param("userId") Long userId,
                        @Param("featureCode") String featureCode,
                        @Param("usageDate") LocalDate usageDate);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<AiQuotaUsage> findByUserIdAndFeatureCodeAndUsageDate(
            Long userId, String featureCode, LocalDate usageDate);
}
