package com.lexical.spark.controller;

import com.lexical.spark.entity.Chapter;
import com.lexical.spark.entity.Story;
import com.lexical.spark.entity.Vocabulary;
import com.lexical.spark.repository.ChapterRepository;
import com.lexical.spark.repository.StoryRepository;
import com.lexical.spark.repository.VocabularyRepository;
import com.lexical.spark.util.ApiResponse;
import org.springframework.data.domain.PageRequest;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/** Read-only search over published learning content. User discovery is intentionally excluded. */
@RestController
@RequestMapping("/api/v1/search")
public class SearchController {
    private static final int RESULT_LIMIT = 20;

    private final StoryRepository storyRepository;
    private final ChapterRepository chapterRepository;
    private final VocabularyRepository vocabularyRepository;

    public SearchController(StoryRepository storyRepository,
                            ChapterRepository chapterRepository,
                            VocabularyRepository vocabularyRepository) {
        this.storyRepository = storyRepository;
        this.chapterRepository = chapterRepository;
        this.vocabularyRepository = vocabularyRepository;
    }

    @GetMapping
    public ApiResponse<SearchResult> search(@RequestParam String q) {
        String query = q == null ? "" : q.strip();
        if (query.isEmpty()) {
            return ApiResponse.success(new SearchResult(List.of(), List.of(), List.of()));
        }
        if (query.length() > 80) {
            return ApiResponse.error("搜索关键词不能超过 80 个字符");
        }

        var page = PageRequest.of(0, RESULT_LIMIT);
        List<StoryItem> stories = storyRepository.searchPublished(query, page).stream()
                .map(StoryItem::from)
                .toList();
        List<ChapterItem> chapters = chapterRepository.searchPublished(query, page).stream()
                .map(chapter -> ChapterItem.from(chapter, storyRepository.findById(chapter.getStoryId()).orElse(null)))
                .toList();
        List<WordItem> words = vocabularyRepository.search(query, page).stream()
                .map(WordItem::from)
                .toList();
        return ApiResponse.success(new SearchResult(stories, chapters, words));
    }

    public record SearchResult(List<StoryItem> stories, List<ChapterItem> chapters, List<WordItem> words) {}

    public record StoryItem(Long id, String title, String description, String cefr,
                            Integer chapters, String coverImageUrl) {
        static StoryItem from(Story story) {
            return new StoryItem(story.getId(), story.getTitle(), story.getDescription(),
                    story.getCefrLevel(), story.getTotalChapters(), story.getCoverImageUrl());
        }
    }

    public record ChapterItem(Long id, Long storyId, Integer chapterNumber, String storyTitle, String title, String excerpt) {
        static ChapterItem from(Chapter chapter, Story story) {
            String content = chapter.getReadingContentEn();
            String excerpt = content == null ? "" : content.substring(0, Math.min(content.length(), 180));
            return new ChapterItem(chapter.getId(), chapter.getStoryId(), chapter.getChapterNumber(),
                    story == null ? "" : story.getTitle(), chapter.getTitle(), excerpt);
        }
    }

    public record WordItem(Long id, String word, String ipa, String meaning) {
        static WordItem from(Vocabulary vocabulary) {
            return new WordItem(vocabulary.getId(), vocabulary.getWord(),
                    vocabulary.getPhonetic(), vocabulary.getMeaningCn());
        }
    }
}
