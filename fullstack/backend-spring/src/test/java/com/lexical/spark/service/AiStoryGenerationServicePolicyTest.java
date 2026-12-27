package com.lexical.spark.service;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AiStoryGenerationServicePolicyTest {

    private final AiStoryGenerationService service = new AiStoryGenerationService(null, null, null);

    @Test
    void historyKeepsOnlyRecentBoundedItemsInsteadOfRejectingTheStory() {
        List<AiStoryGenerationService.StoryHistoryItem> history = new ArrayList<>();
        for (int index = 0; index < 12; index++) {
            history.add(new AiStoryGenerationService.StoryHistoryItem(
                    index % 2 == 0 ? "user" : "assistant",
                    "turn-" + index + "-" + "x".repeat(900)));
        }

        String compact = service.normalizeHistory(history);

        assertFalse(compact.contains("turn-7-"));
        assertTrue(compact.contains("turn-8-"));
        assertTrue(compact.contains("turn-11-"));
        assertTrue(compact.length() < 3_000);
    }
}
