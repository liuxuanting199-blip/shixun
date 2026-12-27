package com.lexical.spark.controller;

import com.lexical.spark.entity.Chapter;
import com.lexical.spark.exception.BusinessException;
import com.lexical.spark.repository.ChapterRepository;
import com.lexical.spark.repository.StoryRepository;
import com.lexical.spark.util.ApiResponse;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/chapters")
public class ChapterController {

    private final ChapterRepository repo;
    private final StoryRepository storyRepository;

    public ChapterController(ChapterRepository repo, StoryRepository storyRepository) {
        this.repo = repo;
        this.storyRepository = storyRepository;
    }

    @GetMapping("/{id}")
    public ApiResponse<Chapter> detail(@PathVariable Long id) {
        Chapter chapter = repo.findById(id)
                .orElseThrow(() -> BusinessException.notFound("章节不存在"));
        if (chapter.getStatus() != 2) throw BusinessException.notFound("章节不存在");
        if (storyRepository.findById(chapter.getStoryId()).filter(story -> story.getStatus() == 2).isEmpty()) {
            throw BusinessException.notFound("章节不存在");
        }
        return ApiResponse.success(chapter);
    }

    @GetMapping("/by-story/{storyId}")
    public ApiResponse<List<Chapter>> byStory(@PathVariable Long storyId) {
        if (storyRepository.findById(storyId).filter(story -> story.getStatus() == 2).isEmpty()) {
            throw BusinessException.notFound("故事不存在");
        }
        return ApiResponse.success(repo.findByStoryIdAndStatusOrderByOrderIndexAsc(storyId, 2));
    }
}
