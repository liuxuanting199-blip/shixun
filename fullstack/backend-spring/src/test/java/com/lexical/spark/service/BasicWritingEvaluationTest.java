package com.lexical.spark.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.beans.factory.ObjectProvider;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;

class BasicWritingEvaluationTest {
    @SuppressWarnings("unchecked")
    private final AiLearningService service = new AiLearningService(
            mock(ObjectProvider.class), mock(ObjectProvider.class), mock(RagClient.class),
            mock(MembershipService.class), new ObjectMapper());

    @Test void oneSentenceDoesNotPretendToBeAQualityScore() {
        Map<String, Object> result = service.evaluateWritingBasic("I love books.", "Describe your experience", "B1");
        assertFalse(result.containsKey("scores"));
        assertFalse(result.containsKey("cefrLevel"));
        assertEquals(3, ((Map<?, ?>) result.get("stats")).get("wordCount"));
        assertEquals(150, result.get("targetWordCount"));
        assertTrue(((java.util.List<?>) result.get("issues")).stream().anyMatch(v -> v.toString().contains("低于建议")));
    }

    @Test void targetAndSignalsReflectTextWithoutClaimingGrammarAccuracy() {
        Map<String, Object> result = service.evaluateWritingBasic("i go school because it fun", "", "A2");
        Map<?, ?> checks = (Map<?, ?>) result.get("checks");
        assertEquals(false, checks.get("startsWithCapital"));
        assertEquals(false, checks.get("endsWithSentencePunctuation"));
        assertEquals(true, checks.get("hasConnector"));
        assertEquals(80, result.get("targetWordCount"));
        assertFalse(result.containsKey("scores"));
    }
}
