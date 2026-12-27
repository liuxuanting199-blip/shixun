package com.lexical.spark.controller;

import com.lexical.spark.exception.BusinessException;
import com.lexical.spark.service.AiLearningService;
import com.lexical.spark.service.MembershipService;
import com.lexical.spark.service.RagClient;
import com.lexical.spark.util.ApiResponse;
import org.springframework.http.CacheControl;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.http.codec.ServerSentEvent;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import reactor.core.publisher.Flux;

import java.util.Map;

/**
 * AI-backed listening, speaking and writing endpoints.
 * Browser speech APIs are a user-visible fallback only; they are never reported as AI scoring.
 */
@RestController
@RequestMapping("/api/v1")
public class SpeechController {

    private final RagClient ragClient;
    private final AiLearningService aiLearningService;
    private final MembershipService membershipService;

    public SpeechController(RagClient ragClient,
                            AiLearningService aiLearningService,
                            MembershipService membershipService) {
        this.ragClient = ragClient;
        this.aiLearningService = aiLearningService;
        this.membershipService = membershipService;
    }

    @PostMapping("/speech/tts")
    public ResponseEntity<byte[]> tts(@RequestBody TtsRequest request) {
        if (request.text() == null || request.text().isBlank()) {
            throw BusinessException.badRequest("text 不能为空");
        }
        if (request.text().length() > 5000) {
            throw BusinessException.badRequest("单次语音合成不能超过 5000 个字符");
        }
        Long userId = currentUserId();
        membershipService.assertAvailable(userId, MembershipService.TTS_AI);
        byte[] audio = ragClient.synthesize(request.text().trim(), request.voice(), request.effectiveSpeed());
        membershipService.consume(userId, MembershipService.TTS_AI, 1);
        return ResponseEntity.ok()
                .cacheControl(CacheControl.noStore())
                .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=lexical-spark-tts.mp3")
                .contentType(MediaType.parseMediaType("audio/mpeg"))
                .body(audio);
    }

    @PostMapping(value = "/speech/stt/recognize", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ApiResponse<Map<String, Object>> sttRecognize(
            @RequestParam("audio") MultipartFile audio,
            @RequestParam(value = "reference", required = false, defaultValue = "") String reference,
            @RequestParam(value = "lang", required = false, defaultValue = "en") String lang) {
        if (audio.isEmpty()) throw BusinessException.badRequest("录音文件不能为空");
        if (audio.getSize() > 15L * 1024 * 1024) {
            throw BusinessException.badRequest("录音文件不能超过 15MB");
        }
        Map<String, Object> result = ragClient.transcribe(audio, reference, lang);
        result.put("aiPowered", true);
        return ApiResponse.success(result);
    }

    @PostMapping(value = "/speech/stt/feedback/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<ServerSentEvent<AiLearningService.WritingStreamEvent>> speakingFeedbackStream(
            @RequestBody SpeakingFeedbackRequest request) {
        Long userId = currentUserId();
        return aiLearningService.evaluateSpeakingFeedbackStream(userId, request.reference(), request.transcript(),
                        request.transcriptMatch(), request.missingWords(), request.extraWords())
                .map(event -> ServerSentEvent.builder(event).event(event.type()).build())
                .onErrorResume(error -> Flux.just(ServerSentEvent.builder(new AiLearningService.WritingStreamEvent(
                        "error", null, null, error.getMessage() == null ? "AI 口语建议失败，请稍后重试" : error.getMessage()))
                        .event("error").build()));
    }

    @PostMapping("/speech/conversation/evaluate")
    public ApiResponse<Map<String, Object>> speakingConversation(
            @RequestBody SpeakingConversationRequest request) {
        return ApiResponse.success(aiLearningService.evaluateSpeakingConversation(
                currentUserId(), request.storyId(), request.chapterId(), request.storyTitle(), request.chapterTitle(),
                request.storyContext(), request.prompt(), request.transcript(), request.cefrLevel()));
    }

    @PostMapping("/writing/evaluate")
    public ApiResponse<Map<String, Object>> writingEvaluate(@RequestBody WritingRequest request) {
        return ApiResponse.success(aiLearningService.evaluateWriting(
                currentUserId(), request.text(), request.prompt(), request.cefrLevel()));
    }

    @PostMapping("/writing/evaluate/basic")
    public ApiResponse<Map<String, Object>> writingBasicEvaluate(@RequestBody WritingRequest request) {
        currentUserId();
        return ApiResponse.success(aiLearningService.evaluateWritingBasic(
                request.text(), request.prompt(), request.cefrLevel()));
    }

    @PostMapping(value = "/writing/evaluate/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<ServerSentEvent<AiLearningService.WritingStreamEvent>> writingEvaluateStream(
            @RequestBody WritingRequest request) {
        Long userId = currentUserId();
        return aiLearningService.evaluateWritingStream(
                        userId, request.text(), request.prompt(), request.cefrLevel())
                .map(event -> ServerSentEvent.builder(event).event(event.type()).build())
                .onErrorResume(error -> Flux.just(ServerSentEvent
                        .builder(new AiLearningService.WritingStreamEvent(
                                "error", null, null, "AI 评测失败，请稍后重试"))
                        .event("error")
                        .build()));
    }

    private Long currentUserId() {
        Long userId = AuthController.currentUserId();
        if (userId == null) throw BusinessException.unauthorized("未登录或登录已过期");
        return userId;
    }

    public record TtsRequest(String text, String voice, Double speed, Double rate) {
        public double effectiveSpeed() {
            Double value = speed == null ? rate : speed;
            return value == null ? 1.0 : Math.max(0.5, Math.min(2.0, value));
        }
    }

    public record WritingRequest(String text, String prompt, String cefrLevel) {}
    public record SpeakingFeedbackRequest(String reference, String transcript, Integer transcriptMatch,
                                          java.util.List<String> missingWords, java.util.List<String> extraWords) {}
    public record SpeakingConversationRequest(Long storyId, Long chapterId, String storyTitle, String chapterTitle,
                                              String storyContext, String prompt, String transcript, String cefrLevel) {}
}
