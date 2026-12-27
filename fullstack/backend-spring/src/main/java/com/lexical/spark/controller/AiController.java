package com.lexical.spark.controller;

import com.lexical.spark.exception.BusinessException;
import com.lexical.spark.service.AiLearningService;
import com.lexical.spark.service.AiStoryGenerationService;
import com.lexical.spark.service.FloatingAssistantService;
import com.lexical.spark.service.MembershipService;
import com.lexical.spark.util.ApiResponse;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.MediaType;
import org.springframework.http.codec.ServerSentEvent;
import reactor.core.publisher.Flux;
import jakarta.servlet.http.HttpServletResponse;

import java.util.LinkedHashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/ai")
public class AiController {

    private final AiLearningService aiLearningService;
    private final FloatingAssistantService floatingAssistantService;
    private final MembershipService membershipService;
    private final AiStoryGenerationService aiStoryGenerationService;

    public AiController(AiLearningService aiLearningService,
                        FloatingAssistantService floatingAssistantService,
                        MembershipService membershipService,
                        AiStoryGenerationService aiStoryGenerationService) {
        this.aiLearningService = aiLearningService;
        this.floatingAssistantService = floatingAssistantService;
        this.membershipService = membershipService;
        this.aiStoryGenerationService = aiStoryGenerationService;
    }

    /**
     * Global user-facing assistant endpoint. Context ids are validated server-side;
     * the browser never talks to MCP, ES, Milvus or the model provider directly.
     */
    @PostMapping("/assistant/ask")
    public ApiResponse<Map<String, Object>> askAssistant(@RequestBody AssistantQuestion request) {
        return ApiResponse.success(floatingAssistantService.answer(
                currentUserId(), request.question(), request.storyId(), request.chapterId(), request.context()));
    }

    @PostMapping(value = "/assistant/ask/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<ServerSentEvent<FloatingAssistantService.AssistantStreamEvent>> askAssistantStream(
            @RequestBody AssistantQuestion request, HttpServletResponse response) {
        // Required when the application is behind Nginx: otherwise a proxy may
        // buffer all SSE chunks and make a streamed model answer look synchronous.
        response.setHeader("X-Accel-Buffering", "no");
        response.setHeader("Cache-Control", "no-cache, no-transform");
        response.setHeader("Connection", "keep-alive");
        return floatingAssistantService.answerStream(currentUserId(), request.question(), request.storyId(), request.chapterId(), request.context())
                .map(event -> ServerSentEvent.builder(event).event(event.type()).build())
                .onErrorResume(error -> Flux.just(ServerSentEvent.builder(
                        new FloatingAssistantService.AssistantStreamEvent("error", null, null,
                                error.getMessage() == null ? "镜灵暂时无法回答" : error.getMessage()))
                        .event("error").build()));
    }

    @PostMapping("/reading/ask")
    public ApiResponse<Map<String, Object>> askReading(@RequestBody ReadingQuestion request) {
        return ApiResponse.success(aiLearningService.answerReadingQuestion(
                currentUserId(), request.question(), request.storyId(), request.chapterId()));
    }

    @PostMapping("/reading/insight")
    public ApiResponse<Map<String, Object>> readingInsight(@RequestBody ReadingInsightRequest request) {
        return ApiResponse.success(aiLearningService.generateReadingInsight(
                currentUserId(), request.storyId(), request.chapterId()));
    }

    /** Generates three private story openings only after both request and result pass the safety gate. */
    @PostMapping("/story-options")
    public ApiResponse<Map<String, Object>> storyOptions(@RequestBody AiStoryGenerationService.StoryOptionsRequest request) {
        return ApiResponse.success(aiStoryGenerationService.generate(currentUserId(), request));
    }

    @PostMapping("/story-turn")
    public ApiResponse<Map<String, Object>> storyTurn(@RequestBody AiStoryGenerationService.StoryTurnRequest request) {
        Long userId = currentUserId();
        Map<String, Object> result = aiStoryGenerationService.continueStory(userId, request);
        membershipService.consume(userId, MembershipService.STORY_TURN_AI, 1);
        return ApiResponse.success(result);
    }

    @GetMapping("/quota")
    public ApiResponse<Map<String, Object>> quota() {
        Long userId = currentUserId();
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("assistant", membershipService.quota(userId, MembershipService.ASSISTANT_AI));
        result.put("reading", membershipService.quota(userId, MembershipService.READING_AI));
        result.put("writing", membershipService.quota(userId, MembershipService.WRITING_AI));
        result.put("speaking", membershipService.quota(userId, MembershipService.SPEAKING_AI));
        result.put("listening", membershipService.quota(userId, MembershipService.LISTENING_AI));
        result.put("tts", membershipService.quota(userId, MembershipService.TTS_AI));
        result.put("story", membershipService.quota(userId, MembershipService.STORY_AI));
        result.put("storyTurn", membershipService.quota(userId, MembershipService.STORY_TURN_AI));
        return ApiResponse.success(result);
    }

    private Long currentUserId() {
        Long userId = AuthController.currentUserId();
        if (userId == null) throw BusinessException.unauthorized("未登录或登录已过期");
        return userId;
    }

    public record ReadingQuestion(String question, Long storyId, Long chapterId) {}
    public record ReadingInsightRequest(Long storyId, Long chapterId) {}
    /** UI context is advisory learning state only; authorization remains based on validated ids and JWT. */
    public record AssistantQuestion(String question, Long storyId, Long chapterId, AssistantContext context) {}
    public record AssistantContext(String mode, String selectedWord, String wordMeaning, String activityHint) {}
}
