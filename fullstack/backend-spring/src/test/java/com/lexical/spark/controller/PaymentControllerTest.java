package com.lexical.spark.controller;

import com.lexical.spark.entity.PaymentOrder;
import com.lexical.spark.entity.UserProfile;
import com.lexical.spark.exception.BusinessException;
import com.lexical.spark.repository.PaymentOrderRepository;
import com.lexical.spark.repository.UserProfileRepository;
import com.lexical.spark.security.AuthPrincipal;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class PaymentControllerTest {
    private final PaymentOrderRepository orders = mock(PaymentOrderRepository.class);
    private final UserProfileRepository profiles = mock(UserProfileRepository.class);
    private final PaymentController controller = new PaymentController(orders, profiles, true);

    @BeforeEach void login() {
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(new AuthPrincipal(42L, "user"), null));
    }
    @AfterEach void cleanup() { SecurityContextHolder.clearContext(); }

    @Test void disabledTestPaymentCannotCreateOrPay() {
        PaymentController disabled = new PaymentController(orders, profiles, false);
        assertThrows(BusinessException.class, () -> disabled.create(new PaymentController.CreateOrderRequest("monthly")));
        assertThrows(BusinessException.class, () -> disabled.mockPay("MOCK1"));
        verifyNoInteractions(orders, profiles);
    }

    @Test void cannotPayAnotherUsersOrder() {
        when(orders.findByOrderNoAndUserId("MOCK1", 42L)).thenReturn(Optional.empty());
        assertThrows(BusinessException.class, () -> controller.mockPay("MOCK1"));
        verifyNoInteractions(profiles);
    }

    @Test void paymentActivatesAndRepeatDoesNotExtendTwice() {
        PaymentOrder order = new PaymentOrder();
        order.setUserId(42L); order.setOrderNo("MOCK1"); order.setPlanCode("monthly"); order.setStatus("PENDING");
        UserProfile profile = new UserProfile(); profile.setUserId(42L);
        when(orders.findByOrderNoAndUserId("MOCK1", 42L)).thenReturn(Optional.of(order));
        when(profiles.findForUpdateByUserId(42L)).thenReturn(Optional.of(profile));
        LocalDateTime before = LocalDateTime.now();
        controller.mockPay("MOCK1");
        LocalDateTime expiry = profile.getSubscriptionExpiresAt();
        assertEquals("premium", profile.getSubscriptionType());
        assertEquals("PAID", order.getStatus());
        assertFalse(expiry.isBefore(before.plusDays(30)));
        controller.mockPay("MOCK1");
        assertEquals(expiry, profile.getSubscriptionExpiresAt());
        verify(profiles, times(1)).save(profile);
    }
}
