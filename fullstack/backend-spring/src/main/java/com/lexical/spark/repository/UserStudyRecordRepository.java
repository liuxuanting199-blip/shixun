package com.lexical.spark.repository;

import com.lexical.spark.entity.UserStudyRecord;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface UserStudyRecordRepository extends JpaRepository<UserStudyRecord, Long> {
    List<UserStudyRecord> findByUserId(Long userId);
    List<UserStudyRecord> findTop20ByUserIdOrderByCreatedAtDesc(Long userId);
}
