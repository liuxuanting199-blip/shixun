package com.lexical.spark.controller;

import com.lexical.spark.entity.Vocabulary;
import com.lexical.spark.repository.VocabularyRepository;
import com.lexical.spark.util.ApiResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/vocabulary")
public class VocabularyController {

    private final VocabularyRepository repo;

    public VocabularyController(VocabularyRepository repo) {
        this.repo = repo;
    }

    @GetMapping
    public ApiResponse<Map<String, Object>> list(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int pageSize,
            @RequestParam(required = false) String level,
            @RequestParam(required = false) Long storyId,
            @RequestParam(required = false) Long chapterId) {

        Pageable pageable = PageRequest.of(Math.max(0, page - 1), pageSize);
        Page<Vocabulary> p;
        if (storyId != null) {
            p = repo.findByStoryId(storyId, pageable);
        } else if (chapterId != null) {
            p = repo.findByChapterId(chapterId, pageable);
        } else if (level != null && !level.isEmpty()) {
            p = repo.findByCefrLevel(level, pageable);
        } else {
            p = repo.findAll(pageable);
        }

        Map<String, Object> result = new HashMap<>();
        result.put("list", p.getContent());
        result.put("total", p.getTotalElements());
        result.put("page", page);
        result.put("pageSize", pageSize);
        result.put("totalPages", p.getTotalPages());
        return ApiResponse.success(result);
    }

    @GetMapping("/{id}")
    public ApiResponse<Vocabulary> detail(@PathVariable Long id) {
        return ApiResponse.success(repo.findById(id).orElse(null));
    }
}