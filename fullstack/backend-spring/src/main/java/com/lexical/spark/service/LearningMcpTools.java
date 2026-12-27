package com.lexical.spark.service;

import com.lexical.spark.entity.*;
import com.lexical.spark.exception.BusinessException;
import com.lexical.spark.repository.*;
import com.lexical.spark.security.AuthPrincipal;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;

/**
 * Authenticated MCP tools exposed to approved AI clients.
 * User-scoped tools never accept a userId argument; they bind to the JWT principal.
 */
@Service
public class LearningMcpTools {

    private final ChapterRepository chapterRepository;
    private final StoryRepository storyRepository;
    private final VocabularyRepository vocabularyRepository;
    private final UserRepository userRepository;
    private final UserProfileRepository profileRepository;
    private final UserWordCollectionRepository collectionRepository;
    private final UserLearningProgressRepository progressRepository;
    private final MembershipService membershipService;

    public LearningMcpTools(ChapterRepository chapterRepository,
                            StoryRepository storyRepository,
                            VocabularyRepository vocabularyRepository,
                            UserRepository userRepository,
                            UserProfileRepository profileRepository,
                            UserWordCollectionRepository collectionRepository,
                            UserLearningProgressRepository progressRepository,
                            MembershipService membershipService) {
        this.chapterRepository = chapterRepository;
        this.storyRepository = storyRepository;
        this.vocabularyRepository = vocabularyRepository;
        this.userRepository = userRepository;
        this.profileRepository = profileRepository;
        this.collectionRepository = collectionRepository;
        this.progressRepository = progressRepository;
        this.membershipService = membershipService;
    }

    @Tool(name = "search_learning_content",
            description = "Search published English-learning chapters by a short keyword query.")
    public List<Map<String, Object>> searchLearningContent(
            @ToolParam(description = "English keyword or phrase") String query,
            @ToolParam(description = "Maximum results from 1 to 10", required = false) Integer limit) {
        if (query == null || query.isBlank()) throw BusinessException.badRequest("query 不能为空");
        int safeLimit = Math.max(1, Math.min(10, limit == null ? 5 : limit));
        return chapterRepository.searchPublished(query.trim(), PageRequest.of(0, safeLimit)).stream()
                .map(chapter -> {
                    Map<String, Object> item = new LinkedHashMap<>();
                    item.put("storyId", chapter.getStoryId());
                    item.put("chapterId", chapter.getId());
                    item.put("chapterNumber", chapter.getChapterNumber());
                    item.put("title", chapter.getTitle());
                    item.put("excerpt", excerpt(chapter.getReadingContentEn(), 500));
                    return item;
                }).toList();
    }

    @Tool(name = "get_dictionary_entry",
            description = "Get a reviewed vocabulary entry with phonetic, Chinese and English meanings, synonyms and example.")
    public Map<String, Object> getDictionaryEntry(
            @ToolParam(description = "Single English word") String word) {
        Vocabulary vocabulary = vocabularyRepository.findFirstByWordIgnoreCase(word == null ? "" : word.trim())
                .orElseThrow(() -> BusinessException.notFound("词典中暂未收录该单词"));
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("vocabularyId", vocabulary.getId());
        result.put("word", vocabulary.getWord());
        result.put("phonetic", vocabulary.getPhonetic());
        result.put("partOfSpeech", vocabulary.getWordType());
        result.put("meaningCn", vocabulary.getMeaningCn());
        result.put("meaningEn", vocabulary.getMeaningEn());
        result.put("synonyms", vocabulary.getSynonyms());
        result.put("example", vocabulary.getExampleSentence());
        result.put("cefrLevel", vocabulary.getCefrLevel());
        return result;
    }

    @Tool(name = "get_current_chapter",
            description = "Get one published chapter and its story context by story id and chapter number.")
    public Map<String, Object> getCurrentChapter(
            @ToolParam(description = "Story id") Long storyId,
            @ToolParam(description = "One-based chapter number") Integer chapterNumber) {
        Story story = storyRepository.findById(storyId)
                .filter(value -> value.getStatus() == 2)
                .orElseThrow(() -> BusinessException.notFound("已发布故事不存在"));
        Chapter chapter = chapterRepository.findByStoryIdAndChapterNumberAndStatus(storyId, chapterNumber, 2)
                .orElseThrow(() -> BusinessException.notFound("已发布章节不存在"));
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("storyId", story.getId());
        result.put("storyTitle", story.getTitle());
        result.put("cefrLevel", story.getCefrLevel());
        result.put("chapterId", chapter.getId());
        result.put("chapterNumber", chapter.getChapterNumber());
        result.put("title", chapter.getTitle());
        result.put("content", chapter.getReadingContentEn());
        result.put("translation", chapter.getReadingContentCn());
        return result;
    }

    @Tool(name = "get_my_learning_profile",
            description = "Get the authenticated learner's plan, CEFR level, goals and ability scores.")
    public Map<String, Object> getMyLearningProfile() {
        Long userId = currentUserId();
        User user = userRepository.findById(userId)
                .orElseThrow(() -> BusinessException.notFound("用户不存在"));
        UserProfile profile = profileRepository.findByUserId(userId).orElse(null);
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("username", user.getUsername());
        result.put("cefrLevel", user.getCefrLevel());
        result.put("plan", membershipService.isPremium(userId) ? "premium" : "free");
        if (profile != null) {
            result.put("dailyWordGoal", profile.getDailyWordGoal());
            result.put("dailyStudyGoalMinutes", profile.getDailyStudyGoalMinutes());
            result.put("readingAbility", profile.getReadingAbility());
            result.put("listeningAbility", profile.getListeningAbility());
            result.put("speakingAbility", profile.getSpeakingAbility());
            result.put("writingAbility", profile.getWritingAbility());
        }
        return result;
    }

    @Tool(name = "get_my_review_queue",
            description = "Get due vocabulary review items for the authenticated learner.")
    public List<Map<String, Object>> getMyReviewQueue(
            @ToolParam(description = "Maximum results from 1 to 50", required = false) Integer limit) {
        Long userId = currentUserId();
        int safeLimit = Math.max(1, Math.min(50, limit == null ? 20 : limit));
        return collectionRepository.findByUserIdAndNextReviewAtBefore(userId, LocalDateTime.now()).stream()
                .limit(safeLimit)
                .map(collection -> {
                    Vocabulary vocabulary = vocabularyRepository.findById(collection.getVocabularyId()).orElse(null);
                    Map<String, Object> item = new LinkedHashMap<>();
                    item.put("collectionId", collection.getId());
                    item.put("vocabularyId", collection.getVocabularyId());
                    item.put("word", vocabulary == null ? null : vocabulary.getWord());
                    item.put("meaningCn", vocabulary == null ? null : vocabulary.getMeaningCn());
                    item.put("masteryLevel", collection.getMasteryLevel());
                    item.put("nextReviewAt", collection.getNextReviewAt());
                    return item;
                }).toList();
    }

    @Tool(name = "save_word_to_notebook",
            description = "Save an existing vocabulary entry to the authenticated learner's notebook. Idempotent.")
    @Transactional
    public Map<String, Object> saveWordToNotebook(
            @ToolParam(description = "Vocabulary id returned by get_dictionary_entry") Long vocabularyId,
            @ToolParam(description = "Optional source story id", required = false) Long storyId,
            @ToolParam(description = "Optional source chapter id", required = false) Long chapterId) {
        Long userId = currentUserId();
        vocabularyRepository.findById(vocabularyId)
                .orElseThrow(() -> BusinessException.notFound("词汇不存在"));
        UserWordCollection collection = collectionRepository.findByUserIdAndVocabularyId(userId, vocabularyId)
                .orElseGet(() -> {
                    UserWordCollection created = new UserWordCollection();
                    created.setUserId(userId);
                    created.setVocabularyId(vocabularyId);
                    created.setSourceType("mcp");
                    created.setSourceStoryId(storyId);
                    created.setSourceChapterId(chapterId);
                    created.setIsReviewed(0);
                    created.setMasteryLevel(0);
                    created.setCollectedAt(LocalDateTime.now());
                    created.setNextReviewAt(LocalDateTime.now().plusDays(1));
                    return collectionRepository.save(created);
                });
        return Map.of("saved", true, "collectionId", collection.getId(), "vocabularyId", vocabularyId);
    }

    @Tool(name = "record_learning_progress",
            description = "Record validated chapter progress for the authenticated learner.")
    @Transactional
    public Map<String, Object> recordLearningProgress(
            @ToolParam(description = "Story id") Long storyId,
            @ToolParam(description = "Chapter id") Long chapterId,
            @ToolParam(description = "Step: reading, listening, speaking or writing") String step,
            @ToolParam(description = "Progress percentage from 0 to 100") Integer percentage,
            @ToolParam(description = "Time spent in minutes from 0 to 600") Integer minutes) {
        Long userId = currentUserId();
        Chapter chapter = chapterRepository.findById(chapterId)
                .filter(item -> Objects.equals(item.getStoryId(), storyId) && item.getStatus() == 2)
                .orElseThrow(() -> BusinessException.badRequest("章节与故事不匹配"));
        storyRepository.findById(storyId).filter(item -> item.getStatus() == 2)
                .orElseThrow(() -> BusinessException.badRequest("故事未发布"));
        Set<String> allowedSteps = Set.of("reading", "listening", "speaking", "writing");
        if (!allowedSteps.contains(step)) throw BusinessException.badRequest("无效学习步骤");
        int safePercentage = Math.max(0, Math.min(100, percentage == null ? 0 : percentage));
        int safeMinutes = Math.max(0, Math.min(600, minutes == null ? 0 : minutes));
        UserLearningProgress progress = progressRepository
                .findByUserIdAndStoryIdAndChapterId(userId, storyId, chapterId)
                .orElseGet(() -> {
                    UserLearningProgress created = new UserLearningProgress();
                    created.setUserId(userId);
                    created.setStoryId(storyId);
                    created.setChapterId(chapterId);
                    created.setStartedAt(LocalDateTime.now());
                    return created;
                });
        progress.setCurrentStep(step);
        progress.setTimeSpentMinutes((progress.getTimeSpentMinutes() == null ? 0 : progress.getTimeSpentMinutes()) + safeMinutes);
        if (safePercentage == 100) {
            switch (step) {
                case "reading" -> progress.setReadingCompleted(1);
                case "listening" -> progress.setListeningCompleted(1);
                case "speaking" -> progress.setSpeakingCompleted(1);
                case "writing" -> progress.setWritingCompleted(1);
                default -> { }
            }
        }
        int completedSteps = completion(progress.getReadingCompleted()) + completion(progress.getListeningCompleted())
                + completion(progress.getSpeakingCompleted()) + completion(progress.getWritingCompleted());
        int overall = completedSteps * 25;
        if (safePercentage < 100) overall = Math.min(99, overall + Math.round(safePercentage / 4.0f));
        progress.setProgressPercentage(Math.max(progress.getProgressPercentage() == null ? 0 : progress.getProgressPercentage(), overall));
        progress.setCompletedAt(completedSteps == 4 ? LocalDateTime.now() : null);
        progressRepository.save(progress);
        return Map.of("recorded", true, "progressPercentage", progress.getProgressPercentage(),
                "currentStep", progress.getCurrentStep());
    }

    @Tool(name = "get_my_quota",
            description = "Get all remaining AI quotas for the authenticated learner.")
    public Map<String, Object> getMyQuota() {
        Long userId = currentUserId();
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("reading", membershipService.quota(userId, MembershipService.READING_AI));
        result.put("writing", membershipService.quota(userId, MembershipService.WRITING_AI));
        result.put("speaking", membershipService.quota(userId, MembershipService.SPEAKING_AI));
        result.put("tts", membershipService.quota(userId, MembershipService.TTS_AI));
        return result;
    }

    private Long currentUserId() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.getPrincipal() instanceof AuthPrincipal principal) {
            return principal.getId();
        }
        throw BusinessException.unauthorized("MCP 工具需要有效用户身份");
    }

    private String excerpt(String text, int maxLength) {
        if (text == null) return "";
        return text.length() <= maxLength ? text : text.substring(0, maxLength) + "…";
    }

    private int completion(Integer value) {
        return value != null && value == 1 ? 1 : 0;
    }
}
