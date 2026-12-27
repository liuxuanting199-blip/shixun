package com.lexical.spark.controller;

import com.lexical.spark.entity.Chapter;
import com.lexical.spark.entity.User;
import com.lexical.spark.entity.UserLearningProgress;
import com.lexical.spark.entity.UserProfile;
import com.lexical.spark.entity.UserStudyRecord;
import com.lexical.spark.exception.BusinessException;
import com.lexical.spark.repository.ChapterRepository;
import com.lexical.spark.repository.UserLearningProgressRepository;
import com.lexical.spark.repository.UserProfileRepository;
import com.lexical.spark.repository.UserRepository;
import com.lexical.spark.repository.UserStudyRecordRepository;
import com.lexical.spark.security.AuthPrincipal;
import com.lexical.spark.util.ApiResponse;
import org.springframework.security.core.Authentication;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Comparator;
import java.util.stream.Collectors;
import java.util.List;
import java.util.Map;
import java.util.Set;

@RestController
@RequestMapping("/api/v1/learning")
public class LearningActivityController {

    private static final Set<String> ACTIVITY_TYPES = Set.of("reading", "listening", "speaking", "writing", "vocabulary");

    private final ChapterRepository chapterRepo;
    private final UserLearningProgressRepository progressRepo;
    private final UserStudyRecordRepository studyRecordRepo;
    private final UserRepository userRepo;
    private final UserProfileRepository profileRepo;

    public LearningActivityController(ChapterRepository chapterRepo,
                                      UserLearningProgressRepository progressRepo,
                                      UserStudyRecordRepository studyRecordRepo,
                                      UserRepository userRepo,
                                      UserProfileRepository profileRepo) {
        this.chapterRepo = chapterRepo;
        this.progressRepo = progressRepo;
        this.studyRecordRepo = studyRecordRepo;
        this.userRepo = userRepo;
        this.profileRepo = profileRepo;
    }

    /** Progress is derived only from the authenticated learner's published chapters. */
    @GetMapping("/progress")
    public ApiResponse<Map<String, Object>> progress(@RequestParam Long storyId, Authentication authentication) {
        Long userId = requireUserId(authentication);
        List<Chapter> chapters = chapterRepo.findByStoryIdAndStatusOrderByOrderIndexAsc(storyId, 2);
        Set<Long> chapterIds = chapters.stream().map(Chapter::getId).collect(Collectors.toSet());
        List<UserLearningProgress> rows = progressRepo.findByUserIdAndStoryId(userId, storyId).stream()
                .filter(row -> chapterIds.contains(row.getChapterId())).toList();
        int totalProgress = rows.stream().mapToInt(row -> Math.max(0, Math.min(100, value(row.getProgressPercentage())))).sum();
        UserLearningProgress latest = rows.stream()
                .max(Comparator.comparing(UserLearningProgress::getUpdatedAt,
                        Comparator.nullsFirst(Comparator.naturalOrder())))
                .orElse(null);
        Chapter current = latest == null ? (chapters.isEmpty() ? null : chapters.get(0)) : chapters.stream()
                .filter(chapter -> chapter.getId().equals(latest.getChapterId())).findFirst().orElse(null);

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("storyProgressPercentage", chapters.isEmpty() ? 0 : Math.min(100, Math.round((float) totalProgress / chapters.size())));
        result.put("totalChapters", chapters.size());
        result.put("chapterNumber", current == null ? null : current.getChapterNumber());
        result.put("hasProgress", latest != null);
        result.put("readingCompleted", latest != null && value(latest.getReadingCompleted()) == 1);
        result.put("listeningCompleted", latest != null && value(latest.getListeningCompleted()) == 1);
        result.put("speakingCompleted", latest != null && value(latest.getSpeakingCompleted()) == 1);
        result.put("writingCompleted", latest != null && value(latest.getWritingCompleted()) == 1);
        return ApiResponse.success(result);
    }

    @PostMapping("/activity")
    @Transactional
    public ApiResponse<Map<String, Object>> record(@RequestBody ActivityRequest request,
                                                   Authentication authentication) {
        Long userId = requireUserId(authentication);
        String type = request.activityType() == null ? "" : request.activityType().strip().toLowerCase();
        if (!ACTIVITY_TYPES.contains(type)) throw BusinessException.badRequest("不支持的学习活动类型");
        if (request.storyId() == null || request.chapterId() == null) {
            throw BusinessException.badRequest("storyId 和 chapterId 不能为空");
        }
        Chapter chapter = chapterRepo.findById(request.chapterId())
                .orElseThrow(() -> BusinessException.notFound("章节不存在"));
        if (!request.storyId().equals(chapter.getStoryId()) || chapter.getStatus() != 2) {
            throw BusinessException.badRequest("章节与故事不匹配或尚未发布");
        }

        int duration = Math.max(0, Math.min(request.durationMinutes() == null ? 0 : request.durationMinutes(), 480));
        Integer score = request.score() == null ? null : Math.max(0, Math.min(request.score(), 100));
        boolean completed = Boolean.TRUE.equals(request.completed());
        LocalDateTime now = LocalDateTime.now();

        UserLearningProgress progress = progressRepo
                .findByUserIdAndStoryIdAndChapterId(userId, request.storyId(), request.chapterId())
                .orElseGet(() -> {
                    UserLearningProgress row = new UserLearningProgress();
                    row.setUserId(userId);
                    row.setStoryId(request.storyId());
                    row.setChapterId(request.chapterId());
                    row.setStartedAt(now);
                    return row;
                });
        progress.setCurrentStep(type);
        progress.setTimeSpentMinutes(value(progress.getTimeSpentMinutes()) + duration);
        if (completed) setCompleted(progress, type);
        if (score != null) setScore(progress, type, score);
        int completionCount = value(progress.getReadingCompleted()) + value(progress.getListeningCompleted())
                + value(progress.getSpeakingCompleted()) + value(progress.getWritingCompleted());
        progress.setProgressPercentage(Math.min(100, completionCount * 25));
        progress.setCompletedAt(completionCount == 4 ? now : null);
        UserLearningProgress saved = progressRepo.save(progress);

        List<UserStudyRecord> previousRecords = studyRecordRepo.findByUserId(userId);
        UserStudyRecord record = new UserStudyRecord();
        record.setUserId(userId);
        record.setStoryId(request.storyId());
        record.setChapterId(request.chapterId());
        record.setActivityType(type);
        record.setActivityDetails("{\"completed\":" + completed + (score == null ? "" : ",\"score\":" + score) + "}");
        record.setDurationMinutes(duration);
        record.setStudyDate(LocalDate.now());
        studyRecordRepo.save(record);

        updateUserTotals(userId, duration, previousRecords);
        if (score != null) updateAbility(userId, type, score);

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("progressPercentage", saved.getProgressPercentage());
        result.put("currentStep", saved.getCurrentStep());
        result.put("completed", saved.getCompletedAt() != null);
        result.put("timeSpentMinutes", saved.getTimeSpentMinutes());
        return ApiResponse.success(result);
    }

    private void setCompleted(UserLearningProgress progress, String type) {
        switch (type) {
            case "reading" -> progress.setReadingCompleted(1);
            case "listening" -> progress.setListeningCompleted(1);
            case "speaking" -> progress.setSpeakingCompleted(1);
            case "writing" -> progress.setWritingCompleted(1);
            default -> { }
        }
    }

    private void setScore(UserLearningProgress progress, String type, int score) {
        switch (type) {
            case "listening" -> progress.setListeningScore(score);
            case "speaking" -> progress.setSpeakingScore(score);
            case "writing" -> progress.setWritingScore(score);
            default -> { }
        }
    }

    private void updateUserTotals(Long userId, int duration, List<UserStudyRecord> previousRecords) {
        User user = userRepo.findById(userId).orElseThrow(() -> BusinessException.notFound("用户不存在"));
        BigDecimal existing = user.getTotalStudyHours() == null ? BigDecimal.ZERO : user.getTotalStudyHours();
        user.setTotalStudyHours(existing.add(BigDecimal.valueOf(duration).divide(BigDecimal.valueOf(60), 2, RoundingMode.HALF_UP)));
        LocalDate today = LocalDate.now();
        boolean alreadyStudiedToday = previousRecords.stream().anyMatch(row -> today.equals(row.getStudyDate()));
        if (!alreadyStudiedToday) {
            boolean studiedYesterday = previousRecords.stream().anyMatch(row -> today.minusDays(1).equals(row.getStudyDate()));
            int streak = studiedYesterday ? value(user.getCurrentStreak()) + 1 : 1;
            user.setCurrentStreak(streak);
            user.setLongestStreak(Math.max(value(user.getLongestStreak()), streak));
        }
        userRepo.save(user);
    }

    private void updateAbility(Long userId, String type, int score) {
        UserProfile profile = profileRepo.findByUserId(userId).orElse(null);
        if (profile == null) return;
        switch (type) {
            case "listening" -> profile.setListeningAbility(blend(profile.getListeningAbility(), score));
            case "speaking" -> profile.setSpeakingAbility(blend(profile.getSpeakingAbility(), score));
            case "writing" -> profile.setWritingAbility(blend(profile.getWritingAbility(), score));
            default -> { return; }
        }
        profileRepo.save(profile);
    }

    private int blend(Integer previous, int score) {
        return previous == null || previous == 0 ? score : Math.round((previous * 3 + score) / 4.0f);
    }

    private int value(Integer number) {
        return number == null ? 0 : number;
    }

    private Long requireUserId(Authentication authentication) {
        if (authentication == null || !(authentication.getPrincipal() instanceof AuthPrincipal principal)) {
            throw BusinessException.unauthorized("未登录");
        }
        return principal.getId();
    }

    public record ActivityRequest(Long storyId, Long chapterId, String activityType,
                                  Integer durationMinutes, Integer score, Boolean completed) { }
}
