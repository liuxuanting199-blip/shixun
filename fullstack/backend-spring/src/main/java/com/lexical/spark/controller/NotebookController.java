package com.lexical.spark.controller;

import com.lexical.spark.entity.UserWordCollection;
import com.lexical.spark.entity.Vocabulary;
import com.lexical.spark.exception.BusinessException;
import com.lexical.spark.repository.UserWordCollectionRepository;
import com.lexical.spark.repository.VocabularyRepository;
import com.lexical.spark.security.AuthPrincipal;
import com.lexical.spark.util.ApiResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;

/**
 * 生词本 / 笔记本 API
 *
 * 对应前端 src/api/index.js 的 notebook 对象:
 *   GET    /api/v1/notebook              list(page, pageSize, source)
 *   POST   /api/v1/notebook              add(vocabularyId, sourceType, sourceStoryId, sourceChapterId)
 *   DELETE /api/v1/notebook/{vocabularyId}
 *   GET    /api/v1/notebook/stats
 *   POST   /api/v1/notebook/{id}/review-queue
 *   GET    /api/v1/notebook/review/queue?limit=50
 *   POST   /api/v1/notebook/review/submit
 */
@RestController
@RequestMapping("/api/v1/notebook")
public class NotebookController {

    private final UserWordCollectionRepository colRepo;
    private final VocabularyRepository vocabRepo;

    public NotebookController(UserWordCollectionRepository colRepo,
                              VocabularyRepository vocabRepo) {
        this.colRepo = colRepo;
        this.vocabRepo = vocabRepo;
    }

    /**
     * 当前用户只能来自已经验证的 JWT principal。绝不信任客户端传入的 userId。
     */
    private Long getUserId() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.getPrincipal() instanceof AuthPrincipal principal) {
            return principal.getId();
        }
        throw BusinessException.unauthorized("未登录或登录已过期");
    }

    // ===== GET /notebook =====
    @GetMapping
    public ApiResponse<Map<String, Object>> list(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int pageSize,
            @RequestParam(required = false) String source,
            @RequestParam(required = false) String keyword) {

        Long userId = getUserId();

        Pageable pageable = PageRequest.of(Math.max(0, page - 1), Math.max(1, Math.min(pageSize, 100)), Sort.by(Sort.Direction.DESC, "collectedAt"));
        String sourceFilter = source == null || source.isBlank() ? null : source.trim();
        String search = keyword == null || keyword.isBlank() ? null : keyword.trim();
        Page<UserWordCollection> p = colRepo.searchForUser(userId, sourceFilter, search, pageable);

        List<Map<String, Object>> list = new ArrayList<>();
        for (UserWordCollection col : p.getContent()) {
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("id", col.getId());
            item.put("vocabularyId", col.getVocabularyId());
            item.put("sourceType", col.getSourceType());
            item.put("sourceStoryId", col.getSourceStoryId());
            item.put("sourceChapterId", col.getSourceChapterId());
            item.put("isReviewed", col.getIsReviewed());
            item.put("masteryLevel", col.getMasteryLevel());
            item.put("collectedAt", col.getCollectedAt());
            item.put("lastReviewedAt", col.getLastReviewedAt());
            item.put("nextReviewAt", col.getNextReviewAt());
            // 附加词汇详情
            vocabRepo.findById(col.getVocabularyId()).ifPresent(v -> {
                Map<String, Object> vocab = new LinkedHashMap<>();
                vocab.put("id", v.getId());
                vocab.put("word", v.getWord());
                vocab.put("phonetic", v.getPhonetic());
                vocab.put("wordType", v.getWordType());
                vocab.put("cefrLevel", v.getCefrLevel());
                vocab.put("meaningCn", v.getMeaningCn());
                vocab.put("meaningEn", v.getMeaningEn());
                vocab.put("exampleSentence", v.getExampleSentence());
                item.put("vocabulary", vocab);
            });
            list.add(item);
        }

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("list", list);
        result.put("total", p.getTotalElements());
        result.put("page", page);
        result.put("pageSize", pageSize);
        result.put("totalPages", p.getTotalPages());
        return ApiResponse.success(result);
    }

    // ===== GET /notebook/stats =====
    @GetMapping("/stats")
    public ApiResponse<Map<String, Object>> stats() {
        Long userId = getUserId();
        Map<String, Object> data = new LinkedHashMap<>();
        LocalDateTime startOfToday = LocalDateTime.now().toLocalDate().atStartOfDay();
        LocalDateTime startOfTomorrow = startOfToday.plusDays(1);
        long total = colRepo.countByUserId(userId);
        long reviewed = colRepo.countByUserIdAndIsReviewed(userId, 1);
        long toReview = colRepo.countByUserIdAndNextReviewAtBefore(userId, LocalDateTime.now());
        long todayAdded = colRepo.countByUserIdAndCollectedAtGreaterThanEqualAndCollectedAtLessThan(
                userId, startOfToday, startOfTomorrow);
        data.put("total", total);
        data.put("todayAdded", todayAdded);
        data.put("reviewed", reviewed);
        data.put("toReview", toReview);
        data.put("masteryLevels", Map.of("reviewed", reviewed, "learning", total - reviewed));
        return ApiResponse.success(data);
    }

    // ===== POST /notebook =====
    @PostMapping
    public ApiResponse<Object> add(
            @RequestBody Map<String, Object> body) {

        Long userId = getUserId();

        Long vocabularyId = parseLong(body.get("vocabularyId"));
        Vocabulary vocab;
        if (vocabularyId == null) {
            String word = String.valueOf(body.getOrDefault("word", "")).trim();
            if (word.isBlank()) throw BusinessException.badRequest("vocabularyId 或 word 至少提供一个");
            vocab = vocabRepo.findFirstByWordIgnoreCase(word).orElseGet(() -> {
                Vocabulary created = new Vocabulary();
                created.setWord(word.toLowerCase(Locale.ROOT));
                created.setPhonetic(optionalString(body.get("phonetic"), 100));
                created.setWordType(optionalString(body.get("wordType"), 20));
                created.setCefrLevel(optionalString(body.get("cefrLevel"), 2));
                String meaningEn = optionalString(body.get("meaningEn"), 4000);
                String meaningCn = optionalString(body.get("meaningCn"), 255);
                // Dictionary data may only contain an English definition.  The database
                // deliberately requires a Chinese meaning, so keep a visible fallback
                // instead of failing a user's "add word" action with a SQL error.
                created.setMeaningCn(meaningCn == null || meaningCn.isBlank()
                        ? (meaningEn == null || meaningEn.isBlank() ? "暂无中文释义" : meaningEn.substring(0, Math.min(255, meaningEn.length())))
                        : meaningCn);
                created.setMeaningEn(meaningEn);
                created.setExampleSentence(optionalString(body.get("exampleSentence"), 4000));
                created.setStoryId(parseLong(body.get("sourceStoryId")));
                created.setChapterId(parseLong(body.get("sourceChapterId")));
                return vocabRepo.save(created);
            });
            vocabularyId = vocab.getId();
        } else {
            vocab = vocabRepo.findById(vocabularyId)
                    .orElseThrow(() -> BusinessException.notFound("词汇不存在"));
        }

        // 查重: 已收藏则直接返回
        Optional<UserWordCollection> existing = colRepo.findByUserIdAndVocabularyId(userId, vocabularyId);
        if (existing.isPresent()) {
            UserWordCollection col = existing.get();
            return ApiResponse.success((Object) col);
        }

        UserWordCollection col = new UserWordCollection();
        col.setUserId(userId);
        col.setVocabularyId(vocabularyId);
        col.setSourceType(String.valueOf(body.getOrDefault("sourceType", "reading")));
        col.setSourceStoryId(parseLong(body.get("sourceStoryId")));
        col.setSourceChapterId(parseLong(body.get("sourceChapterId")));
        col.setIsReviewed(0);
        col.setMasteryLevel(0);
        col.setCollectedAt(LocalDateTime.now());
        col.setNextReviewAt(LocalDateTime.now().plusDays(1));
        colRepo.save(col);

        return ApiResponse.success((Object) col);
    }

    // ===== DELETE /notebook/{vocabularyId} =====
    @Transactional
    @DeleteMapping("/{vocabularyId}")
    public ApiResponse<Void> remove(
            @PathVariable Long vocabularyId) {
        Long userId = getUserId();
        colRepo.deleteByUserIdAndVocabularyId(userId, vocabularyId);
        return ApiResponse.success((Void) null);
    }

    // ===== POST /notebook/{vocabularyId}/review-queue =====
    @PostMapping("/{vocabularyId}/review-queue")
    public ApiResponse<Void> addToReviewQueue(
            @PathVariable Long vocabularyId) {
        Long userId = getUserId();
        colRepo.findByUserIdAndVocabularyId(userId, vocabularyId).ifPresent(col -> {
            col.setNextReviewAt(LocalDateTime.now().minusSeconds(1));
            colRepo.save(col);
        });
        return ApiResponse.success((Void) null);
    }

    // ===== GET /notebook/review/queue =====
    @GetMapping("/review/queue")
    public ApiResponse<Map<String, Object>> reviewQueue(
            @RequestParam(defaultValue = "50") int limit) {
        Long userId = getUserId();

        List<UserWordCollection> overdue = colRepo.findByUserIdAndNextReviewAtBefore(userId, LocalDateTime.now());
        // A newly collected word is worth reviewing immediately.  When there are
        // no due entries yet, surface the most recently added words instead of
        // presenting the learner with an unusable empty review session.
        List<UserWordCollection> candidates = overdue.isEmpty()
                ? colRepo.findByUserId(userId).stream()
                    .sorted(Comparator.comparing(UserWordCollection::getCollectedAt,
                            Comparator.nullsLast(Comparator.reverseOrder())))
                    .toList()
                : overdue;
        List<Map<String, Object>> queue = new ArrayList<>();
        for (UserWordCollection col : candidates.stream().limit(Math.max(1, Math.min(limit, 100))).toList()) {
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("collectionId", col.getId());
            item.put("vocabularyId", col.getVocabularyId());
            item.put("masteryLevel", col.getMasteryLevel());
            item.put("nextReviewAt", col.getNextReviewAt());
            item.put("collectedAt", col.getCollectedAt());
            vocabRepo.findById(col.getVocabularyId()).ifPresent(v -> {
                Map<String, Object> vocab = new LinkedHashMap<>();
                vocab.put("id", v.getId());
                vocab.put("word", v.getWord());
                vocab.put("phonetic", v.getPhonetic());
                vocab.put("wordType", v.getWordType());
                vocab.put("cefrLevel", v.getCefrLevel());
                vocab.put("meaningCn", v.getMeaningCn());
                vocab.put("meaningEn", v.getMeaningEn());
                vocab.put("exampleSentence", v.getExampleSentence());
                item.put("vocabulary", vocab);
            });
            queue.add(item);
        }
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("queue", queue);
        data.put("total", candidates.size());
        return ApiResponse.success(data);
    }

    // ===== POST /notebook/review/submit =====
    @PostMapping("/review/submit")
    public ApiResponse<Map<String, Object>> submitReview(
            @RequestBody Map<String, Object> body) {

        Long userId = getUserId();

        Long collectionId = parseLong(body.get("collectionId"));
        Integer masteryLevel = parseInt(body.get("masteryLevel"));
        if (collectionId == null || masteryLevel == null || masteryLevel < 0 || masteryLevel > 5)
            throw BusinessException.badRequest("collectionId 和 0 至 5 的 masteryLevel 为必填项");

        UserWordCollection collection = colRepo.findByIdAndUserId(collectionId, userId)
                .orElseThrow(() -> BusinessException.notFound("复习记录不存在"));
        Optional.of(collection).ifPresent(col -> {
            col.setMasteryLevel(masteryLevel);
            col.setLastReviewedAt(LocalDateTime.now());
            // 根据掌握程度调整下次复习时间
            int days = switch (Math.min(5, Math.max(0, masteryLevel))) {
                case 0, 1 -> 1;
                case 2 -> 2;
                case 3 -> 4;
                case 4 -> 7;
                default -> 14;
            };
            col.setNextReviewAt(LocalDateTime.now().plusDays(days));
            col.setIsReviewed(1);
            colRepo.save(col);
        });

        Map<String, Object> data = new LinkedHashMap<>();
        data.put("ok", true);
        return ApiResponse.success(data);
    }

    // ===== helper =====
    private Long parseLong(Object v) {
        if (v == null) return null;
        if (v instanceof Long) return (Long) v;
        if (v instanceof Integer) return ((Integer) v).longValue();
        try { return Long.parseLong(String.valueOf(v)); } catch (Exception e) { return null; }
    }

    private Integer parseInt(Object v) {
        if (v == null) return null;
        if (v instanceof Integer) return (Integer) v;
        try { return Integer.parseInt(String.valueOf(v)); } catch (Exception e) { return null; }
    }

    private String optionalString(Object value, int maxLength) {
        if (value == null) return null;
        String text = String.valueOf(value).trim();
        if (text.isEmpty()) return null;
        return text.length() <= maxLength ? text : text.substring(0, maxLength);
    }
}
