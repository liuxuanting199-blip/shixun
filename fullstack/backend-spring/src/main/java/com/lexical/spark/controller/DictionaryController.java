package com.lexical.spark.controller;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.lexical.spark.entity.DictionaryEntry;
import com.lexical.spark.entity.Vocabulary;
import com.lexical.spark.exception.BusinessException;
import com.lexical.spark.repository.DictionaryEntryRepository;
import com.lexical.spark.repository.VocabularyRepository;
import com.lexical.spark.util.ApiResponse;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.web.bind.annotation.*;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/dictionary")
public class DictionaryController {

    private final DictionaryEntryRepository dictionaryRepository;
    private final VocabularyRepository vocabularyRepository;
    private final ObjectMapper objectMapper;
    private final ObjectProvider<ChatClient.Builder> chatClientBuilder;

    public DictionaryController(DictionaryEntryRepository dictionaryRepository,
                                VocabularyRepository vocabularyRepository,
                                ObjectMapper objectMapper,
                                ObjectProvider<ChatClient.Builder> chatClientBuilder) {
        this.dictionaryRepository = dictionaryRepository;
        this.vocabularyRepository = vocabularyRepository;
        this.objectMapper = objectMapper;
        this.chatClientBuilder = chatClientBuilder;
    }

    @GetMapping("/{word}")
    public ApiResponse<Map<String, Object>> lookup(@PathVariable String word) {
        String normalized = word.toLowerCase(Locale.ROOT).replaceAll("[^a-z'-]", "").trim();
        if (normalized.isBlank() || normalized.length() > 100) {
            throw BusinessException.badRequest("无效的英文单词");
        }
        List<DictionaryEntry> entries = dictionaryRepository
                .findByNormalizedLemmaAndLanguageOrderByIdAsc(normalized, "en");
        if (!entries.isEmpty()) return ApiResponse.success(fromDictionary(entries));
        Vocabulary vocabulary = vocabularyRepository.findFirstByWordIgnoreCase(normalized).orElse(null);
        if (vocabulary != null && hasUsableDictionaryDetail(vocabulary)) {
            return ApiResponse.success(fromVocabulary(vocabulary));
        }

        // A reading word must never turn into a browser-facing 404 merely because the
        // curated dictionary is still being expanded.  The fallback is a real Spring AI
        // request, is cached in dictionary_entries, and is explicitly marked as generated
        // in the stored source metadata.  It is not fabricated client-side data.
        DictionaryEntry generated = generateFallback(normalized);
        if (generated != null) return ApiResponse.success(fromDictionary(List.of(generated)));
        if (vocabulary != null) return ApiResponse.success(fromVocabulary(vocabulary));

        Map<String, Object> unavailable = new LinkedHashMap<>();
        unavailable.put("word", normalized);
        unavailable.put("meaningCn", null);
        unavailable.put("meaningEn", null);
        unavailable.put("phoneticUs", null);
        unavailable.put("phoneticUk", null);
        unavailable.put("examples", List.of());
        unavailable.put("synonyms", List.of());
        unavailable.put("lookupStatus", "unavailable");
        return ApiResponse.success(unavailable);
    }

    private boolean hasUsableDictionaryDetail(Vocabulary vocabulary) {
        return vocabulary.getMeaningCn() != null && !vocabulary.getMeaningCn().isBlank()
                && !"暂无中文释义".equals(vocabulary.getMeaningCn())
                && vocabulary.getPhonetic() != null && !vocabulary.getPhonetic().isBlank();
    }

    private DictionaryEntry generateFallback(String word) {
        ChatClient.Builder builder = chatClientBuilder.getIfAvailable();
        if (builder == null) return null;
        try {
            AiDictionaryEntry answer = builder.build().prompt()
                    .system("You are an English learner dictionary. Return accurate, concise data only. "
                            + "Never invent a pronunciation, a definition, or an example when uncertain.")
                    .user("""
                            Look up the English word %s. Return Chinese definitions suitable for a learner,
                            an IPA pronunciation if known, one part of speech, a brief English definition, and one
                            original neutral example sentence. Do not use markdown.
                            """.formatted(word))
                    .call().entity(AiDictionaryEntry.class);
            if (answer == null || blank(answer.meaningCn()) || blank(answer.phonetic())) return null;

            DictionaryEntry entry = new DictionaryEntry();
            entry.setLemma(word);
            entry.setNormalizedLemma(word);
            entry.setLanguage("en");
            entry.setPhoneticUs(trim(answer.phonetic(), 100));
            entry.setPartOfSpeech(trim(answer.partOfSpeech(), 50));
            entry.setMeaningCn(trim(answer.meaningCn(), 4000));
            entry.setMeaningEn(trim(answer.meaningEn(), 4000));
            entry.setExamples(objectMapper.writeValueAsString(blank(answer.example()) ? List.of() : List.of(answer.example().trim())));
            entry.setSynonyms("[]");
            entry.setAntonyms("[]");
            entry.setSourceName("spring-ai-dictionary-fallback");
            entry.setLicenseCode("generated");
            entry.setSourceVersion("runtime");
            entry.setReviewStatus("generated");
            return dictionaryRepository.save(entry);
        } catch (Exception ignored) {
            // Dictionary lookup remains graceful if the configured provider is offline,
            // misconfigured, or has no available quota.  The client receives a normal
            // response and can still add an existing vocabulary record.
            return null;
        }
    }

    private boolean blank(String value) {
        return value == null || value.isBlank();
    }

    private String trim(String value, int maximum) {
        if (blank(value)) return null;
        return value.trim().substring(0, Math.min(maximum, value.trim().length()));
    }

    private Map<String, Object> fromDictionary(List<DictionaryEntry> entries) {
        DictionaryEntry first = entries.get(0);
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("word", first.getLemma());
        result.put("vocabularyId", null);
        result.put("phoneticUs", first.getPhoneticUs());
        result.put("phoneticUk", first.getPhoneticUk());
        result.put("partOfSpeech", first.getPartOfSpeech());
        result.put("meaningCn", first.getMeaningCn());
        result.put("meaningEn", first.getMeaningEn());
        result.put("synonyms", parseArray(first.getSynonyms()));
        result.put("antonyms", parseArray(first.getAntonyms()));
        result.put("examples", parseArray(first.getExamples()));
        result.put("audioUsUrl", first.getAudioUsUrl());
        result.put("audioUkUrl", first.getAudioUkUrl());
        result.put("source", Map.of(
                "name", first.getSourceName(),
                "license", first.getLicenseCode() == null ? "unknown" : first.getLicenseCode(),
                "version", first.getSourceVersion() == null ? "unknown" : first.getSourceVersion()));
        return result;
    }

    private Map<String, Object> fromVocabulary(Vocabulary vocabulary) {
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("word", vocabulary.getWord());
        result.put("vocabularyId", vocabulary.getId());
        result.put("phoneticUs", vocabulary.getPhonetic());
        result.put("phoneticUk", null);
        result.put("partOfSpeech", vocabulary.getWordType());
        result.put("meaningCn", vocabulary.getMeaningCn());
        result.put("meaningEn", vocabulary.getMeaningEn());
        result.put("synonyms", parseArray(vocabulary.getSynonyms()));
        result.put("antonyms", List.of());
        result.put("examples", vocabulary.getExampleSentence() == null
                ? List.of() : List.of(vocabulary.getExampleSentence()));
        result.put("audioUsUrl", vocabulary.getAudioUrl());
        result.put("audioUkUrl", null);
        result.put("cefrLevel", vocabulary.getCefrLevel());
        result.put("source", Map.of("name", "lexical-spark-reviewed-vocabulary", "license", "internal"));
        return result;
    }

    private List<String> parseArray(String value) {
        if (value == null || value.isBlank()) return List.of();
        try {
            return objectMapper.readValue(value, new TypeReference<>() {});
        } catch (Exception ignored) {
            return List.of();
        }
    }

    private record AiDictionaryEntry(String phonetic, String partOfSpeech, String meaningCn,
                                     String meaningEn, String example) { }
}
