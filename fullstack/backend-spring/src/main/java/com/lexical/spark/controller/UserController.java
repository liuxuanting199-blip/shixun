package com.lexical.spark.controller;

import com.lexical.spark.entity.UserProfile;
import com.lexical.spark.entity.UserLearningProgress;
import com.lexical.spark.entity.UserStudyRecord;
import com.lexical.spark.entity.Story;
import com.lexical.spark.exception.BusinessException;
import com.lexical.spark.service.FileUploadService;
import com.lexical.spark.repository.ChapterRepository;
import com.lexical.spark.repository.DiagnosticSessionRepository;
import com.lexical.spark.repository.StoryRepository;
import com.lexical.spark.repository.UserLearningProgressRepository;
import com.lexical.spark.repository.UserProfileRepository;
import com.lexical.spark.repository.UserRepository;
import com.lexical.spark.repository.UserStudyRecordRepository;
import com.lexical.spark.repository.UserWordCollectionRepository;
import com.lexical.spark.security.AuthPrincipal;
import com.lexical.spark.util.ApiResponse;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/v1/user")
public class UserController {

    private final UserProfileRepository profileRepo;
    private final UserRepository userRepo;
    private final UserLearningProgressRepository progressRepo;
    private final UserStudyRecordRepository studyRecordRepo;
    private final UserWordCollectionRepository wordCollectionRepo;
    private final StoryRepository storyRepo;
    private final ChapterRepository chapterRepo;
    private final DiagnosticSessionRepository diagnosticSessionRepo;
    private final FileUploadService fileUploadService;

    public UserController(UserProfileRepository profileRepo, UserRepository userRepo,
                          UserLearningProgressRepository progressRepo,
                          UserStudyRecordRepository studyRecordRepo,
                          UserWordCollectionRepository wordCollectionRepo,
                          StoryRepository storyRepo, ChapterRepository chapterRepo,
                          DiagnosticSessionRepository diagnosticSessionRepo,
                          FileUploadService fileUploadService) {
        this.profileRepo = profileRepo;
        this.userRepo = userRepo;
        this.progressRepo = progressRepo;
        this.studyRecordRepo = studyRecordRepo;
        this.wordCollectionRepo = wordCollectionRepo;
        this.storyRepo = storyRepo;
        this.chapterRepo = chapterRepo;
        this.diagnosticSessionRepo = diagnosticSessionRepo;
        this.fileUploadService = fileUploadService;
    }

    private Long getUserId(HttpServletRequest request) {
        // 优先从 Spring Security Context 获取已登录用户 ID
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.getPrincipal() instanceof AuthPrincipal p) {
            return p.getId();
        }
        return 0L;
    }

    @GetMapping("/profile")
    public ApiResponse<UserProfile> profile(HttpServletRequest request) {
        Long userId = getUserId(request);
        if (userId == 0L) return ApiResponse.error("未登录");
        return ApiResponse.success(profileRepo.findByUserId(userId).orElse(null));
    }

    @GetMapping("/overview")
    public ApiResponse<Map<String, Object>> overview(HttpServletRequest request) {
        Long userId = getUserId(request);
        if (userId == 0L) throw BusinessException.unauthorized("未登录");
        var user = userRepo.findById(userId).orElseThrow(() -> BusinessException.notFound("用户不存在"));
        UserProfile profile = profileRepo.findByUserId(userId).orElse(null);
        List<UserLearningProgress> progress = progressRepo.findByUserId(userId);
        List<UserStudyRecord> records = studyRecordRepo.findByUserId(userId);

        long completedChapters = progress.stream()
                .filter(item -> item.getCompletedAt() != null || item.getProgressPercentage() >= 100)
                .count();
        int studyMinutes = records.stream().mapToInt(item -> item.getDurationMinutes() == null ? 0 : item.getDurationMinutes()).sum();
        long vocabularyCount = wordCollectionRepo.countByUserId(userId);

        Set<Long> completedStoryIds = progress.stream()
                .filter(item -> item.getCompletedAt() != null || item.getProgressPercentage() >= 100)
                .map(UserLearningProgress::getStoryId)
                .collect(Collectors.toSet());
        List<Map<String, Object>> completedStories = new ArrayList<>();
        for (Story story : storyRepo.findAllById(completedStoryIds)) {
            long completedForStory = progress.stream()
                    .filter(item -> story.getId().equals(item.getStoryId()))
                    .filter(item -> item.getCompletedAt() != null || item.getProgressPercentage() >= 100)
                    .count();
            long totalForStory = chapterRepo.countByStoryId(story.getId());
            if (totalForStory == 0 || completedForStory < totalForStory) continue;
            Map<String, Object> storyView = new LinkedHashMap<>();
            storyView.put("id", story.getId());
            storyView.put("title", story.getTitleCn() == null ? story.getTitle() : story.getTitleCn());
            storyView.put("cover", story.getCoverImageUrl());
            storyView.put("completedChapters", completedForStory);
            storyView.put("totalChapters", totalForStory);
            completedStories.add(storyView);
        }

        Map<LocalDate, Integer> studyByDate = records.stream().collect(Collectors.groupingBy(
                UserStudyRecord::getStudyDate,
                Collectors.summingInt(item -> item.getDurationMinutes() == null ? 0 : item.getDurationMinutes())
        ));
        List<Map<String, Object>> activity = new ArrayList<>();
        LocalDate firstDay = LocalDate.now().minusDays(279);
        for (int i = 0; i < 280; i++) {
            LocalDate date = firstDay.plusDays(i);
            activity.add(Map.of("date", date.toString(), "minutes", studyByDate.getOrDefault(date, 0)));
        }

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("username", user.getUsername());
        result.put("avatarUrl", user.getAvatarUrl());
        result.put("cefrLevel", user.getCefrLevel());
        result.put("diagnosticCompleted", diagnosticSessionRepo.existsByUserId(userId));
        result.put("currentStreak", user.getCurrentStreak());
        result.put("totalStudyHours", user.getTotalStudyHours());
        result.put("completedChapters", completedChapters);
        result.put("vocabularyCount", vocabularyCount);
        result.put("todayCompleted", progress.stream().filter(item -> item.getCompletedAt() != null
                && item.getCompletedAt().toLocalDate().equals(LocalDate.now())).count());
        result.put("todayStudyMinutes", records.stream()
                .filter(item -> LocalDate.now().equals(item.getStudyDate()))
                .mapToInt(item -> item.getDurationMinutes() == null ? 0 : item.getDurationMinutes()).sum());
        result.put("profile", profile);
        result.put("completedStories", completedStories);
        result.put("activity", activity);
        result.put("recordedStudyMinutes", studyMinutes);
        result.put("practiceInsight", buildPracticeInsight(records));
        return ApiResponse.success(result);
    }

    @PostMapping(value = "/avatar", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ApiResponse<Map<String, String>> uploadAvatar(HttpServletRequest request,
                                                           @RequestParam("file") MultipartFile file) {
        Long userId = getUserId(request);
        if (userId == 0L) throw BusinessException.unauthorized("未登录");
        var user = userRepo.findById(userId).orElseThrow(() -> BusinessException.notFound("用户不存在"));
        String avatarUrl = fileUploadService.uploadAvatar(file);
        user.setAvatarUrl(avatarUrl);
        userRepo.save(user);
        return ApiResponse.success(Map.of("avatarUrl", avatarUrl));
    }

    /**
     * This is intentionally based on persisted activity rather than a decorative
     * client-side template.  It identifies the skill the learner practises least,
     * so the dashboard can recommend the most useful next activity.
     */
    private Map<String, Object> buildPracticeInsight(List<UserStudyRecord> records) {
        List<String> skills = List.of("reading", "listening", "speaking", "writing");
        Map<String, String> labels = Map.of(
                "reading", "阅读", "listening", "听力", "speaking", "口语", "writing", "写作");
        Map<String, Integer> counts = new LinkedHashMap<>();
        Map<String, Integer> minutes = new LinkedHashMap<>();
        for (String skill : skills) {
            counts.put(skill, 0);
            minutes.put(skill, 0);
        }
        for (UserStudyRecord record : records) {
            String skill = record.getActivityType();
            if (!counts.containsKey(skill)) continue;
            counts.put(skill, counts.get(skill) + 1);
            minutes.put(skill, minutes.get(skill) + Math.max(0,
                    record.getDurationMinutes() == null ? 0 : record.getDurationMinutes()));
        }
        String weakest = skills.stream()
                .min((left, right) -> Integer.compare(counts.get(left), counts.get(right)))
                .orElse("reading");
        int totalPractices = counts.values().stream().mapToInt(Integer::intValue).sum();
        Map<String, Object> insight = new LinkedHashMap<>();
        insight.put("skill", weakest);
        insight.put("label", labels.get(weakest));
        insight.put("practiceCount", counts.get(weakest));
        insight.put("practiceMinutes", minutes.get(weakest));
        insight.put("skillCounts", counts);
        insight.put("skillMinutes", minutes);
        if (totalPractices == 0) {
            insight.put("message", "还没有形成足够的学习记录。完成一轮听说读写练习后，我会根据你的真实投入给出优先建议。");
            insight.put("actionLabel", "开始阅读练习");
            insight.put("intent", "reading");
        } else {
            insight.put("message", "你当前最缺少「" + labels.get(weakest) + "」练习：已记录 "
                    + counts.get(weakest) + " 次、" + minutes.get(weakest) + " 分钟。建议下一轮优先补足这一项。");
            insight.put("actionLabel", "去练习" + labels.get(weakest));
            insight.put("intent", weakest);
        }
        return insight;
    }

    @PutMapping("/profile")
    public ApiResponse<UserProfile> updateProfile(HttpServletRequest request,
                                                  @RequestParam(defaultValue = "false") boolean clearBirthday,
                                                  @RequestBody UserProfile profile) {
        Long userId = getUserId(request);
        if (userId == 0L) return ApiResponse.error("未登录");
        UserProfile existing = profileRepo.findByUserId(userId).orElse(null);
        if (existing == null) return ApiResponse.error("用户资料不存在");
        if (profile.getDisplayName() != null && profile.getDisplayName().length() > 100) {
            throw BusinessException.badRequest("昵称不能超过 100 个字符");
        }
        if (profile.getBio() != null && profile.getBio().length() > 2000) {
            throw BusinessException.badRequest("个人简介不能超过 2000 个字符");
        }
        if (profile.getPreferredTags() != null && profile.getPreferredTags().length() > 2000) {
            throw BusinessException.badRequest("偏好标签数据过长");
        }
        if (profile.getDailyStudyGoalMinutes() != null
                && (profile.getDailyStudyGoalMinutes() < 5 || profile.getDailyStudyGoalMinutes() > 240)) {
            throw BusinessException.badRequest("每日学习目标必须在 5 到 240 分钟之间");
        }
        if (profile.getWeeklyStudyGoalDays() != null
                && (profile.getWeeklyStudyGoalDays() < 1 || profile.getWeeklyStudyGoalDays() > 7)) {
            throw BusinessException.badRequest("每周学习目标必须在 1 到 7 天之间");
        }
        if (profile.getStreakGoalDays() != null
                && (profile.getStreakGoalDays() < 3 || profile.getStreakGoalDays() > 365)) {
            throw BusinessException.badRequest("连续学习目标必须在 3 到 365 天之间");
        }
        if (profile.getDisplayName() != null) existing.setDisplayName(profile.getDisplayName());
        if (profile.getBio() != null) existing.setBio(profile.getBio());
        if (profile.getGender() != null) existing.setGender(profile.getGender());
        if (clearBirthday) existing.setBirthday(null);
        else if (profile.getBirthday() != null) existing.setBirthday(profile.getBirthday());
        if (profile.getNativeLanguage() != null) existing.setNativeLanguage(profile.getNativeLanguage());
        if (profile.getTargetLanguage() != null) existing.setTargetLanguage(profile.getTargetLanguage());
        if (profile.getDailyWordGoal() != null) existing.setDailyWordGoal(profile.getDailyWordGoal());
        if (profile.getDailyStudyGoalMinutes() != null) existing.setDailyStudyGoalMinutes(profile.getDailyStudyGoalMinutes());
        if (profile.getWeeklyStudyGoalDays() != null) existing.setWeeklyStudyGoalDays(profile.getWeeklyStudyGoalDays());
        if (profile.getStreakGoalDays() != null) existing.setStreakGoalDays(profile.getStreakGoalDays());
        if (profile.getDailyReminder() != null) existing.setDailyReminder(profile.getDailyReminder());
        if (profile.getReminderTime() != null) {
            if (!profile.getReminderTime().matches("^(?:[01]\\d|2[0-3]):[0-5]\\d$")) {
                throw BusinessException.badRequest("提醒时间格式必须为 HH:mm");
            }
            existing.setReminderTime(profile.getReminderTime());
        }
        if (profile.getAchievementNotify() != null) existing.setAchievementNotify(profile.getAchievementNotify());
        if (profile.getWeeklyReport() != null) existing.setWeeklyReport(profile.getWeeklyReport());
        if (profile.getPreferredTags() != null) existing.setPreferredTags(profile.getPreferredTags());
        if (profile.getDifficultyPreference() != null) existing.setDifficultyPreference(profile.getDifficultyPreference());
        if (profile.getAiGradingEnabled() != null) existing.setAiGradingEnabled(profile.getAiGradingEnabled());
        return ApiResponse.success(profileRepo.save(existing));
    }
}
