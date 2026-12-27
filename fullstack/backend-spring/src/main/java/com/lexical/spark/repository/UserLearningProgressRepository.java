package com.lexical.spark.repository;

import com.lexical.spark.entity.UserLearningProgress;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface UserLearningProgressRepository extends JpaRepository<UserLearningProgress, Long> {
    List<UserLearningProgress> findByUserId(Long userId);
    List<UserLearningProgress> findByUserIdAndStoryId(Long userId, Long storyId);
    Optional<UserLearningProgress> findByUserIdAndStoryIdAndChapterId(Long userId, Long storyId, Long chapterId);
}