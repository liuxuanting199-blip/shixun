package com.lexical.spark.service;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class DiagnosticConversationPolicyTest {

    @Test
    void invalidSceneFallsBackToDailyCommunication() {
        assertEquals("daily_communication", DiagnosticConversationPolicy.normalizeScene("unknown"));
        assertEquals("daily_communication", DiagnosticConversationPolicy.normalizeScene(null));
    }

    @Test
    void scoresAreClampedToARealPercentage() {
        assertEquals(0, DiagnosticConversationPolicy.clampScore(-8));
        assertEquals(72, DiagnosticConversationPolicy.clampScore(72));
        assertEquals(100, DiagnosticConversationPolicy.clampScore(140));
        assertEquals(0, DiagnosticConversationPolicy.clampScore(null));
    }

    @Test
    void cefrAndTurnsAreBounded() {
        assertEquals("B2", DiagnosticConversationPolicy.normalizeCefr("b2"));
        assertEquals("A1", DiagnosticConversationPolicy.normalizeCefr("expert"));
        assertEquals(1, DiagnosticConversationPolicy.normalizeTurn(null));
        assertEquals(1, DiagnosticConversationPolicy.normalizeTurn(-2));
        assertEquals(3, DiagnosticConversationPolicy.normalizeTurn(9));
    }

    @Test
    void scenesAdvanceInTheFixedAssessmentOrder() {
        assertEquals("comprehension", DiagnosticConversationPolicy.nextScene("daily_communication"));
        assertEquals("expression", DiagnosticConversationPolicy.nextScene("comprehension"));
        assertEquals("grammar", DiagnosticConversationPolicy.nextScene("expression"));
        assertEquals("vocabulary", DiagnosticConversationPolicy.nextScene("grammar"));
        assertNull(DiagnosticConversationPolicy.nextScene("vocabulary"));
    }

    @Test
    void sceneEndsAfterTwoTurnsUnlessOneBoundedFollowUpIsRequested() {
        assertFalse(DiagnosticConversationPolicy.shouldCompleteScene(1, false));
        assertTrue(DiagnosticConversationPolicy.shouldCompleteScene(2, false));
        assertFalse(DiagnosticConversationPolicy.shouldCompleteScene(2, true));
        assertTrue(DiagnosticConversationPolicy.shouldCompleteScene(3, true));
    }
}
