package com.lexical.spark.controller;

import com.lexical.spark.entity.StoryFavorite;
import com.lexical.spark.entity.StoryReview;
import com.lexical.spark.entity.User;
import com.lexical.spark.exception.BusinessException;
import com.lexical.spark.repository.StoryFavoriteRepository;
import com.lexical.spark.repository.StoryRepository;
import com.lexical.spark.repository.StoryReviewRepository;
import com.lexical.spark.repository.UserRepository;
import com.lexical.spark.security.AuthPrincipal;
import com.lexical.spark.util.ApiResponse;
import org.springframework.security.core.Authentication;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/v1/stories/{storyId}")
public class StoryInteractionController {
    private final StoryRepository storyRepository;
    private final StoryReviewRepository reviewRepository;
    private final StoryFavoriteRepository favoriteRepository;
    private final UserRepository userRepository;

    public StoryInteractionController(StoryRepository storyRepository,
                                      StoryReviewRepository reviewRepository,
                                      StoryFavoriteRepository favoriteRepository,
                                      UserRepository userRepository) {
        this.storyRepository = storyRepository;
        this.reviewRepository = reviewRepository;
        this.favoriteRepository = favoriteRepository;
        this.userRepository = userRepository;
    }

    @GetMapping("/reviews")
    public ApiResponse<List<Map<String, Object>>> reviews(@PathVariable Long storyId) {
        requirePublishedStory(storyId);
        List<StoryReview> reviews = reviewRepository
                .findByStoryIdAndStatusOrderByCreatedAtDesc(storyId, 1);
        Map<Long, User> users = userRepository.findAllById(
                        reviews.stream().map(StoryReview::getUserId).collect(Collectors.toSet()))
                .stream().collect(Collectors.toMap(User::getId, Function.identity()));
        List<Map<String, Object>> result = reviews.stream().map(review -> {
            User user = users.get(review.getUserId());
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("id", review.getId());
            item.put("name", user == null ? "已注销用户" : user.getUsername());
            item.put("avatar", user == null ? null : user.getAvatarUrl());
            item.put("rating", review.getRating());
            item.put("comment", review.getContent());
            item.put("createdAt", review.getCreatedAt());
            return item;
        }).toList();
        return ApiResponse.success(result);
    }

    @GetMapping("/favorite")
    public ApiResponse<Map<String, Boolean>> favoriteState(@PathVariable Long storyId,
                                                            Authentication authentication) {
        Long userId = requireUserId(authentication);
        requirePublishedStory(storyId);
        return ApiResponse.success(Map.of("favorited",
                favoriteRepository.findByUserIdAndStoryId(userId, storyId).isPresent()));
    }

    @PutMapping("/favorite")
    @Transactional
    public ApiResponse<Map<String, Boolean>> favorite(@PathVariable Long storyId,
                                                       Authentication authentication) {
        Long userId = requireUserId(authentication);
        requirePublishedStory(storyId);
        favoriteRepository.findByUserIdAndStoryId(userId, storyId).orElseGet(() -> {
            StoryFavorite favorite = new StoryFavorite();
            favorite.setUserId(userId);
            favorite.setStoryId(storyId);
            return favoriteRepository.save(favorite);
        });
        return ApiResponse.success(Map.of("favorited", true));
    }

    @DeleteMapping("/favorite")
    @Transactional
    public ApiResponse<Map<String, Boolean>> unfavorite(@PathVariable Long storyId,
                                                         Authentication authentication) {
        Long userId = requireUserId(authentication);
        favoriteRepository.deleteByUserIdAndStoryId(userId, storyId);
        return ApiResponse.success(Map.of("favorited", false));
    }

    private void requirePublishedStory(Long storyId) {
        if (!storyRepository.existsByIdAndStatus(storyId, 2)) {
            throw BusinessException.notFound("故事不存在或尚未发布");
        }
    }

    private Long requireUserId(Authentication authentication) {
        if (authentication == null || !(authentication.getPrincipal() instanceof AuthPrincipal principal)) {
            throw BusinessException.unauthorized("未登录");
        }
        return principal.getId();
    }
}
