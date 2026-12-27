package com.lexical.spark.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.lexical.spark.entity.UserStory;
import com.lexical.spark.repository.ChapterRepository;
import com.lexical.spark.repository.StoryRepository;
import com.lexical.spark.repository.UserStoryRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserStoryServiceIdempotencyTest {
    @Mock UserStoryRepository userStories;
    @Mock StoryRepository stories;
    @Mock ChapterRepository chapters;
    @Mock MembershipService membership;

    @Test
    void retryWithSameClientRequestIdDoesNotAppendOrConsumeTwice() {
        UserStory story = new UserStory();
        story.setId(9L);
        story.setUserId(3L);
        story.setTheme("campus");
        story.setCefrLevel("B1");
        story.setTitle("A New Club");
        story.setTitleCn("新社团");
        story.setPremise("在社团活动中练习表达");
        story.setOpeningEnglish("Maya opens her notebook.");
        story.setOpeningChinese("Maya 打开了笔记本。");
        story.setLearningItems("[]");
        story.setTargetPhrases("[]");
        story.setOpeningChoices("[]");
        story.setTurns("[]");
        story.setStatus("private");

        when(userStories.findOwnedForUpdate(9L, 3L)).thenReturn(Optional.of(story));
        when(userStories.save(any(UserStory.class))).thenAnswer(invocation -> invocation.getArgument(0));
        UserStoryService service = new UserStoryService(
                userStories, stories, chapters, new ObjectMapper(), membership);
        Map<String, Object> assistant = Map.of(
                "narrativeEnglish", "Maya smiles.",
                "narrativeChinese", "Maya 笑了。",
                "encouragement", "很好",
                "naturalExpression", "If only I had joined sooner.",
                "learningItems", List.of(Map.of(
                        "phrase", "if only", "meaningCn", "要是……就好了",
                        "exampleEnglish", "If only I had more time.")),
                "choices", List.of("Ask Maya a question", "Share an idea"));

        Map<String, Object> first = service.appendTurn(3L, 9L, "Ask Maya", "request-12345678", assistant);
        Map<String, Object> retry = service.appendTurn(3L, 9L, "Ask Maya", "request-12345678", assistant);

        assertEquals(false, first.get("replayed"));
        assertEquals(true, retry.get("replayed"));
        assertEquals(1, service.turns(story).size());
        verify(membership, times(1)).consume(3L, MembershipService.STORY_TURN_AI, 1);
        verify(userStories, times(1)).save(story);
    }

    @Test
    void deleteUsesTheLockedStorySnapshot() {
        UserStory story = new UserStory();
        story.setId(9L);
        story.setUserId(3L);
        story.setStatus("private");
        when(userStories.findOwnedForUpdate(9L, 3L)).thenReturn(Optional.of(story));
        UserStoryService service = new UserStoryService(
                userStories, stories, chapters, new ObjectMapper(), membership);

        assertDoesNotThrow(() -> service.deleteMine(3L, 9L));
        verify(userStories).delete(story);
    }
}
