package com.lexical.spark.service;

import java.util.regex.Pattern;

final class SpeakingConversationPolicy {
    private static final Pattern HAN = Pattern.compile("[\\p{IsHan}]");

    private SpeakingConversationPolicy() {}

    static boolean containsHan(String value) {
        return value != null && HAN.matcher(value).find();
    }

    static int clampScore(Integer value) {
        if (value == null) return 0;
        return Math.max(0, Math.min(100, value));
    }

    static String safeText(String value, int maxLength) {
        if (value == null || maxLength <= 0) return "";
        String normalized = value.replaceAll("\\s+", " ").trim();
        if (normalized.length() <= maxLength) return normalized;
        return normalized.substring(0, maxLength).stripTrailing();
    }
}
