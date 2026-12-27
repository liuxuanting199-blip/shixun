package com.lexical.spark.controller;

import com.lexical.spark.entity.Chapter;
import com.lexical.spark.entity.Story;
import com.lexical.spark.repository.ChapterRepository;
import com.lexical.spark.repository.StoryRepository;
import com.lexical.spark.service.ContentImportService;
import com.lexical.spark.service.ContentIndexingJobService;
import com.lexical.spark.util.ApiResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.web.bind.annotation.*;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/admin/stories")
public class AdminStoryController {

    private final StoryRepository repo;
    private final ChapterRepository chapterRepo;
    private final ContentImportService contentImportService;
    private final ContentIndexingJobService indexingJobs;

    public AdminStoryController(StoryRepository repo, ChapterRepository chapterRepo,
                                ContentImportService contentImportService, ContentIndexingJobService indexingJobs) {
        this.repo = repo;
        this.chapterRepo = chapterRepo;
        this.contentImportService = contentImportService;
        this.indexingJobs = indexingJobs;
    }

    @GetMapping
    public ApiResponse<Map<String, Object>> list(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int pageSize,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String cefrLevel) {
        Pageable pageable = PageRequest.of(Math.max(0, page - 1), Math.min(Math.max(pageSize, 1), 100), Sort.by(Sort.Direction.DESC, "updatedAt"));
        Page<Story> p;
        if (keyword != null && !keyword.isBlank()) p = repo.findByTitleContainingIgnoreCaseOrTitleCnContainingIgnoreCase(keyword.strip(), keyword.strip(), pageable);
        else if (status != null && category != null && !category.isBlank()) p = repo.findByStatusAndCategory(status, category, pageable);
        else if (status != null && cefrLevel != null && !cefrLevel.isBlank()) p = repo.findByStatusAndCefrLevel(status, cefrLevel, pageable);
        else if (status != null) p = repo.findByStatus(status, pageable);
        else if (category != null && !category.isBlank()) p = repo.findByCategory(category, pageable);
        else if (cefrLevel != null && !cefrLevel.isBlank()) p = repo.findByCefrLevel(cefrLevel, pageable);
        else p = repo.findAll(pageable);
        // 动态计算每个故事的章节数，避免反规范化字段 totalChapters 不同步
        List<Story> stories = p.getContent().stream().peek(s ->
            s.setTotalChapters((int) chapterRepo.countByStoryId(s.getId()))
        ).toList();
        Map<String, Object> result = new HashMap<>();
        result.put("list", stories);
        result.put("total", p.getTotalElements());
        result.put("page", page);
        result.put("pageSize", pageSize);
        result.put("totalPages", p.getTotalPages());
        return ApiResponse.success(result);
    }

    @GetMapping("/{id}")
    public ApiResponse<Story> getById(@PathVariable Long id) {
        Story story = repo.findById(id).orElse(null);
        if (story == null) {
            return ApiResponse.error("故事不存在");
        }
        // 动态计算章节数
        story.setTotalChapters((int) chapterRepo.countByStoryId(id));
        return ApiResponse.success(story);
    }

    @PutMapping("/{id}")
    @Transactional
    public ApiResponse<Story> update(@PathVariable Long id, @RequestBody Story story) {
        Story existing = repo.findById(id).orElse(null);
        if (existing == null) {
            return ApiResponse.error("故事不存在");
        }
        // 仅更新可编辑内容字段，避免请求体覆盖统计值、主键和创建时间。
        if (story.getTitle() != null) existing.setTitle(story.getTitle());
        existing.setTitleCn(story.getTitleCn());
        existing.setSubtitle(story.getSubtitle());
        existing.setDescription(story.getDescription());
        existing.setCoverImageUrl(story.getCoverImageUrl());
        if (story.getCefrLevel() != null) existing.setCefrLevel(story.getCefrLevel());
        if (story.getCategory() != null) existing.setCategory(story.getCategory());
        if (story.getDifficulty() != null) existing.setDifficulty(story.getDifficulty());
        if (story.getEstimatedMinutes() != null) existing.setEstimatedMinutes(story.getEstimatedMinutes());
        if (story.getStatus() != null) {
            if (story.getStatus() == 2) contentImportService.assertStoryPublishable(id);
            existing.setStatus(story.getStatus());
        }
        if (story.getPublishedAt() != null) existing.setPublishedAt(story.getPublishedAt());
        existing.setTags(story.getTags());
        existing.setObjectives(story.getObjectives());
        existing.setAudience(story.getAudience());
        existing.setLevelColor(story.getLevelColor());
        // 重新计算章节数，避免 totalChapters 不同步
        int chapterCount = (int) chapterRepo.countByStoryId(id);
        existing.setTotalChapters(chapterCount);
        return ApiResponse.success(repo.save(existing));
    }

    @PostMapping
    public ApiResponse<Story> create(@RequestBody Story story) {
        story.setId(null);
        story.setStatus(0);
        story.setViewCount(0);
        story.setLikeCount(0);
        story.setStudentsCount(0);
        story.setReviewCount(0);
        story.setTotalChapters(0);
        story.setRating(java.math.BigDecimal.ZERO);
        return ApiResponse.success(repo.save(story));
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        repo.deleteById(id);
        return ApiResponse.success(null);
    }

    @GetMapping("/{id}/chapters")
    public ApiResponse<List<Chapter>> getChapters(@PathVariable Long id) {
        List<Chapter> chapters = chapterRepo.findByStoryIdOrderByOrderIndexAsc(id);
        return ApiResponse.success(chapters);
    }

    @PostMapping("/{id}/chapters")
    @Transactional
    public ApiResponse<Chapter> createChapter(@PathVariable Long id, @RequestBody Chapter chapter) {
        Story story = repo.findById(id).orElse(null);
        if (story == null) {
            return ApiResponse.error("故事不存在");
        }
        chapter.setId(null); // 确保创建新记录
        chapter.setStoryId(id);
        chapter.setOrderIndex(chapter.getChapterNumber());
        Chapter saved = chapterRepo.save(chapter);
        contentImportService.recordRevisionAndValidateRights(saved, Boolean.TRUE.equals(chapter.getRightsConfirmed()));
        scheduleIndexAfterCommit(saved);
        // 更新故事的 totalChapters
        long count = chapterRepo.countByStoryId(id);
        story.setTotalChapters((int) count);
        repo.save(story);
        return ApiResponse.success(saved);
    }

    @PutMapping("/{storyId}/chapters/{chapterId}")
    @Transactional
    public ApiResponse<Chapter> updateChapter(@PathVariable Long storyId, @PathVariable Long chapterId, @RequestBody Chapter chapter) {
        Chapter existing = chapterRepo.findById(chapterId).orElse(null);
        if (existing == null) {
            return ApiResponse.error("章节不存在");
        }
        if (!existing.getStoryId().equals(storyId)) {
            return ApiResponse.error("章节不属于该故事");
        }
        if (chapter.getTitle() != null) existing.setTitle(chapter.getTitle());
        if (chapter.getTitleCn() != null) existing.setTitleCn(chapter.getTitleCn());
        if (chapter.getReadingContentEn() != null) existing.setReadingContentEn(chapter.getReadingContentEn());
        if (chapter.getReadingContentCn() != null) existing.setReadingContentCn(chapter.getReadingContentCn());
        if (chapter.getChapterNumber() != null) {
            existing.setChapterNumber(chapter.getChapterNumber());
            existing.setOrderIndex(chapter.getChapterNumber());
        }
        if (chapter.getEstimatedMinutes() != null) existing.setEstimatedMinutes(chapter.getEstimatedMinutes());
        if (chapter.getStatus() != null) existing.setStatus(chapter.getStatus());
        if (chapter.getAudioUrl() != null) existing.setAudioUrl(chapter.getAudioUrl());
        if (chapter.getSubtitleUrl() != null) existing.setSubtitleUrl(chapter.getSubtitleUrl());
        if (chapter.getAiContextInsight() != null) existing.setAiContextInsight(chapter.getAiContextInsight());
        if (chapter.getCulturalTips() != null) existing.setCulturalTips(chapter.getCulturalTips());
        Chapter saved = chapterRepo.save(existing);
        contentImportService.recordRevisionAndValidateRights(saved, Boolean.TRUE.equals(chapter.getRightsConfirmed()));
        scheduleIndexAfterCommit(saved);
        return ApiResponse.success(saved);
    }

    @DeleteMapping("/{storyId}/chapters/{chapterId}")
    public ApiResponse<Void> deleteChapter(@PathVariable Long storyId, @PathVariable Long chapterId) {
        Chapter chapter = chapterRepo.findById(chapterId).orElse(null);
        if (chapter == null) {
            return ApiResponse.error("章节不存在");
        }
        if (!chapter.getStoryId().equals(storyId)) {
            return ApiResponse.error("章节不属于该故事");
        }
        chapterRepo.deleteById(chapterId);
        // 重新计算章节数
        int chapterCount = (int) chapterRepo.countByStoryId(storyId);
        Story story = repo.findById(storyId).orElse(null);
        if (story != null) {
            story.setTotalChapters(chapterCount);
            repo.save(story);
        }
        return ApiResponse.success(null);
    }

    @PutMapping("/{storyId}/chapters/order")
    @Transactional
    public ApiResponse<List<Chapter>> reorderChapters(@PathVariable Long storyId, @RequestBody Map<String, List<Long>> body) {
        List<Chapter> existing = chapterRepo.findByStoryIdOrderByOrderIndexAsc(storyId);
        List<Long> ids = body.get("chapterIds");
        if (ids == null || ids.size() != existing.size() || !existing.stream().map(Chapter::getId).collect(java.util.stream.Collectors.toSet()).equals(new java.util.HashSet<>(ids))) {
            return ApiResponse.error("章节排序数据无效");
        }
        Map<Long, Chapter> byId = existing.stream().collect(java.util.stream.Collectors.toMap(Chapter::getId, c -> c));
        for (int i = 0; i < ids.size(); i++) {
            Chapter chapter = byId.get(ids.get(i));
            chapter.setOrderIndex(i + 1);
            chapter.setChapterNumber(i + 1);
        }
        return ApiResponse.success(chapterRepo.saveAll(existing));
    }

    @GetMapping("/{storyId}/readiness")
    public ApiResponse<Map<String, Object>> readiness(@PathVariable Long storyId) {
        Story story = repo.findById(storyId).orElse(null);
        if (story == null) return ApiResponse.error("故事不存在");
        List<Chapter> chapters = chapterRepo.findByStoryIdOrderByOrderIndexAsc(storyId);
        List<Map<String, String>> blockers = new java.util.ArrayList<>();
        if (story.getTitle() == null || story.getTitle().isBlank()) blockers.add(Map.of("field", "title", "message", "请填写英文标题"));
        if (story.getCefrLevel() == null || story.getCefrLevel().isBlank()) blockers.add(Map.of("field", "cefrLevel", "message", "请选择 CEFR 等级"));
        if (chapters.isEmpty()) blockers.add(Map.of("field", "chapters", "message", "至少需要一个章节"));
        for (int i = 0; i < chapters.size(); i++) {
            Chapter c = chapters.get(i);
            if (c.getChapterNumber() == null || c.getChapterNumber() != i + 1) blockers.add(Map.of("field", "chapters", "message", "章节序号必须从 1 开始连续排列"));
            if (c.getReadingContentEn() == null || c.getReadingContentEn().isBlank()) blockers.add(Map.of("field", "chapter-" + c.getId(), "message", "第 " + (i + 1) + " 章缺少英文正文"));
        }
        Map<String, Object> data = new HashMap<>();
        data.put("ready", blockers.isEmpty()); data.put("blockers", blockers); data.put("chapterCount", chapters.size());
        return ApiResponse.success(data);
    }

    private void scheduleIndexAfterCommit(Chapter chapter) {
        if (chapter.getStatus() == null || chapter.getStatus() != 2) return;
        org.springframework.transaction.support.TransactionSynchronizationManager.registerSynchronization(
                new org.springframework.transaction.support.TransactionSynchronization() {
                    @Override public void afterCommit() { indexingJobs.indexPublishedChapter(chapter.getId()); }
                });
    }
}
