package com.lexical.spark.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.lexical.spark.entity.Chapter;
import com.lexical.spark.entity.Story;
import com.lexical.spark.entity.UserStory;
import com.lexical.spark.exception.BusinessException;
import com.lexical.spark.repository.ChapterRepository;
import com.lexical.spark.repository.StoryRepository;
import com.lexical.spark.repository.UserStoryRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Service
public class UserStoryService {
    public static final int MAX_TURNS = 5;
    private static final Set<String> THEMES = Set.of("campus", "interview", "workplace", "travel", "social", "world");
    private static final Set<String> LEVELS = Set.of("A1", "A2", "B1", "B2", "C1");
    private final UserStoryRepository userStories;
    private final StoryRepository stories;
    private final ChapterRepository chapters;
    private final ObjectMapper mapper;
    private final MembershipService membershipService;

    public UserStoryService(UserStoryRepository userStories, StoryRepository stories,
                            ChapterRepository chapters, ObjectMapper mapper,
                            MembershipService membershipService) {
        this.userStories = userStories;
        this.stories = stories;
        this.chapters = chapters;
        this.mapper = mapper;
        this.membershipService = membershipService;
    }

    public List<Map<String, Object>> listMine(Long userId) {
        return userStories.findByUserIdOrderByUpdatedAtDesc(userId).stream().map(this::view).toList();
    }

    public UserStory getMineEntity(Long userId, Long id) {
        return userStories.findByIdAndUserId(id, userId)
                .orElseThrow(() -> BusinessException.notFound("没有找到这段私人故事"));
    }

    public Map<String, Object> getMine(Long userId, Long id) { return view(getMineEntity(userId, id)); }

    @Transactional
    public Map<String, Object> complete(Long userId, Long id) {
        UserStory story = getMineForUpdate(userId, id);
        story.setCompleted(true);
        return view(userStories.save(story));
    }

    @Transactional
    public Map<String, Object> create(Long userId, Map<String, Object> request) {
        String theme = text(request.get("theme"), 30, "故事主题无效");
        String level = text(request.get("cefrLevel"), 2, "英语等级无效").toUpperCase();
        if (!THEMES.contains(theme) || !LEVELS.contains(level)) throw BusinessException.badRequest("故事主题或英语等级无效");
        Object rawOption = request.get("option");
        if (!(rawOption instanceof Map<?, ?> raw)) throw BusinessException.badRequest("请选择一个故事开场");
        Map<String, Object> option = stringKeyMap(raw);
        UserStory story = new UserStory();
        story.setUserId(userId);
        story.setTheme(theme);
        story.setCefrLevel(level);
        story.setTitle(text(option.get("title"), 255, "故事标题缺失"));
        story.setTitleCn(text(option.get("titleCn"), 255, "故事中文标题缺失"));
        story.setPremise(text(option.get("premise"), 4000, "故事梗概缺失"));
        story.setOpeningEnglish(text(option.get("openingEnglish"), 6000, "故事英文内容缺失"));
        story.setOpeningChinese(text(option.get("openingChinese"), 6000, "故事中文内容缺失"));
        story.setLearningGoal(optionalText(option.get("learningGoal"), 500));
        story.setTargetPhrases(json(option.getOrDefault("targetPhrases", List.of())));
        story.setOpeningChoices(json(option.getOrDefault("choices", List.of())));
        story.setLearningItems(json(option.getOrDefault("learningItems", List.of())));
        story.setTurns("[]");
        story.setStatus("private");
        return view(userStories.save(story));
    }

    public List<Map<String, Object>> turns(UserStory story) {
        try { return mapper.readValue(story.getTurns(), new TypeReference<>() {}); }
        catch (Exception exception) { return new ArrayList<>(); }
    }

    @Transactional
    public Map<String, Object> findTurnResponse(Long userId, Long id, String clientRequestId) {
        if (clientRequestId == null || clientRequestId.isBlank()) return null;
        UserStory story = getMineEntity(userId, id);
        for (Map<String, Object> turn : turns(story)) {
            if (clientRequestId.equals(turn.get("clientRequestId")) && turn.get("assistant") instanceof Map<?, ?> assistant) {
                return turnResponse(story, stringKeyMap(assistant), true);
            }
        }
        return null;
    }

    @Transactional
    public Map<String, Object> appendTurn(Long userId, Long id, String reply,
                                          String clientRequestId, Map<String, Object> assistantPayload) {
        UserStory story = userStories.findOwnedForUpdate(id, userId)
                .orElseThrow(() -> BusinessException.notFound("没有找到这段私人故事"));
        if (!"private".equals(story.getStatus()) && !"rejected".equals(story.getStatus())) {
            throw BusinessException.badRequest("这段故事当前不可继续编辑");
        }
        List<Map<String, Object>> turns = turns(story);
        for (Map<String, Object> existing : turns) {
            if (clientRequestId.equals(existing.get("clientRequestId"))
                    && existing.get("assistant") instanceof Map<?, ?> assistant) {
                return turnResponse(story, stringKeyMap(assistant), true);
            }
        }
        if (turns.size() >= MAX_TURNS) throw BusinessException.badRequest("这段故事已达到互动幕数上限");
        Map<String, Object> turn = new LinkedHashMap<>();
        turn.put("clientRequestId", clientRequestId);
        turn.put("userReply", reply);
        turn.put("assistant", assistantPayload);
        turns.add(turn);
        story.setTurns(json(turns));
        if ("rejected".equals(story.getStatus())) {
            story.setStatus("private");
            story.setReviewFeedback(null);
        }
        membershipService.consume(userId, MembershipService.STORY_TURN_AI, 1);
        UserStory saved = userStories.save(story);
        return turnResponse(saved, assistantPayload, false);
    }

    @Transactional
    public void deleteMine(Long userId, Long id) {
        UserStory story = getMineForUpdate(userId, id);
        if (!("private".equals(story.getStatus()) || "rejected".equals(story.getStatus()))) {
            throw BusinessException.badRequest("审核中的故事不能删除；已公开故事请联系管理员申请下架");
        }
        userStories.delete(story);
    }

    @Transactional
    public Map<String, Object> submit(Long userId, Long id, boolean consent) {
        if (!consent) throw BusinessException.badRequest("请先确认你有权公开这段故事并同意管理员审核");
        UserStory story = getMineForUpdate(userId, id);
        if (!Set.of("private", "rejected").contains(story.getStatus())) {
            throw BusinessException.badRequest("这段故事已在审核中或已公开");
        }
        if (!Boolean.TRUE.equals(story.getCompleted())) {
            throw BusinessException.badRequest("请先完成这段故事，再申请公开");
        }
        story.setStatus("pending_review");
        story.setReviewFeedback(null);
        story.setSubmittedAt(LocalDateTime.now());
        story.setReviewedAt(null);
        return view(userStories.save(story));
    }

    private UserStory getMineForUpdate(Long userId, Long id) {
        return userStories.findOwnedForUpdate(id, userId)
                .orElseThrow(() -> BusinessException.notFound("没有找到这段私人故事"));
    }

    public List<Map<String, Object>> listPending() {
        return userStories.findByStatusOrderBySubmittedAtAsc("pending_review").stream().map(this::view).toList();
    }

    public List<Map<String, Object>> listAdmin(String status) {
        return userStories.findByStatusOrderBySubmittedAtAsc(status).stream().map(this::view).toList();
    }

    public Map<String, Object> getAdmin(Long id) {
        return userStories.findById(id).map(this::view)
                .orElseThrow(() -> BusinessException.notFound("投稿不存在"));
    }

    @Transactional
    public Map<String, Object> approve(Long id) {
        UserStory submission = userStories.findByIdForUpdate(id).orElseThrow(() -> BusinessException.notFound("投稿不存在"));
        if (!"pending_review".equals(submission.getStatus())) throw BusinessException.badRequest("这条投稿已处理");
        Story published = new Story();
        published.setTitle(submission.getTitle());
        published.setTitleCn(submission.getTitleCn());
        published.setSubtitle("用户原创英语互动故事");
        published.setDescription(submission.getPremise());
        published.setCefrLevel(submission.getCefrLevel());
        published.setCategory(category(submission.getTheme()));
        published.setDifficulty(levelWeight(submission.getCefrLevel()));
        published.setEstimatedMinutes(8);
        published.setTotalChapters(1);
        // stories.author_id references admin_users, not regular users.
        // Preserve ownership on user_stories and publish this without an admin author.
        published.setAuthorId(null);
        published.setStatus(2);
        published.setPublishedAt(LocalDateTime.now());
        published.setViewCount(0); published.setLikeCount(0); published.setStudentsCount(0);
        published.setRating(BigDecimal.ZERO); published.setReviewCount(0);
        published.setTags(json(List.of(submission.getTheme(), "用户投稿")));
        published.setObjectives("[]"); published.setAudience(json(List.of(submission.getCefrLevel())));
        published.setLevelColor("purple");
        published = stories.save(published);

        String english = storyText(submission, true);
        String chinese = storyText(submission, false);
        Chapter chapter = new Chapter();
        chapter.setStoryId(published.getId()); chapter.setChapterNumber(1); chapter.setOrderIndex(1);
        chapter.setTitle("Chapter 1: " + submission.getTitle()); chapter.setTitleCn(submission.getTitleCn());
        chapter.setReadingContentEn(english); chapter.setReadingContentCn(chinese);
        chapter.setEstimatedMinutes(8); chapter.setStatus(2);
        chapters.save(chapter);

        submission.setStatus("published"); submission.setPublishedStoryId(published.getId());
        submission.setReviewedAt(LocalDateTime.now()); submission.setReviewFeedback(null);
        userStories.save(submission);
        return view(submission);
    }

    @Transactional
    public Map<String, Object> reject(Long id, String feedback) {
        UserStory submission = userStories.findByIdForUpdate(id).orElseThrow(() -> BusinessException.notFound("投稿不存在"));
        if (!"pending_review".equals(submission.getStatus())) throw BusinessException.badRequest("这条投稿已处理");
        String reason = text(feedback, 1000, "请填写退回原因");
        submission.setStatus("rejected"); submission.setReviewFeedback(reason);
        submission.setReviewedAt(LocalDateTime.now());
        return view(userStories.save(submission));
    }

    private String storyText(UserStory story, boolean english) {
        StringBuilder content = new StringBuilder(english ? story.getOpeningEnglish() : story.getOpeningChinese());
        for (Map<String, Object> turn : turns(story)) {
            Object raw = turn.get("assistant");
            if (!(raw instanceof Map<?, ?> assistant)) continue;
            Object value = assistant.get(english ? "narrativeEnglish" : "narrativeChinese");
            if (value instanceof String text && !text.isBlank()) content.append("\n\n").append(text);
        }
        return content.toString();
    }

    public String publicationText(UserStory story) {
        return "Title: " + story.getTitle() + "\nPremise: " + story.getPremise()
                + "\nEnglish story:\n" + storyText(story, true);
    }

    private Map<String, Object> view(UserStory story) {
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("id", story.getId()); result.put("userId", story.getUserId());
        result.put("theme", story.getTheme()); result.put("cefrLevel", story.getCefrLevel());
        result.put("title", story.getTitle()); result.put("titleCn", story.getTitleCn());
        result.put("premise", story.getPremise()); result.put("openingEnglish", story.getOpeningEnglish());
        result.put("openingChinese", story.getOpeningChinese());
        result.put("learningGoal", story.getLearningGoal());
        result.put("targetPhrases", readStringList(story.getTargetPhrases()));
        result.put("openingChoices", readStringList(story.getOpeningChoices()));
        result.put("learningItems", readList(story.getLearningItems())); result.put("turns", turns(story));
        result.put("completed", Boolean.TRUE.equals(story.getCompleted()));
        result.put("status", story.getStatus()); result.put("reviewFeedback", story.getReviewFeedback());
        result.put("submittedAt", story.getSubmittedAt()); result.put("reviewedAt", story.getReviewedAt());
        result.put("publishedStoryId", story.getPublishedStoryId());
        result.put("createdAt", story.getCreatedAt()); result.put("updatedAt", story.getUpdatedAt());
        return result;
    }

    private Map<String, Object> turnResponse(UserStory story, Map<String, Object> assistant, boolean replayed) {
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("story", view(story));
        result.put("turn", assistant);
        result.put("replayed", replayed);
        return result;
    }

    private List<Map<String, Object>> readList(String source) {
        try { return mapper.readValue(source, new TypeReference<>() {}); }
        catch (Exception exception) { return List.of(); }
    }

    private List<String> readStringList(String source) {
        try { return mapper.readValue(source, new TypeReference<>() {}); }
        catch (Exception exception) { return List.of(); }
    }

    private String json(Object value) {
        try { return mapper.writeValueAsString(value); }
        catch (Exception exception) { throw BusinessException.badRequest("故事数据格式无效"); }
    }

    private Map<String, Object> stringKeyMap(Map<?, ?> source) {
        Map<String, Object> result = new LinkedHashMap<>();
        source.forEach((key, value) -> { if (key instanceof String name) result.put(name, value); });
        return result;
    }

    private String text(Object raw, int max, String message) {
        String value = raw == null ? "" : String.valueOf(raw).trim();
        if (value.isBlank()) throw BusinessException.badRequest(message);
        if (value.length() > max) throw BusinessException.badRequest("故事内容超出长度限制");
        return value;
    }

    private String optionalText(Object raw, int max) {
        if (raw == null) return null;
        String value = String.valueOf(raw).trim();
        if (value.isBlank()) return null;
        if (value.length() > max) throw BusinessException.badRequest("故事内容超出长度限制");
        return value;
    }

    private String category(String theme) {
        return switch (theme) { case "workplace", "interview" -> "business"; case "world" -> "culture"; default -> theme; };
    }

    private int levelWeight(String level) { return switch (level) { case "A1" -> 1; case "A2" -> 2; case "B1" -> 3; case "B2" -> 4; default -> 5; }; }
}
