package com.lexical.spark.service;

import com.lexical.spark.entity.AiQuotaUsage;
import com.lexical.spark.entity.UserProfile;
import com.lexical.spark.exception.BusinessException;
import com.lexical.spark.repository.AiQuotaUsageRepository;
import com.lexical.spark.repository.AiTrialUsageRepository;
import com.lexical.spark.entity.AiTrialUsage;
import com.lexical.spark.repository.UserProfileRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

@Service
public class MembershipService {

    public static final String READING_AI = "reading_ai";
    /** Dedicated quota for the global learning Q&A assistant. */
    public static final String ASSISTANT_AI = "assistant_ai";
    public static final String WRITING_AI = "writing_ai";
    public static final String SPEAKING_AI = "speaking_ai";
    public static final String TTS_AI = "tts_ai";
    public static final String LISTENING_AI = "listening_ai";
    /** 每日自定义故事生成次数：普通用户 10 次，会员 30 次。 */
    public static final String STORY_AI = "story_ai";
    public static final String STORY_TURN_AI = "story_turn_ai";
    private static final int TRIAL_LIMIT = 3;

    private static final Map<String, Integer> FREE_LIMITS = Map.ofEntries(
            Map.entry(READING_AI, 5),
            Map.entry(ASSISTANT_AI, 10),
            Map.entry(WRITING_AI, 2),
            Map.entry(SPEAKING_AI, 3),
            Map.entry(LISTENING_AI, 3),
            Map.entry(TTS_AI, 10),
            Map.entry(STORY_AI, 10),
            Map.entry(STORY_TURN_AI, 5));

    private static final Map<String, Integer> PREMIUM_LIMITS = Map.ofEntries(
            Map.entry(READING_AI, 100),
            Map.entry(ASSISTANT_AI, 30),
            Map.entry(WRITING_AI, 30),
            Map.entry(SPEAKING_AI, 50),
            Map.entry(LISTENING_AI, 50),
            Map.entry(TTS_AI, 100),
            Map.entry(STORY_AI, 30),
            Map.entry(STORY_TURN_AI, 100));

    private final UserProfileRepository profileRepository;
    private final AiQuotaUsageRepository usageRepository;
    private final AiTrialUsageRepository trialUsageRepository;

    public MembershipService(UserProfileRepository profileRepository,
                             AiQuotaUsageRepository usageRepository,
                             AiTrialUsageRepository trialUsageRepository) {
        this.profileRepository = profileRepository;
        this.usageRepository = usageRepository;
        this.trialUsageRepository = trialUsageRepository;
    }

    public boolean isPremium(Long userId) {
        return profileRepository.findByUserId(userId)
                .map(this::hasActivePremium)
                .orElse(false);
    }

    @Transactional
    public Map<String, Object> quota(Long userId, String featureCode) {
        if (!isPremium(userId) && isTrialFeature(featureCode)) {
            int used = trialUsageRepository.findByUserIdAndFeatureCode(userId, featureCode)
                    .map(AiTrialUsage::getUsedUnits).orElse(0);
            Map<String, Object> result = new LinkedHashMap<>();
            result.put("feature", featureCode);
            result.put("plan", "free");
            result.put("quotaType", "new_user_trial");
            result.put("limit", TRIAL_LIMIT);
            result.put("used", used);
            result.put("remaining", Math.max(0, TRIAL_LIMIT - used));
            result.put("resetsAt", null);
            result.put("upgradeMessage", "试用结束后可继续使用基础练习，升级会员解锁更多 AI 深度评测。");
            return result;
        }
        int limit = limitFor(userId, featureCode);
        int used = usageRepository.findByUserIdAndFeatureCodeAndUsageDate(userId, featureCode, LocalDate.now())
                .map(AiQuotaUsage::getUsedUnits)
                .orElse(0);
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("feature", featureCode);
        result.put("plan", isPremium(userId) ? "premium" : "free");
        result.put("limit", limit);
        result.put("used", used);
        result.put("remaining", Math.max(0, limit - used));
        result.put("resetsAt", LocalDate.now().plusDays(1).atStartOfDay());
        return result;
    }

    @Transactional
    public void consume(Long userId, String featureCode, int units) {
        if (!isPremium(userId) && isTrialFeature(featureCode)) {
            trialUsageRepository.ensureRow(userId, featureCode);
            AiTrialUsage usage = trialUsageRepository.findByUserIdAndFeatureCode(userId, featureCode)
                    .orElseThrow(() -> new IllegalStateException("AI trial row was not created"));
            int next = usage.getUsedUnits() + Math.max(1, units);
            if (next > TRIAL_LIMIT) throw quotaExceeded(featureCode, false);
            usage.setUsedUnits(next);
            trialUsageRepository.save(usage);
            return;
        }
        int limit = limitFor(userId, featureCode);
        LocalDate today = LocalDate.now();
        usageRepository.ensureUsageRow(userId, featureCode, today);
        AiQuotaUsage usage = usageRepository
                .findByUserIdAndFeatureCodeAndUsageDate(userId, featureCode, today)
                .orElseThrow(() -> new IllegalStateException("AI quota row was not created"));
        int next = usage.getUsedUnits() + Math.max(1, units);
        if (next > limit) {
            throw quotaExceeded(featureCode, true);
        }
        usage.setUsedUnits(next);
        usageRepository.save(usage);
    }

    // quota() is called from this same bean, so its method-level transaction
    // would not be applied through a Spring proxy. Put the transaction on the
    // public request-path method to guarantee the pessimistic quota read runs
    // inside a transaction.
    @Transactional
    public void assertAvailable(Long userId, String featureCode) {
        Map<String, Object> current = quota(userId, featureCode);
        if (((Number) current.get("remaining")).intValue() <= 0) {
            throw quotaExceeded(featureCode, !isTrialFeature(featureCode));
        }
    }

    private int limitFor(Long userId, String featureCode) {
        Map<String, Integer> limits = isPremium(userId) ? PREMIUM_LIMITS : FREE_LIMITS;
        Integer limit = limits.get(featureCode);
        if (limit == null) {
            throw BusinessException.badRequest("未知 AI 功能: " + featureCode);
        }
        return limit;
    }

    private boolean isTrialFeature(String featureCode) {
        return READING_AI.equals(featureCode) || WRITING_AI.equals(featureCode)
                || SPEAKING_AI.equals(featureCode) || LISTENING_AI.equals(featureCode);
    }

    private BusinessException quotaExceeded(String featureCode, boolean daily) {
        String label = switch (featureCode) {
            case READING_AI -> "阅读 AI";
            case ASSISTANT_AI -> "AI 问答";
            case WRITING_AI -> "写作 AI";
            case SPEAKING_AI -> "口语 AI";
            case LISTENING_AI -> "听力 AI";
            case STORY_AI -> "故事生成";
            case STORY_TURN_AI -> "故事互动";
            default -> "AI";
        };
        return new BusinessException(429, HttpStatus.TOO_MANY_REQUESTS,
                daily ? label + "今日额度已用完，请明日再试或升级会员" : label + "的 3 次新用户试用已用完；基础练习仍可使用，升级会员可解锁深度评测");
    }

    private boolean hasActivePremium(UserProfile profile) {
        if (!"premium".equalsIgnoreCase(profile.getSubscriptionType())) return false;
        return profile.getSubscriptionExpiresAt() == null
                || profile.getSubscriptionExpiresAt().isAfter(LocalDateTime.now());
    }
}
