package com.lexical.spark.controller;

import com.lexical.spark.util.ApiResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 健康检查 / 根接口
 */
@RestController
public class HealthController {

    private final String buildId;

    public HealthController(@Value("${lexical.build-id:local-source}") String buildId) {
        this.buildId = buildId;
    }

    @GetMapping("/")
    public ApiResponse<Map<String, Object>> root() {
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("service", "Lexical Spark Backend");
        data.put("version", "3.0.0");
        data.put("buildId", buildId);
        data.put("framework", "Spring Boot 3.5 + Spring AI + JPA");
        data.put("docs", "/api/swagger-ui.html");
        data.put("apiPrefix", "/api/v1");
        data.put("timestamp", Instant.now().toString());
        return ApiResponse.success(data);
    }
}
