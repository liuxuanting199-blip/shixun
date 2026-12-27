package com.lexical.spark.config;

import com.lexical.spark.service.LearningMcpTools;
import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.ai.tool.method.MethodToolCallbackProvider;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class McpToolsConfig {

    @Bean
    public ToolCallbackProvider lexicalSparkToolCallbacks(LearningMcpTools learningMcpTools) {
        return MethodToolCallbackProvider.builder()
                .toolObjects(learningMcpTools)
                .build();
    }
}
