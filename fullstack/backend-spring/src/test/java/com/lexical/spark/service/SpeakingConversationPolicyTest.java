package com.lexical.spark.service;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class SpeakingConversationPolicyTest {

    @Test
    void detectsChineseAndClampsModelScores() {
        assertTrue(SpeakingConversationPolicy.containsHan("我想问前台钥匙在哪里"));
        assertFalse(SpeakingConversationPolicy.containsHan("Could you help me find my key?"));
        assertEquals(0, SpeakingConversationPolicy.clampScore(-8));
        assertEquals(78, SpeakingConversationPolicy.clampScore(78));
        assertEquals(100, SpeakingConversationPolicy.clampScore(135));
    }

    @Test
    void trimsStoryContextBeforeItIsSentToTheModel() {
        String longContext = "story ".repeat(1000);
        String safe = SpeakingConversationPolicy.safeText(longContext, 1200);
        assertTrue(safe.length() <= 1200);
        assertTrue(safe.length() >= 1190);
        assertFalse(safe.endsWith(" "));
    }
}
