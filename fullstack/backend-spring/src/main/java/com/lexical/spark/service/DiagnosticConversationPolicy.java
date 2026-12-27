package com.lexical.spark.service;

import java.util.List;
import java.util.Locale;
import java.util.Set;

/** Deterministic boundaries around the AI-driven diagnostic conversation. */
public final class DiagnosticConversationPolicy {
    public static final String FIRST_SCENE = "daily_communication";
    public static final List<String> SCENES = List.of(
            FIRST_SCENE,
            "comprehension",
            "expression",
            "grammar",
            "vocabulary"
    );
    private static final Set<String> CEFR_LEVELS = Set.of("A1", "A2", "B1", "B2", "C1", "C2");

    private DiagnosticConversationPolicy() {}

    public static String normalizeScene(String sceneId) {
        if (sceneId == null || !SCENES.contains(sceneId)) return FIRST_SCENE;
        return sceneId;
    }

    public static int clampScore(Integer value) {
        if (value == null) return 0;
        return Math.max(0, Math.min(100, value));
    }

    public static String normalizeCefr(String value) {
        if (value == null) return "A1";
        String normalized = value.trim().toUpperCase(Locale.ROOT);
        return CEFR_LEVELS.contains(normalized) ? normalized : "A1";
    }

    public static int normalizeTurn(Integer value) {
        if (value == null) return 1;
        return Math.max(1, Math.min(3, value));
    }

    public static String nextScene(String sceneId) {
        int index = SCENES.indexOf(normalizeScene(sceneId));
        return index >= 0 && index < SCENES.size() - 1 ? SCENES.get(index + 1) : null;
    }

    /** A scene normally ends on turn two; the model may request one bounded third turn. */
    public static boolean shouldCompleteScene(int turn, boolean requestThirdTurn) {
        int normalized = normalizeTurn(turn);
        return normalized >= 3 || (normalized >= 2 && !requestThirdTurn);
    }

    public static String safeText(String value, int maxLength) {
        if (value == null) return "";
        String normalized = value.trim();
        return normalized.length() <= maxLength ? normalized : normalized.substring(0, maxLength);
    }

    public static boolean containsHan(String value) {
        return value != null && value.matches(".*[\\p{IsHan}].*");
    }
}
