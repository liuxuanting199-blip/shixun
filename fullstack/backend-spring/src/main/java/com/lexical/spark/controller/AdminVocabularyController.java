package com.lexical.spark.controller;

import com.lexical.spark.entity.Chapter;
import com.lexical.spark.entity.Vocabulary;
import com.lexical.spark.exception.BusinessException;
import com.lexical.spark.repository.ChapterRepository;
import com.lexical.spark.repository.VocabularyRepository;
import com.lexical.spark.util.ApiResponse;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/admin/chapters/{chapterId}/vocabulary")
public class AdminVocabularyController {
    private final VocabularyRepository vocabularyRepository;
    private final ChapterRepository chapterRepository;

    public AdminVocabularyController(VocabularyRepository vocabularyRepository,
                                     ChapterRepository chapterRepository) {
        this.vocabularyRepository = vocabularyRepository;
        this.chapterRepository = chapterRepository;
    }

    @GetMapping
    public ApiResponse<List<Vocabulary>> list(@PathVariable Long chapterId) {
        requireChapter(chapterId);
        return ApiResponse.success(vocabularyRepository.findByChapterIdOrderByIdAsc(chapterId));
    }

    @PutMapping
    @Transactional
    public ApiResponse<List<Vocabulary>> replace(@PathVariable Long chapterId,
                                                  @RequestBody List<VocabularyItem> items) {
        Chapter chapter = requireChapter(chapterId);
        if (items.size() > 200) throw BusinessException.badRequest("每章核心词汇不能超过 200 个");
        vocabularyRepository.deleteByChapterId(chapterId);
        List<Vocabulary> values = items.stream().map(item -> {
            String word = item.word() == null ? "" : item.word().strip();
            if (!word.matches("[A-Za-z][A-Za-z' -]{0,99}")) {
                throw BusinessException.badRequest("存在无效单词");
            }
            if (item.meaning() == null || item.meaning().isBlank()) {
                throw BusinessException.badRequest(word + " 的释义不能为空");
            }
            Vocabulary value = new Vocabulary();
            value.setWord(word);
            value.setPhonetic(trim(item.phonetic(), 100));
            value.setMeaningCn(trim(item.meaning(), 255));
            value.setCefrLevel(trim(item.cefr(), 2));
            value.setStoryId(chapter.getStoryId());
            value.setChapterId(chapterId);
            return value;
        }).toList();
        return ApiResponse.success(vocabularyRepository.saveAll(values));
    }

    private Chapter requireChapter(Long chapterId) {
        return chapterRepository.findById(chapterId)
                .orElseThrow(() -> BusinessException.notFound("章节不存在"));
    }

    private String trim(String value, int max) {
        if (value == null || value.isBlank()) return null;
        String normalized = value.strip();
        return normalized.length() <= max ? normalized : normalized.substring(0, max);
    }

    public record VocabularyItem(String word, String phonetic, String meaning, String cefr) {}
}
