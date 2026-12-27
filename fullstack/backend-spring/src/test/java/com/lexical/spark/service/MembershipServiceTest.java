package com.lexical.spark.service;

import com.lexical.spark.entity.AiQuotaUsage;
import com.lexical.spark.entity.AiTrialUsage;
import com.lexical.spark.entity.UserProfile;
import com.lexical.spark.exception.BusinessException;
import com.lexical.spark.repository.AiQuotaUsageRepository;
import com.lexical.spark.repository.AiTrialUsageRepository;
import com.lexical.spark.repository.UserProfileRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class MembershipServiceTest {
    private UserProfileRepository profileRepository;
    private AiQuotaUsageRepository usageRepository;
    private AiTrialUsageRepository trialUsageRepository;
    private MembershipService service;

    @BeforeEach
    void setUp() {
        profileRepository = mock(UserProfileRepository.class);
        usageRepository = mock(AiQuotaUsageRepository.class);
        trialUsageRepository = mock(AiTrialUsageRepository.class);
        service = new MembershipService(profileRepository, usageRepository, trialUsageRepository);
    }

    @Test
    void freePlanReportsRemainingQuota() {
        when(profileRepository.findByUserId(1L)).thenReturn(Optional.empty());
        when(trialUsageRepository.findByUserIdAndFeatureCode(1L, MembershipService.READING_AI)).thenReturn(Optional.empty());

        Map<String, Object> quota = service.quota(1L, MembershipService.READING_AI);

        assertEquals("free", quota.get("plan"));
        assertEquals(3, quota.get("limit"));
        assertEquals(3, quota.get("remaining"));
    }

    @Test
    void activePremiumUsesHigherLimit() {
        UserProfile profile = new UserProfile();
        profile.setSubscriptionType("premium");
        profile.setSubscriptionExpiresAt(LocalDateTime.now().plusDays(1));
        when(profileRepository.findByUserId(2L)).thenReturn(Optional.of(profile));
        when(usageRepository.findByUserIdAndFeatureCodeAndUsageDate(
                2L, MembershipService.WRITING_AI, LocalDate.now())).thenReturn(Optional.empty());

        Map<String, Object> quota = service.quota(2L, MembershipService.WRITING_AI);

        assertEquals("premium", quota.get("plan"));
        assertEquals(30, quota.get("limit"));
    }

    @Test
    void assistantQuestionQuotaIsTenForFreeUsersAndThirtyForPremiumUsers() {
        when(profileRepository.findByUserId(4L)).thenReturn(Optional.empty());
        when(usageRepository.findByUserIdAndFeatureCodeAndUsageDate(
                4L, MembershipService.ASSISTANT_AI, LocalDate.now())).thenReturn(Optional.empty());

        Map<String, Object> freeQuota = service.quota(4L, MembershipService.ASSISTANT_AI);

        assertEquals("free", freeQuota.get("plan"));
        assertEquals(10, freeQuota.get("limit"));
        assertEquals(10, freeQuota.get("remaining"));

        UserProfile premium = new UserProfile();
        premium.setSubscriptionType("premium");
        premium.setSubscriptionExpiresAt(LocalDateTime.now().plusDays(1));
        when(profileRepository.findByUserId(5L)).thenReturn(Optional.of(premium));
        when(usageRepository.findByUserIdAndFeatureCodeAndUsageDate(
                5L, MembershipService.ASSISTANT_AI, LocalDate.now())).thenReturn(Optional.empty());

        Map<String, Object> premiumQuota = service.quota(5L, MembershipService.ASSISTANT_AI);

        assertEquals("premium", premiumQuota.get("plan"));
        assertEquals(30, premiumQuota.get("limit"));
        assertEquals(30, premiumQuota.get("remaining"));
    }

    @Test
    void consumeRejectsRequestAfterDailyLimit() {
        AiTrialUsage usage = new AiTrialUsage();
        usage.setUsedUnits(3);
        when(profileRepository.findByUserId(3L)).thenReturn(Optional.empty());
        when(trialUsageRepository.findByUserIdAndFeatureCode(
                3L, MembershipService.READING_AI)).thenReturn(Optional.of(usage));

        BusinessException error = assertThrows(BusinessException.class,
                () -> service.consume(3L, MembershipService.READING_AI, 1));

        assertEquals(429, error.getCode());
    }
}
