package com.lexical.spark.controller;

import com.lexical.spark.entity.AiQuotaUsage;
import com.lexical.spark.entity.AuditLog;
import com.lexical.spark.entity.Story;
import com.lexical.spark.entity.UserStudyRecord;
import com.lexical.spark.repository.AiQuotaUsageRepository;
import com.lexical.spark.repository.AuditLogRepository;
import com.lexical.spark.repository.StoryRepository;
import com.lexical.spark.repository.UserRepository;
import com.lexical.spark.repository.UserStudyRecordRepository;
import com.lexical.spark.util.ApiResponse;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

/** Returns only persisted operational records; no synthetic analytics are generated here. */
@RestController
@RequestMapping("/api/v1/admin/operations")
public class AdminOperationsController {
    private final UserRepository users;
    private final UserStudyRecordRepository studyRecords;
    private final StoryRepository stories;
    private final AiQuotaUsageRepository aiUsage;
    private final AuditLogRepository auditLogs;

    public AdminOperationsController(UserRepository users, UserStudyRecordRepository studyRecords,
                                     StoryRepository stories, AiQuotaUsageRepository aiUsage,
                                     AuditLogRepository auditLogs) {
        this.users = users; this.studyRecords = studyRecords; this.stories = stories;
        this.aiUsage = aiUsage; this.auditLogs = auditLogs;
    }

    @GetMapping("/metrics")
    public ApiResponse<Map<String, Object>> metrics(@RequestParam(defaultValue = "7") int days) {
        int safeDays = Math.max(1, Math.min(days, 90));
        LocalDate start = LocalDate.now().minusDays(safeDays - 1);
        List<UserStudyRecord> records = studyRecords.findAll().stream()
                .filter(record -> record.getStudyDate() != null && !record.getStudyDate().isBefore(start)).toList();
        List<AiQuotaUsage> usages = aiUsage.findAll().stream()
                .filter(usage -> usage.getUsageDate() != null && !usage.getUsageDate().isBefore(start)).toList();
        Map<LocalDate, List<UserStudyRecord>> byDate = records.stream().collect(Collectors.groupingBy(UserStudyRecord::getStudyDate));
        List<Map<String, Object>> daily = new ArrayList<>();
        for (int i = 0; i < safeDays; i++) {
            LocalDate date = start.plusDays(i);
            List<UserStudyRecord> dayRecords = byDate.getOrDefault(date, List.of());
            Map<String, Long> activities = dayRecords.stream().collect(Collectors.groupingBy(
                    record -> normalizeActivity(record.getActivityType()), Collectors.counting()));
            Map<String, Object> point = new LinkedHashMap<>();
            point.put("date", date.toString()); point.put("activeUsers", dayRecords.stream().map(UserStudyRecord::getUserId).distinct().count());
            point.put("minutes", dayRecords.stream().map(UserStudyRecord::getDurationMinutes).filter(Objects::nonNull).mapToInt(Integer::intValue).sum());
            point.put("reading", activities.getOrDefault("reading", 0L)); point.put("listening", activities.getOrDefault("listening", 0L));
            point.put("speaking", activities.getOrDefault("speaking", 0L)); point.put("writing", activities.getOrDefault("writing", 0L));
            daily.add(point);
        }
        Map<Long, Story> storyMap = stories.findAllById(records.stream().map(UserStudyRecord::getStoryId).filter(Objects::nonNull).distinct().toList())
                .stream().collect(Collectors.toMap(Story::getId, Function.identity()));
        List<Map<String, Object>> contentRanking = records.stream().filter(record -> record.getStoryId() != null)
                .collect(Collectors.groupingBy(UserStudyRecord::getStoryId, Collectors.counting())).entrySet().stream()
                .sorted(Map.Entry.<Long, Long>comparingByValue().reversed()).limit(10).map(entry -> {
                    Story story = storyMap.get(entry.getKey()); Map<String, Object> item = new LinkedHashMap<>();
                    item.put("storyId", entry.getKey()); item.put("title", story == null ? "故事 #" + entry.getKey() : story.getTitle());
                    item.put("titleCn", story == null ? "" : story.getTitleCn()); item.put("activities", entry.getValue()); return item;
                }).toList();
        Map<String, Long> aiByFeature = usages.stream().collect(Collectors.groupingBy(
                usage -> usage.getFeatureCode() == null ? "unknown" : usage.getFeatureCode(),
                Collectors.summingLong(usage -> usage.getUsedUnits() == null ? 0 : usage.getUsedUnits())));
        LocalDateTime registeredSince = LocalDateTime.now().minusDays(safeDays - 1L).withHour(0).withMinute(0).withSecond(0).withNano(0);
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("days", safeDays); result.put("registeredUsers", users.countCreatedAfter(registeredSince));
        result.put("activeUsers", records.stream().map(UserStudyRecord::getUserId).distinct().count());
        result.put("studyMinutes", records.stream().map(UserStudyRecord::getDurationMinutes).filter(Objects::nonNull).mapToInt(Integer::intValue).sum());
        result.put("studyActivities", records.size()); result.put("aiUsageUnits", usages.stream().map(AiQuotaUsage::getUsedUnits).filter(Objects::nonNull).mapToInt(Integer::intValue).sum());
        result.put("aiByFeature", aiByFeature); result.put("daily", daily); result.put("contentRanking", contentRanking);
        result.put("generatedAt", LocalDateTime.now());
        return ApiResponse.success(result);
    }

    @GetMapping("/audit-logs")
    public ApiResponse<Map<String, Object>> auditLogs(@RequestParam(defaultValue = "1") int page,
                                                       @RequestParam(defaultValue = "30") int pageSize) {
        int safeSize = Math.max(1, Math.min(pageSize, 100));
        var resultPage = auditLogs.findAll(PageRequest.of(Math.max(0, page - 1), safeSize, Sort.by(Sort.Direction.DESC, "createdAt")));
        List<Map<String, Object>> list = resultPage.getContent().stream().map(log -> {
            Map<String, Object> item = new LinkedHashMap<>(); item.put("id", log.getId()); item.put("adminId", log.getAdminId());
            item.put("action", log.getAction()); item.put("targetType", log.getTargetType()); item.put("targetId", log.getTargetId());
            item.put("details", log.getDetails()); item.put("ipAddress", log.getIpAddress()); item.put("createdAt", log.getCreatedAt()); return item;
        }).toList();
        return ApiResponse.success(Map.of("list", list, "total", resultPage.getTotalElements(), "page", resultPage.getNumber() + 1, "totalPages", resultPage.getTotalPages()));
    }

    private String normalizeActivity(String activity) { return activity == null ? "other" : activity.trim().toLowerCase(Locale.ROOT); }
}
