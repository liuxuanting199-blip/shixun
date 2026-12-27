package com.lexical.spark.controller;

import com.lexical.spark.entity.Achievement;
import com.lexical.spark.entity.User;
import com.lexical.spark.entity.UserAchievement;
import com.lexical.spark.entity.UserLearningProgress;
import com.lexical.spark.entity.UserProfile;
import com.lexical.spark.entity.UserStudyRecord;
import com.lexical.spark.entity.UserWordCollection;
import com.lexical.spark.exception.BusinessException;
import com.lexical.spark.repository.AchievementRepository;
import com.lexical.spark.repository.UserAchievementRepository;
import com.lexical.spark.repository.UserLearningProgressRepository;
import com.lexical.spark.repository.UserProfileRepository;
import com.lexical.spark.repository.UserRepository;
import com.lexical.spark.repository.UserStudyRecordRepository;
import com.lexical.spark.repository.UserWordCollectionRepository;
import com.lexical.spark.util.ApiResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/v1/admin/users")
public class AdminUserController {

    private final UserRepository userRepo;
    private final UserProfileRepository profileRepo;
    private final UserStudyRecordRepository studyRecordRepo;
    private final UserLearningProgressRepository progressRepo;
    private final UserWordCollectionRepository wordCollectionRepo;
    private final AchievementRepository achievementRepo;
    private final UserAchievementRepository userAchievementRepo;

    public AdminUserController(UserRepository userRepo,
                               UserProfileRepository profileRepo,
                               UserStudyRecordRepository studyRecordRepo,
                               UserLearningProgressRepository progressRepo,
                               UserWordCollectionRepository wordCollectionRepo,
                               AchievementRepository achievementRepo,
                               UserAchievementRepository userAchievementRepo) {
        this.userRepo = userRepo;
        this.profileRepo = profileRepo;
        this.studyRecordRepo = studyRecordRepo;
        this.progressRepo = progressRepo;
        this.wordCollectionRepo = wordCollectionRepo;
        this.achievementRepo = achievementRepo;
        this.userAchievementRepo = userAchievementRepo;
    }

    @GetMapping
    public ApiResponse<Map<String, Object>> list(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int pageSize) {
        int safePageSize = Math.max(1, Math.min(pageSize, 100));
        Pageable pageable = PageRequest.of(Math.max(0, page - 1), safePageSize, Sort.by(Sort.Direction.DESC, "id"));
        Page<com.lexical.spark.entity.User> p = userRepo.findAll(pageable);
        Map<String, Object> result = new HashMap<>();
        List<Map<String, Object>> users = p.getContent().stream().map(user -> {
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("id", user.getId());
            item.put("username", user.getUsername());
            item.put("email", user.getEmail());
            item.put("avatarUrl", user.getAvatarUrl());
            item.put("status", user.getStatus());
            item.put("cefrLevel", user.getCefrLevel());
            item.put("totalStudyHours", user.getTotalStudyHours());
            item.put("currentStreak", user.getCurrentStreak());
            item.put("longestStreak", user.getLongestStreak());
            item.put("lastLoginAt", user.getLastLoginAt());
            item.put("createdAt", user.getCreatedAt());
            return item;
        }).toList();
        result.put("list", users);
        result.put("total", p.getTotalElements());
        result.put("page", page);
        result.put("pageSize", safePageSize);
        result.put("totalPages", p.getTotalPages());
        return ApiResponse.success(result);
    }

    @GetMapping("/{userId}")
    public ApiResponse<Map<String, Object>> detail(@PathVariable Long userId) {
        User user = userRepo.findById(userId).orElseThrow(() -> BusinessException.notFound("用户不存在"));
        UserProfile profile = profileRepo.findByUserId(userId).orElse(null);
        List<UserLearningProgress> progress = progressRepo.findByUserId(userId);
        List<UserStudyRecord> recentRecords = studyRecordRepo.findTop20ByUserIdOrderByCreatedAtDesc(userId);
        List<UserStudyRecord> allRecords = studyRecordRepo.findByUserId(userId);
        List<UserWordCollection> words = wordCollectionRepo.findByUserId(userId);

        Set<LocalDate> activeDates = allRecords.stream()
                .map(UserStudyRecord::getStudyDate)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());
        int chaptersLearned = (int) progress.stream().map(UserLearningProgress::getChapterId)
                .filter(Objects::nonNull).distinct().count();
        int completedChapters = (int) progress.stream()
                .filter(p -> value(p.getProgressPercentage()) >= 100).count();
        int studyMinutes = allRecords.stream().map(UserStudyRecord::getDurationMinutes)
                .filter(Objects::nonNull).mapToInt(Integer::intValue).sum();
        if (user.getTotalStudyHours() != null && user.getTotalStudyHours().signum() > 0) {
            studyMinutes = user.getTotalStudyHours().multiply(BigDecimal.valueOf(60))
                    .setScale(0, RoundingMode.HALF_UP).intValue();
        }

        int readingAbility = ability(profile == null ? null : profile.getReadingAbility(), average(progress, UserLearningProgress::getProgressPercentage));
        int listeningAbility = ability(profile == null ? null : profile.getListeningAbility(), average(progress, UserLearningProgress::getListeningScore));
        int speakingAbility = ability(profile == null ? null : profile.getSpeakingAbility(), average(progress, UserLearningProgress::getSpeakingScore));
        int writingAbility = ability(profile == null ? null : profile.getWritingAbility(), average(progress, UserLearningProgress::getWritingScore));
        int vocabularyAbility = words.isEmpty() ? 0 : clamp((int) Math.round(words.stream()
                .map(UserWordCollection::getMasteryLevel).filter(Objects::nonNull)
                .mapToInt(Integer::intValue).average().orElse(0) * 20));

        Map<String, Achievement> catalog = achievementRepo.findAllByOrderBySortOrderAsc().stream()
                .collect(Collectors.toMap(Achievement::getId, Function.identity(), (a, b) -> a));
        List<Map<String, Object>> badges = userAchievementRepo.findByUserId(userId).stream()
                .map(record -> mapBadge(record, catalog.get(record.getAchievementId())))
                .toList();

        Map<String, Object> data = new LinkedHashMap<>();
        data.put("id", user.getId());
        data.put("username", user.getUsername());
        data.put("email", user.getEmail());
        data.put("avatarUrl", user.getAvatarUrl());
        data.put("status", user.getStatus());
        data.put("cefrLevel", user.getCefrLevel());
        data.put("subscriptionType", profile == null ? "free" : profile.getSubscriptionType());
        data.put("createdAt", user.getCreatedAt());
        data.put("lastLoginAt", user.getLastLoginAt());
        data.put("learnDays", activeDates.size());
        data.put("chaptersLearned", chaptersLearned);
        data.put("completedChapters", completedChapters);
        data.put("vocabCount", words.size());
        data.put("studyMinutes", studyMinutes);
        data.put("readingCompletionRate", percentage(completedChapters, progress.size()));
        data.put("listeningCompletionRate", percentage((int) progress.stream().filter(p -> value(p.getListeningCompleted()) == 1).count(), progress.size()));
        data.put("abilities", Map.of(
                "reading", readingAbility,
                "listening", listeningAbility,
                "vocabulary", vocabularyAbility,
                "speaking", speakingAbility,
                "writing", writingAbility));
        data.put("sessions", recentRecords.stream().map(this::mapSession).toList());
        data.put("badges", badges);
        return ApiResponse.success(data);
    }

    private Map<String, Object> mapSession(UserStudyRecord record) {
        Map<String, Object> item = new LinkedHashMap<>();
        item.put("id", record.getId());
        item.put("activityType", record.getActivityType());
        item.put("durationMinutes", value(record.getDurationMinutes()));
        item.put("studyDate", record.getStudyDate());
        item.put("createdAt", record.getCreatedAt());
        item.put("storyId", record.getStoryId());
        item.put("chapterId", record.getChapterId());
        return item;
    }

    private Map<String, Object> mapBadge(UserAchievement record, Achievement achievement) {
        Map<String, Object> item = new LinkedHashMap<>();
        item.put("id", record.getAchievementId());
        item.put("name", achievement == null ? record.getAchievementId() : achievement.getName());
        item.put("icon", achievement == null ? "emoji_events" : achievement.getIcon());
        item.put("state", record.getState());
        item.put("progress", clamp(value(record.getProgress())));
        item.put("obtainedAt", record.getObtainedAt());
        return item;
    }

    private int average(List<UserLearningProgress> rows, Function<UserLearningProgress, Integer> getter) {
        return clamp((int) Math.round(rows.stream().map(getter).filter(Objects::nonNull)
                .mapToInt(Integer::intValue).average().orElse(0)));
    }

    private int ability(Integer preferred, int fallback) {
        return preferred == null ? fallback : clamp(preferred);
    }

    private int percentage(int numerator, int denominator) {
        return denominator == 0 ? 0 : clamp((int) Math.round(numerator * 100.0 / denominator));
    }

    private int value(Integer value) {
        return value == null ? 0 : value;
    }

    private int clamp(int value) {
        return Math.max(0, Math.min(100, value));
    }
}
