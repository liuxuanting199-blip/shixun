package com.lexical.spark.controller;

import com.lexical.spark.repository.*;
import com.lexical.spark.util.ApiResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/admin/stats")
public class AdminStatsController {

    private final UserRepository userRepo;
    private final StoryRepository storyRepo;
    private final ChapterRepository chapterRepo;
    private final VocabularyRepository vocabRepo;
    private final AdminUserRepository adminRepo;

    public AdminStatsController(UserRepository userRepo,
                                StoryRepository storyRepo,
                                ChapterRepository chapterRepo,
                                VocabularyRepository vocabRepo,
                                AdminUserRepository adminRepo) {
        this.userRepo = userRepo;
        this.storyRepo = storyRepo;
        this.chapterRepo = chapterRepo;
        this.vocabRepo = vocabRepo;
        this.adminRepo = adminRepo;
    }

    @GetMapping("/overview")
    public ApiResponse<Map<String, Object>> overview() {
        Map<String, Object> data = new LinkedHashMap<>();
        long userCount = userRepo.count();
        long storyCount = storyRepo.count();
        long chapterCount = chapterRepo.count();
        long vocabularyCount = vocabRepo.count();
        long adminCount = adminRepo.count();

        // 本月起始时间
        LocalDateTime monthStart = LocalDateTime.now().withDayOfMonth(1).withHour(0).withMinute(0).withSecond(0).withNano(0);

        // 本月新增故事数（已发布）
        long newStoriesThisMonth = storyRepo.countByStatusAndCreatedAtAfter(2, monthStart);

        // 活跃故事数（已发布）
        long activeStories = storyRepo.countByStatus(2);

        // 本月新增用户
        long newUsersThisMonth = userRepo.countCreatedAfter(monthStart);

        data.put("userCount", userCount);
        data.put("storyCount", storyCount);
        data.put("chapterCount", chapterCount);
        data.put("vocabularyCount", vocabularyCount);
        data.put("adminCount", adminCount);
        data.put("newStoriesThisMonth", newStoriesThisMonth);
        data.put("activeStories", activeStories);
        data.put("newUsersThisMonth", newUsersThisMonth);
        return ApiResponse.success(data);
    }
}