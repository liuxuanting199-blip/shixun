package com.lexical.spark.controller;

import com.lexical.spark.entity.Chapter;
import com.lexical.spark.entity.Story;
import com.lexical.spark.entity.Vocabulary;
import com.lexical.spark.exception.BusinessException;
import com.lexical.spark.repository.ChapterRepository;
import com.lexical.spark.repository.StoryRepository;
import com.lexical.spark.repository.VocabularyRepository;
import com.lexical.spark.service.WritingPromptService;
import com.lexical.spark.util.ApiResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/stories")
public class StoryController {

    private final StoryRepository storyRepo;
    private final ChapterRepository chapterRepo;
    private final VocabularyRepository vocabRepo;
    private final WritingPromptService writingPromptService;

    public StoryController(StoryRepository storyRepo, ChapterRepository chapterRepo, VocabularyRepository vocabRepo,
                           WritingPromptService writingPromptService) {
        this.storyRepo = storyRepo;
        this.chapterRepo = chapterRepo;
        this.vocabRepo = vocabRepo;
        this.writingPromptService = writingPromptService;
    }

    @GetMapping
    public ApiResponse<Map<String, Object>> list(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) String level,
            @RequestParam(required = false) String category) {

        Pageable pageable = PageRequest.of(Math.max(0, page - 1), pageSize, Sort.by(Sort.Direction.DESC, "createdAt"));
        Page<Story> p;
        if (level != null && !level.isEmpty()) {
            p = storyRepo.findByStatusAndCefrLevel(2, level, pageable);
        } else if (category != null && !category.isEmpty()) {
            p = storyRepo.findByStatusAndCategory(2, category, pageable);
        } else {
            p = storyRepo.findByStatus(2, pageable);
        }

        Map<String, Object> result = new HashMap<>();
        // 动态计算每个故事的章节数，避免反规范化字段 totalChapters 不同步
        List<Story> stories = p.getContent().stream().peek(s ->
            s.setTotalChapters((int) chapterRepo.countByStoryId(s.getId()))
        ).toList();
        result.put("list", stories);
        result.put("total", p.getTotalElements());
        result.put("page", page);
        result.put("pageSize", pageSize);
        result.put("totalPages", p.getTotalPages());
        return ApiResponse.success(result);
    }

    @GetMapping("/{id}")
    public ApiResponse<Map<String, Object>> detail(@PathVariable Long id) {
        Story story = storyRepo.findById(id)
                .orElseThrow(() -> BusinessException.notFound("故事不存在"));
        if (story.getStatus() != 2) throw BusinessException.notFound("故事不存在");
        List<Chapter> chapters = chapterRepo.findByStoryIdAndStatusOrderByOrderIndexAsc(id, 2);
        // 动态计算章节数，避免 stale totalChapters
        story.setTotalChapters(chapters.size());

        Map<String, Object> data = new HashMap<>();
        data.put("story", story);
        data.put("chapters", chapters);
        data.put("chapterList", chapters); // 兼容前端字段名
        return ApiResponse.success(data);
    }

    /**
     * 通过 storyId + chapterNumber 获取章节详情
     * 前端 URL: /api/v1/stories/{storyId}/chapters/{chapterNumber}
     * chapterNumber 是章节序号 (1, 2, 3...), 不是数据库主键
     *
     * 这是前端 Reading/Listening/Speaking/Writing 页面使用的核心接口
     */
    @GetMapping("/{storyId}/chapters/{chapterNumber}")
    public ApiResponse<Map<String, Object>> getChapterByNumber(
            @PathVariable Long storyId,
            @PathVariable Integer chapterNumber) {
        Story story = storyRepo.findById(storyId)
                .orElseThrow(() -> BusinessException.notFound("故事不存在"));
        if (story.getStatus() != 2) throw BusinessException.notFound("故事不存在");

        Chapter chapter = chapterRepo.findByStoryIdAndChapterNumberAndStatus(storyId, chapterNumber, 2)
                .orElseThrow(() -> BusinessException.notFound("章节不存在"));

        // 同时返回该章节的词汇 (取前20个)
        org.springframework.data.domain.Page<Vocabulary> wordPage = vocabRepo.findByChapterId(
            chapter.getId(),
            org.springframework.data.domain.PageRequest.of(0, 20)
        );
        List<Vocabulary> words = wordPage.getContent();

        Map<String, Object> data = new HashMap<>();
        data.put("chapter", chapter);
        data.put("story", story);
        data.put("vocabularies", words);
        data.put("writingPrompt", writingPromptService.generatePrompt(story, chapter).get("prompt"));
        return ApiResponse.success(data);
    }
}
