package com.lexical.spark.controller;

import com.lexical.spark.exception.BusinessException;
import com.lexical.spark.service.FileUploadService;
import com.lexical.spark.service.RagClient;
import com.lexical.spark.util.ApiResponse;
import org.springframework.http.CacheControl;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/admin")
public class AdminMediaController {
    private final FileUploadService uploadService;
    private final RagClient ragClient;

    public AdminMediaController(FileUploadService uploadService, RagClient ragClient) {
        this.uploadService = uploadService;
        this.ragClient = ragClient;
    }

    @PostMapping(value = "/upload/story", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ApiResponse<Map<String, String>> uploadStory(@RequestParam("file") MultipartFile file) {
        return ApiResponse.success(Map.of("url", uploadService.uploadCover(file)));
    }

    @PostMapping(value = "/upload/listening", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ApiResponse<Map<String, String>> uploadAudio(@RequestParam("file") MultipartFile file) {
        return ApiResponse.success(Map.of("url", uploadService.uploadAudio(file)));
    }

    @PostMapping("/ai/tts")
    public ResponseEntity<byte[]> synthesize(@RequestBody TtsRequest request) {
        if (request.text() == null || request.text().isBlank()) {
            throw BusinessException.badRequest("text 不能为空");
        }
        if (request.text().length() > 5000) {
            throw BusinessException.badRequest("单次语音合成不能超过 5000 个字符");
        }
        byte[] audio = ragClient.synthesize(request.text().strip(), request.voice(), request.effectiveSpeed());
        return ResponseEntity.ok()
                .cacheControl(CacheControl.noStore())
                .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=chapter-tts.mp3")
                .contentType(MediaType.parseMediaType("audio/mpeg"))
                .body(audio);
    }

    public record TtsRequest(String text, String voice, Double speed) {
        double effectiveSpeed() {
            return speed == null ? 1.0 : Math.max(0.5, Math.min(2.0, speed));
        }
    }
}
