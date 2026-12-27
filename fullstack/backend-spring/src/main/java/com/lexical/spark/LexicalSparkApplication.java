package com.lexical.spark;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.security.servlet.UserDetailsServiceAutoConfiguration;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * Lexical Spark 学习平台 - Spring Boot 启动类
 */
// Authentication is handled by JwtAuthFilter; disable Boot's unrelated generated-password user.
@SpringBootApplication(exclude = UserDetailsServiceAutoConfiguration.class)
@EnableAsync
@EnableScheduling
public class LexicalSparkApplication {
    public static void main(String[] args) {
        SpringApplication.run(LexicalSparkApplication.class, args);
    }
}
