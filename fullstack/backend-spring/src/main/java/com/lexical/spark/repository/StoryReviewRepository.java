package com.lexical.spark.repository;

import com.lexical.spark.entity.StoryReview;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface StoryReviewRepository extends JpaRepository<StoryReview, Long> {
    List<StoryReview> findByStoryId(Long storyId);
    List<StoryReview> findByStoryIdAndStatusOrderByCreatedAtDesc(Long storyId, Integer status);
}
