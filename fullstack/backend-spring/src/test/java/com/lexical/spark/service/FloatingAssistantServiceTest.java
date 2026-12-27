package com.lexical.spark.service;

import com.lexical.spark.controller.AiController.AssistantContext;
import com.lexical.spark.entity.Chapter;
import com.lexical.spark.entity.Story;
import com.lexical.spark.repository.ChapterRepository;
import com.lexical.spark.repository.StoryRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.beans.factory.ObjectProvider;

import java.lang.reflect.Method;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class FloatingAssistantServiceTest {
    private StoryRepository storyRepository;
    private ChapterRepository chapterRepository;
    private FloatingAssistantService service;
    private Story story;
    private Chapter chapter;

    @BeforeEach
    @SuppressWarnings("unchecked")
    void setUp() {
        ObjectProvider<ChatClient.Builder> chatClientBuilder = mock(ObjectProvider.class);
        ObjectProvider<ChatMemory> chatMemoryProvider = mock(ObjectProvider.class);
        MembershipService membershipService = mock(MembershipService.class);
        RagClient ragClient = mock(RagClient.class);
        storyRepository = mock(StoryRepository.class);
        chapterRepository = mock(ChapterRepository.class);
        WritingPromptService writingPromptService = new WritingPromptService();
        service = new FloatingAssistantService(chatClientBuilder, chatMemoryProvider, membershipService, ragClient,
                storyRepository, chapterRepository, writingPromptService);

        story = new Story();
        story.setId(11L);
        story.setStatus(2);
        story.setTitle("The Lost Key");
        story.setTitleCn("丢失的钥匙");
        story.setCefrLevel("B1");
        story.setCategory("生活");
        story.setEstimatedMinutes(20);

        chapter = new Chapter();
        chapter.setId(21L);
        chapter.setStoryId(11L);
        chapter.setStatus(2);
        chapter.setChapterNumber(1);
        chapter.setTitle("A Helpful Neighbor");
        chapter.setTitleCn("热心的邻居");
        chapter.setEstimatedMinutes(10);
        chapter.setReadingContentEn("Lina lost her key on the way home. Her neighbor helped her look for it and they found it near the gate.");

        when(storyRepository.existsByIdAndStatus(11L, 2)).thenReturn(true);
        when(storyRepository.findById(11L)).thenReturn(Optional.of(story));
        when(chapterRepository.findById(21L)).thenReturn(Optional.of(chapter));
    }

    @Test
    void writingIdeaIsAnsweredFromCurrentPublishedChapterWithoutModelOrRag() {
        Map<String, Object> result = service.answer(1L, "这篇文章的作文怎么写？给我一些思路", 11L, 21L,
                new AssistantContext("writing", null, null, null));

        assertEquals("direct_writing_idea", result.get("mode"));
        assertEquals(false, result.get("aiPowered"));
        assertTrue(String.valueOf(result.get("answer")).contains("主题—情节/经历—感受"));
        assertTrue(String.valueOf(result.get("answer")).contains("A Helpful Neighbor"));
    }

    @Test
    void directWritingIdeaUsesMultipleSseDeltasBeforeResult() {
        List<FloatingAssistantService.AssistantStreamEvent> events = service.answerStream(1L,
                        "这篇文章的作文怎么写？给我一些思路", 11L, 21L,
                        new AssistantContext("writing", null, null, null))
                .collectList().block();

        assertTrue(events.stream().filter(event -> "delta".equals(event.type())).count() > 1);
        assertEquals("result", events.get(events.size() - 1).type());
        assertEquals("direct_writing_idea", events.get(events.size() - 1).result().get("mode"));
    }

    @Test
    void foreignStoryHitFallsBackOnlyToTheValidatedCurrentChapter() throws Exception {
        RagClient.Citation foreign = new RagClient.Citation("foreign", "foreign", "1",
                "Forest", "A fox in the forest", 0.99, "chapter", 12L, 22L, null);
        RagClient.RetrieveResponse retrieval = new RagClient.RetrieveResponse("question", "milvus_lite",
                List.of(foreign), List.of());
        Method fallback = FloatingAssistantService.class.getDeclaredMethod("withPublishedChapterFallback",
                RagClient.RetrieveResponse.class, String.class, Long.class, Long.class);
        fallback.setAccessible(true);

        RagClient.RetrieveResponse result = (RagClient.RetrieveResponse) fallback.invoke(service, retrieval,
                "解释这个情节", 11L, 21L);

        assertEquals("published_content_fallback", result.retrievalMode());
        assertEquals(1, result.citations().size());
        assertEquals(11L, result.citations().get(0).storyId());
        assertEquals(21L, result.citations().get(0).chapterId());
        assertEquals("published_chapter_fallback", result.citations().get(0).sourceType());
        assertFalse(result.citations().get(0).text().isBlank());
    }
}
