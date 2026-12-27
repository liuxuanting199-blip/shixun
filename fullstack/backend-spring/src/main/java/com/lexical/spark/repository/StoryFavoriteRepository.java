package com.lexical.spark.repository;

import com.lexical.spark.entity.StoryFavorite;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface StoryFavoriteRepository extends JpaRepository<StoryFavorite, Long> {
    Optional<StoryFavorite> findByUserIdAndStoryId(Long userId, Long storyId);
    List<StoryFavorite> findByUserId(Long userId);
    void deleteByUserIdAndStoryId(Long userId, Long storyId);
}