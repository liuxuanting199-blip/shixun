package com.lexical.spark.controller;

import com.lexical.spark.service.ContentIndexingService;
import com.lexical.spark.service.RagClient;
import com.lexical.spark.util.ApiResponse;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/admin/rag")
public class AdminRagController {
    private final ContentIndexingService indexingService;

    public AdminRagController(ContentIndexingService indexingService) {
        this.indexingService = indexingService;
    }

    @PostMapping("/reindex/chapters/{chapterId}")
    public ApiResponse<RagClient.IngestResponse> reindexChapter(@PathVariable Long chapterId) {
        return ApiResponse.success(indexingService.indexChapter(chapterId));
    }

    @PostMapping("/reindex/published")
    public ApiResponse<RagClient.IngestResponse> reindexPublished() {
        return ApiResponse.success(indexingService.indexAllPublished());
    }
}
