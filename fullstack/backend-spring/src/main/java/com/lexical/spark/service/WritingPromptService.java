package com.lexical.spark.service;

import com.lexical.spark.entity.Chapter;
import com.lexical.spark.entity.Story;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 写作题目生成服务
 * - 根据故事的章节内容自动生成写作 prompt (主题 / 关键词 / 范文片段)
 * - 重要句子提取 (供口语/听力引用)
 */
@Service
public class WritingPromptService {

    private static final Set<String> STOP_WORDS = Set.of(
            "the","a","an","and","or","but","is","are","was","were","be","been","being","have","has","had",
            "do","does","did","will","would","should","could","may","might","can","of","in","on","at","to",
            "for","with","by","from","as","it","its","this","that","these","those","i","you","he","she",
            "we","they","them","their","our","your","my","me","him","her","what","which","who","whom",
            "not","no","so","if","then","than","too","very","just","about","into","over","after","before",
            "up","down","out","off","again","still","also","only","more","most","some","any","all","each","every"
    );

    /**
     * 面向中文学习者统一使用中文任务说明；章节标题可保留原始英文，输出语言始终明确为英文。
     */
    private static final String PROMPT_TEMPLATE =
            "请围绕本章节《{title}》的主题，用英文写一篇约 {words} 词的短文，表达你的观点、感受或相关经历。";

    /**
     * 根据故事 + 章节生成写作题目
     */
    public Map<String, Object> generatePrompt(Story story, Chapter chapter) {
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("storyTitle", story.getTitle());
        result.put("storyTitleCn", story.getTitleCn());
        result.put("chapterTitle", chapter.getTitle());
        result.put("chapterTitleCn", chapter.getTitleCn());
        result.put("cefrLevel", story.getCefrLevel());
        result.put("category", story.getCategory());

        // 根据等级决定字数
        int wordCount = switch (story.getCefrLevel()) {
            case "A1", "A2" -> 80;
            case "B1", "B2" -> 150;
            case "C1", "C2" -> 220;
            default -> 120;
        };
        result.put("wordCount", wordCount);

        String prompt = PROMPT_TEMPLATE
                .replace("{title}", chapter.getTitle() != null ? chapter.getTitle() : story.getTitle())
                .replace("{words}", String.valueOf(wordCount));
        result.put("prompt", prompt);

        // 提取关键词
        List<String> keywords = extractKeywords(chapter, 8);
        result.put("keywords", keywords);

        // 提供 AI 洞察/文化提示作为参考
        result.put("aiInsight", chapter.getAiContextInsight());
        result.put("culturalTips", chapter.getCulturalTips());

        // 提供原文片段 (作为范文片段)
        String excerpt = buildExcerpt(chapter.getReadingContentEn(), 220);
        result.put("excerpt", excerpt);

        // 提供参考范文 (AI 生成的简短参考)
        result.put("referenceEssay", buildReferenceEssay(story, chapter, keywords));

        // 评分维度
        result.put("rubric", List.of(
                Map.of("name", "内容深度", "weight", 30),
                Map.of("name", "词汇多样", "weight", 25),
                Map.of("name", "语法准确", "weight", 25),
                Map.of("name", "逻辑结构", "weight", 20)
        ));
        return result;
    }

    /**
     * 从多个章节提取重要句子 (供"重要句子"管理页使用)
     */
    public Map<String, Object> extractImportantSentences(List<Chapter> chapters, int topNPerChapter) {
        Map<String, Object> result = new LinkedHashMap<>();
        List<Map<String, Object>> sentences = new ArrayList<>();
        for (Chapter c : chapters) {
            if (c.getReadingContentEn() == null) continue;
            String[] raw = c.getReadingContentEn().split("(?<=[.!?])\\s+");
            List<String> candidates = Arrays.stream(raw)
                    .map(String::trim)
                    .filter(s -> s.length() >= 40 && s.length() <= 180)
                    .collect(Collectors.toList());
            // 取前 N 个作为"重点句"
            for (int i = 0; i < Math.min(topNPerChapter, candidates.size()); i++) {
                Map<String, Object> item = new LinkedHashMap<>();
                item.put("chapterNumber", c.getChapterNumber());
                item.put("chapterTitle", c.getTitle());
                item.put("en", candidates.get(i));
                // 中文翻译按句子对齐分割
                String cn = c.getReadingContentCn() != null ? c.getReadingContentCn() : "";
                String[] cnSentences = cn.split("(?<=[。!?])\\s*");
                String cnMatch = cnSentences.length > i ? cnSentences[i] : "";
                item.put("cn", cnMatch);
                item.put("audioUrl", c.getAudioUrl());
                sentences.add(item);
            }
        }
        result.put("sentences", sentences);
        result.put("total", sentences.size());
        return result;
    }

    /* ===== 私有辅助 ===== */

    private List<String> extractKeywords(Chapter chapter, int limit) {
        if (chapter == null || chapter.getReadingContentEn() == null) return List.of();
        String text = chapter.getReadingContentEn().toLowerCase().replaceAll("[^a-zA-Z\\s]", " ");
        String[] words = text.split("\\s+");
        Map<String, Integer> freq = new HashMap<>();
        for (String w : words) {
            if (w.length() < 4) continue;
            if (STOP_WORDS.contains(w)) continue;
            freq.merge(w, 1, Integer::sum);
        }
        return freq.entrySet().stream()
                .sorted(Map.Entry.<String, Integer>comparingByValue().reversed())
                .limit(limit)
                .map(Map.Entry::getKey)
                .collect(Collectors.toList());
    }

    private String buildExcerpt(String content, int maxChars) {
        if (content == null || content.isBlank()) return "";
        if (content.length() <= maxChars) return content;
        return content.substring(0, maxChars) + "…";
    }

    private String buildReferenceEssay(Story story, Chapter chapter, List<String> keywords) {
        String title = chapter.getTitle() != null ? chapter.getTitle() : story.getTitle();
        String insight = chapter.getAiContextInsight() != null ? chapter.getAiContextInsight() : "";
        String kw = keywords.size() >= 3 ? String.join(", ", keywords.subList(0, 3)) : "language, story, growth";
        return String.format(
                "Reference outline for '%s':\n\n" +
                "1) Hook: Briefly connect the theme of the chapter to a personal moment.\n" +
                "2) Body: Discuss 2-3 key points (try to use keywords such as %s).\n" +
                "3) Reflection: Summarise what you learned and how it could apply elsewhere.\n\n" +
                "AI insight from the chapter: %s",
                title, kw, insight
        );
    }
}
