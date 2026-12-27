package com.lexical.spark.controller;

import com.lexical.spark.entity.UserStory;
import com.lexical.spark.exception.BusinessException;
import com.lexical.spark.service.AiStoryGenerationService;
import com.lexical.spark.service.UserStoryService;
import com.lexical.spark.util.ApiResponse;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.regex.Pattern;

@RestController
@RequestMapping("/api/v1/user-stories")
public class UserStoryController {
    private static final Pattern CLIENT_REQUEST_ID = Pattern.compile("[A-Za-z0-9._:-]{8,128}");
    private final UserStoryService userStoryService;
    private final AiStoryGenerationService aiStoryGenerationService;

    public UserStoryController(UserStoryService userStoryService, AiStoryGenerationService aiStoryGenerationService) {
        this.userStoryService = userStoryService;
        this.aiStoryGenerationService = aiStoryGenerationService;
    }

    @GetMapping
    public ApiResponse<Map<String, Object>> list() {
        List<Map<String, Object>> list = userStoryService.listMine(userId());
        return ApiResponse.success(Map.of("list", list, "total", list.size()));
    }

    @PostMapping
    public ApiResponse<Map<String, Object>> create(@RequestBody Map<String, Object> request) {
        Object rawOption = request.get("option");
        if (!(rawOption instanceof Map<?, ?> raw)) throw BusinessException.badRequest("请选择一个故事开场");
        Map<String, Object> option = new LinkedHashMap<>();
        raw.forEach((key, value) -> { if (key instanceof String name) option.put(name, value); });
        aiStoryGenerationService.moderateUserStoryOption(option);
        return ApiResponse.success(userStoryService.create(userId(), request));
    }

    @GetMapping("/{id}")
    public ApiResponse<Map<String, Object>> get(@PathVariable Long id) {
        return ApiResponse.success(userStoryService.getMine(userId(), id));
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        userStoryService.deleteMine(userId(), id);
        return ApiResponse.success((Void) null);
    }

    @PostMapping("/{id}/submit")
    public ApiResponse<Map<String, Object>> submit(@PathVariable Long id, @RequestBody Map<String, Object> request) {
        if (!Boolean.TRUE.equals(request.get("consent"))) {
            throw BusinessException.badRequest("请先确认你有权公开这段故事并同意管理员审核");
        }
        Long currentUserId = userId();
        UserStory story = userStoryService.getMineEntity(currentUserId, id);
        if (!Boolean.TRUE.equals(story.getCompleted())) {
            throw BusinessException.badRequest("请先完成这段故事，再申请公开");
        }
        aiStoryGenerationService.moderateForPublication(userStoryService.publicationText(story));
        return ApiResponse.success(userStoryService.submit(currentUserId, id, true));
    }

    @PostMapping("/{id}/complete")
    public ApiResponse<Map<String, Object>> complete(@PathVariable Long id) {
        return ApiResponse.success(userStoryService.complete(userId(), id));
    }

    @PostMapping("/{id}/turns")
    public ApiResponse<Map<String, Object>> continueStory(@PathVariable Long id, @RequestBody Map<String, Object> request) {
        Long currentUserId = userId();
        String clientRequestId = request.get("clientRequestId") instanceof String value ? value.trim() : UUID.randomUUID().toString();
        if (!CLIENT_REQUEST_ID.matcher(clientRequestId).matches()) {
            throw BusinessException.badRequest("续写请求标识无效，请刷新页面后重试");
        }
        Map<String, Object> replay = userStoryService.findTurnResponse(currentUserId, id, clientRequestId);
        if (replay != null) return ApiResponse.success(replay);
        UserStory story = userStoryService.getMineEntity(currentUserId, id);
        List<Map<String, Object>> savedTurns = userStoryService.turns(story);
        if (savedTurns.size() >= UserStoryService.MAX_TURNS) throw BusinessException.badRequest("这段故事已达到互动幕数上限");
        String reply = request.get("reply") instanceof String value ? value.trim() : "";
        List<AiStoryGenerationService.StoryHistoryItem> history = new ArrayList<>();
        // Bound context to recent turns so bilingual history cannot grow until
        // the safety/model request exceeds provider limits.
        for (Map<String, Object> turn : savedTurns.stream().skip(Math.max(0, savedTurns.size() - 2)).toList()) {
            Object userReply = turn.get("userReply");
            if (userReply instanceof String value) history.add(new AiStoryGenerationService.StoryHistoryItem("user", value.substring(0, Math.min(value.length(), 240))));
            Object assistant = turn.get("assistant");
            if (assistant instanceof Map<?, ?> response) {
                String english = String.valueOf(response.get("narrativeEnglish") == null ? "" : response.get("narrativeEnglish"));
                String chinese = String.valueOf(response.get("narrativeChinese") == null ? "" : response.get("narrativeChinese"));
                String compact = english + "\n" + chinese;
                history.add(new AiStoryGenerationService.StoryHistoryItem("assistant", compact.substring(0, Math.min(compact.length(), 700))));
            }
        }
        AiStoryGenerationService.StoryTurnRequest turnRequest = new AiStoryGenerationService.StoryTurnRequest(
                story.getTheme(), story.getCefrLevel(), story.getTitle(), story.getPremise(),
                story.getOpeningEnglish(), history, reply);
        Map<String, Object> turn = aiStoryGenerationService.continueStory(currentUserId, turnRequest);
        return ApiResponse.success(userStoryService.appendTurn(currentUserId, id, reply, clientRequestId, turn));
    }

    private Long userId() {
        Long id = AuthController.currentUserId();
        if (id == null) throw BusinessException.unauthorized("未登录或登录已过期");
        return id;
    }
}
