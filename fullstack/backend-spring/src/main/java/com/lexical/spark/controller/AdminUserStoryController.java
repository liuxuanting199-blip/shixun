package com.lexical.spark.controller;

import com.lexical.spark.service.UserStoryService;
import com.lexical.spark.util.ApiResponse;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/admin/user-story-submissions")
public class AdminUserStoryController {
    private final UserStoryService userStoryService;

    public AdminUserStoryController(UserStoryService userStoryService) {
        this.userStoryService = userStoryService;
    }

    @GetMapping
    public ApiResponse<Map<String, Object>> list(@RequestParam(defaultValue = "pending_review") String status) {
        List<Map<String, Object>> list;
        list = userStoryService.listAdmin(status);
        return ApiResponse.success(Map.of("list", list, "total", list.size()));
    }

    @GetMapping("/{id}")
    public ApiResponse<Map<String, Object>> detail(@PathVariable Long id) {
        return ApiResponse.success(userStoryService.getAdmin(id));
    }

    @PostMapping("/{id}/approve")
    public ApiResponse<Map<String, Object>> approve(@PathVariable Long id) {
        return ApiResponse.success(userStoryService.approve(id));
    }

    @PostMapping("/{id}/reject")
    public ApiResponse<Map<String, Object>> reject(@PathVariable Long id, @RequestBody Map<String, Object> body) {
        return ApiResponse.success(userStoryService.reject(id, body.get("feedback") == null ? "" : String.valueOf(body.get("feedback"))));
    }
}
