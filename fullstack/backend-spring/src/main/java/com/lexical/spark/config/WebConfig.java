package com.lexical.spark.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.lang.NonNull;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Web MVC 配置: 暴露上传文件目录供静态访问
 *
 * 同时为 /audio, /subtitles, /favicon.ico 等历史路径做兜底,
 * 防止这些不存在的静态资源被分发到控制器造成 500。
 */
@Configuration
public class WebConfig implements WebMvcConfigurer {

    @Value("${lexical.upload.dir:./uploads}")
    private String uploadDir;

    @Override
    public void addResourceHandlers(@NonNull ResourceHandlerRegistry registry) {
        // 上传的文件可以从 /uploads/xxx 访问
        String location = uploadDir.endsWith("/") ? "file:" + uploadDir : "file:" + uploadDir + "/";
        registry.addResourceHandler("/uploads/**").addResourceLocations(location);

        // 兜底: 早期 seed 数据硬编码的 /audio/*.mp3 / /subtitles/*.srt 路径
        // 不存在的文件直接返回 404, 而不是被 Spring 当成 Controller 路由造成 500
        registry.addResourceHandler("/audio/**").addResourceLocations("classpath:/static/audio/");
        registry.addResourceHandler("/subtitles/**").addResourceLocations("classpath:/static/subtitles/");

        // favicon
        registry.addResourceHandler("/favicon.ico").addResourceLocations("classpath:/static/favicon.ico");
    }
}