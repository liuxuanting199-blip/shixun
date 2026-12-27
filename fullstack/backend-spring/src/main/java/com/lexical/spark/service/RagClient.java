package com.lexical.spark.service;

import com.lexical.spark.exception.BusinessException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.MediaType;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.http.client.MultipartBodyBuilder;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.Map;
import java.time.Duration;

@Service
public class RagClient {

    private static final Logger log = LoggerFactory.getLogger(RagClient.class);

    private final RestClient restClient;
    private final String serviceToken;

    public RagClient(RestClient.Builder builder,
                     @Value("${lexical.rag.base-url}") String baseUrl,
                     @Value("${lexical.rag.service-token}") String serviceToken,
                     @Value("${lexical.rag.connect-timeout:3s}") Duration connectTimeout,
                     @Value("${lexical.rag.read-timeout:30s}") Duration readTimeout) {
        // Force conventional HTTP/1.1 for Uvicorn. Some JDK HTTP client
        // combinations attempt an upgrade which Uvicorn correctly rejects as
        // an invalid request before FastAPI can process /v1/retrieve.
        SimpleClientHttpRequestFactory requestFactory = new SimpleClientHttpRequestFactory();
        requestFactory.setConnectTimeout(connectTimeout);
        requestFactory.setReadTimeout(readTimeout);
        this.restClient = builder.requestFactory(requestFactory).baseUrl(baseUrl).build();
        this.serviceToken = serviceToken;
    }

    public RetrieveResponse retrieve(String query, int topK, Long storyId, Long chapterId) {
        requireConfigured();
        try {
            RetrieveResponse response = restClient.post()
                    .uri("/v1/retrieve")
                    .header("X-Service-Token", serviceToken)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(new RetrieveRequest(query, topK, storyId, chapterId, "en"))
                    .retrieve()
                    .body(RetrieveResponse.class);
            if (response == null) throw BusinessException.serviceUnavailable("RAG 服务返回空响应");
            return response;
        } catch (BusinessException exception) {
            throw exception;
        } catch (Exception exception) {
            log.warn("RAG retrieve failed: {}", exception.getMessage());
            throw BusinessException.serviceUnavailable("RAG 检索服务暂时不可用");
        }
    }

    public IngestResponse ingest(List<SourceDocument> documents) {
        requireConfigured();
        if (documents == null || documents.isEmpty()) {
            throw BusinessException.badRequest("没有可索引的内容");
        }
        try {
            IngestResponse response = restClient.post()
                    .uri("/v1/ingest")
                    .header("X-Service-Token", serviceToken)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(new IngestRequest(documents, true))
                    .retrieve()
                    .body(IngestResponse.class);
            if (response == null) throw BusinessException.serviceUnavailable("RAG 服务返回空响应");
            return response;
        } catch (BusinessException exception) {
            throw exception;
        } catch (Exception exception) {
            log.warn("RAG ingestion failed: {}", exception.getMessage());
            throw BusinessException.serviceUnavailable("RAG 索引服务暂时不可用");
        }
    }

    @SuppressWarnings("unchecked")
    public Map<String, Object> health() {
        try {
            Map<String, Object> response = restClient.get().uri("/health").retrieve().body(Map.class);
            return response == null ? Map.of("status", "unavailable") : response;
        } catch (Exception exception) {
            log.warn("RAG health probe failed: {}", exception.getClass().getSimpleName());
            return Map.of("status", "unavailable");
        }
    }

    @SuppressWarnings("unchecked")
    public Map<String, Object> transcribe(MultipartFile audio, String reference, String language) {
        requireConfigured();
        try {
            MultipartBodyBuilder body = new MultipartBodyBuilder();
            body.part("audio", new ByteArrayResource(audio.getBytes()) {
                @Override
                public String getFilename() {
                    return audio.getOriginalFilename() == null ? "recording.webm" : audio.getOriginalFilename();
                }
            }).contentType(MediaType.parseMediaType(
                    audio.getContentType() == null ? "audio/webm" : audio.getContentType()));
            body.part("reference", reference == null ? "" : reference);
            body.part("language", language == null ? "en" : language);
            Map<String, Object> response = restClient.post()
                    .uri("/v1/speech/transcribe")
                    .header("X-Service-Token", serviceToken)
                    .contentType(MediaType.MULTIPART_FORM_DATA)
                    .body(body.build())
                    .retrieve()
                    .body(Map.class);
            if (response == null) throw BusinessException.serviceUnavailable("语音识别服务返回空响应");
            return response;
        } catch (Exception exception) {
            log.warn("RAG speech transcription failed: {}", exception.getMessage());
            throw BusinessException.serviceUnavailable("语音识别服务暂时不可用");
        }
    }

    public byte[] synthesize(String text, String voice, double speed) {
        requireConfigured();
        try {
            MultipartBodyBuilder body = new MultipartBodyBuilder();
            body.part("text", text);
            if (voice != null && !voice.isBlank()) body.part("voice", voice);
            body.part("speed", speed);
            byte[] audio = restClient.post()
                    .uri("/v1/speech/tts")
                    .header("X-Service-Token", serviceToken)
                    .contentType(MediaType.MULTIPART_FORM_DATA)
                    .body(body.build())
                    .retrieve()
                    .body(byte[].class);
            if (audio == null || audio.length < 100) {
                throw BusinessException.serviceUnavailable("语音合成服务返回了无效音频");
            }
            return audio;
        } catch (BusinessException exception) {
            throw exception;
        } catch (Exception exception) {
            log.warn("RAG speech synthesis failed: {}", exception.getMessage());
            throw BusinessException.serviceUnavailable("语音合成服务暂时不可用");
        }
    }

    private void requireConfigured() {
        if (serviceToken == null || serviceToken.isBlank()) {
            throw BusinessException.serviceUnavailable("RAG_SERVICE_TOKEN 尚未配置");
        }
    }

    public record RetrieveRequest(String query, int topK, Long storyId, Long chapterId, String language) {}

    public record SourceDocument(String documentId, String version, String title, String text,
                                 String sourceType, Long storyId, Long chapterId, String language,
                                 String licenseCode, Map<String, Object> metadata) {}

    public record IngestRequest(List<SourceDocument> documents, boolean replaceDocumentVersions) {}

    public record IngestResponse(int documents, int chunks, String embeddingModel) {}

    public record Citation(String chunkId, String documentId, String version, String title, String text,
                           double score, String sourceType, Long storyId, Long chapterId, String licenseCode) {}

    public record RetrieveResponse(String query, String retrievalMode, List<Citation> citations,
                                   List<String> warnings) {}
}
