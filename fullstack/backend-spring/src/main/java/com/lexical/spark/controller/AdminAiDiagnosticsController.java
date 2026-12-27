package com.lexical.spark.controller;

import com.lexical.spark.util.ApiResponse;
import com.lexical.spark.service.RagClient;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.util.LinkedHashMap;
import java.util.Map;

/** Safe runtime diagnostics: no key, token, prompt, or provider response body is exposed. */
@RestController
@RequestMapping("/api/v1/admin/ai")
public class AdminAiDiagnosticsController {
    private final ObjectProvider<ChatClient.Builder> chatBuilder;
    private final String provider;
    private final String model;
    private final String baseUrl;
    private final String ragBaseUrl;
    private final String ragToken;
    private final RagClient ragClient;

    public AdminAiDiagnosticsController(ObjectProvider<ChatClient.Builder> chatBuilder,
                                        @Value("${spring.ai.model.chat:none}") String provider,
                                        @Value("${spring.ai.openai.chat.options.model:}") String model,
                                        @Value("${spring.ai.openai.base-url:}") String baseUrl,
                                        @Value("${lexical.rag.base-url:}") String ragBaseUrl,
                                        @Value("${lexical.rag.service-token:}") String ragToken,
                                        RagClient ragClient) {
        this.chatBuilder = chatBuilder; this.provider = provider; this.model = model;
        this.baseUrl = baseUrl; this.ragBaseUrl = ragBaseUrl; this.ragToken = ragToken;
        this.ragClient = ragClient;
    }

    @GetMapping("/status")
    public ApiResponse<Map<String, Object>> status() {
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("chatProvider", provider);
        data.put("chatModel", model);
        data.put("chatClientAvailable", chatBuilder.getIfAvailable() != null);
        data.put("chatBaseHost", hostOf(baseUrl));
        data.put("ragBaseHost", hostOf(ragBaseUrl));
        data.put("ragBaseEndpoint", safeEndpointOf(ragBaseUrl));
        data.put("ragServiceTokenConfigured", ragToken != null && !ragToken.isBlank());
        data.put("ragServiceConfigured", isConfigured(ragBaseUrl) && ragToken != null && !ragToken.isBlank());
        data.put("nextCheck", "Use a protected minimal text request and correlate its X-Request-Id in Spring and RAG logs.");
        return ApiResponse.success(data);
    }

    @PostMapping("/probe")
    public ApiResponse<Map<String, Object>> probe() {
        Map<String, Object> data = new LinkedHashMap<>();
        long chatStarted = System.nanoTime();
        try {
            ChatClient.Builder builder = chatBuilder.getIfAvailable();
            if (builder == null) throw new IllegalStateException("chat client unavailable");
            String reply = builder.build().prompt()
                    .system("You are a connectivity probe. Return exactly OK.")
                    .user("ping").call().content();
            data.put("chatReachable", reply != null && !reply.isBlank());
        } catch (Exception exception) {
            data.put("chatReachable", false);
            data.put("chatErrorType", exception.getClass().getSimpleName());
        }
        data.put("chatLatencyMs", (System.nanoTime() - chatStarted) / 1_000_000);
        Map<String, Object> rag = ragClient.health();
        data.put("ragBaseEndpoint", safeEndpointOf(ragBaseUrl));
        data.put("ragStatus", rag.getOrDefault("status", "unavailable"));
        data.put("ragDependencies", rag.getOrDefault("dependencies", Map.of()));
        data.put("models", rag.getOrDefault("models", Map.of()));
        data.put("checkedAt", java.time.Instant.now().toString());
        return ApiResponse.success(data);
    }

    private String hostOf(String address) {
        if (!isConfigured(address)) return "未配置";
        try { URI uri = URI.create(address); return uri.getHost() == null ? "configured" : uri.getHost(); }
        catch (Exception ignored) { return "configured"; }
    }

    private String safeEndpointOf(String address) {
        if (!isConfigured(address)) return "未配置";
        try {
            URI uri = URI.create(address);
            if (uri.getScheme() == null || uri.getHost() == null) return "configured";
            return uri.getScheme() + "://" + uri.getHost() + (uri.getPort() < 0 ? "" : ":" + uri.getPort());
        } catch (Exception ignored) {
            return "configured";
        }
    }

    private boolean isConfigured(String value) {
        return value != null && !value.isBlank();
    }
}
