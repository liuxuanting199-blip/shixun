package com.lexical.spark.controller;

import com.lexical.spark.entity.PaymentOrder;
import com.lexical.spark.entity.UserProfile;
import com.lexical.spark.exception.BusinessException;
import com.lexical.spark.repository.PaymentOrderRepository;
import com.lexical.spark.repository.UserProfileRepository;
import com.lexical.spark.util.ApiResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.*;

/** Development-only mock payment flow. It never calls Alipay and is disabled outside an explicit mock setting. */
@RestController
@RequestMapping("/api/v1/payments")
public class PaymentController {
    private static final Map<String, Plan> PLANS = Map.of(
            "monthly", new Plan("monthly", "Spark 会员月卡", 2900, 30),
            "quarterly", new Plan("quarterly", "Spark 会员季卡", 7900, 90));
    private final PaymentOrderRepository orders;
    private final UserProfileRepository profiles;
    private final boolean mockEnabled;

    public PaymentController(PaymentOrderRepository orders, UserProfileRepository profiles,
                             @Value("${lexical.payment.mock-enabled:false}") boolean mockEnabled) {
        this.orders = orders; this.profiles = profiles; this.mockEnabled = mockEnabled;
    }

    @GetMapping("/plans")
    public ApiResponse<List<Plan>> plans() { return ApiResponse.success(PLANS.values().stream().sorted(Comparator.comparing(Plan::amountFen)).toList()); }

    @PostMapping("/orders")
    public ApiResponse<Map<String, Object>> create(@RequestBody CreateOrderRequest request) {
        Long userId = userId();
        if (!mockEnabled) throw new BusinessException(403, org.springframework.http.HttpStatus.FORBIDDEN, "测试支付未启用");
        Plan plan = Optional.ofNullable(PLANS.get(request.planCode())).orElseThrow(() -> BusinessException.badRequest("套餐不存在"));
        PaymentOrder order = new PaymentOrder();
        order.setOrderNo("MOCK" + UUID.randomUUID().toString().replace("-", "").substring(0, 20).toUpperCase(Locale.ROOT));
        order.setUserId(userId); order.setPlanCode(plan.code()); order.setAmountFen(plan.amountFen()); order.setStatus("PENDING");
        orders.save(order);
        return ApiResponse.success(Map.of("orderNo", order.getOrderNo(), "status", order.getStatus(), "provider", "mock", "mockEnabled", mockEnabled));
    }

    @PostMapping("/orders/{orderNo}/mock-pay")
    @Transactional
    public ApiResponse<Map<String, Object>> mockPay(@PathVariable String orderNo) {
        if (!mockEnabled) throw new BusinessException(403, org.springframework.http.HttpStatus.FORBIDDEN, "模拟支付仅在开发环境开放");
        PaymentOrder order = orders.findByOrderNoAndUserId(orderNo, userId()).orElseThrow(() -> BusinessException.notFound("订单不存在"));
        UserProfile profile = profiles.findForUpdateByUserId(order.getUserId()).orElseThrow(() -> BusinessException.notFound("用户资料不存在"));
        if ("PAID".equals(order.getStatus())) {
            Map<String, Object> result = new LinkedHashMap<>();
            result.put("orderNo", orderNo); result.put("status", "PAID");
            result.put("subscriptionExpiresAt", profile.getSubscriptionExpiresAt());
            return ApiResponse.success(result);
        }
        if (!"PENDING".equals(order.getStatus())) throw BusinessException.badRequest("订单状态不可支付");
        Plan plan = Optional.ofNullable(PLANS.get(order.getPlanCode())).orElseThrow(() -> BusinessException.badRequest("套餐不存在"));
        order.setStatus("PAID"); order.setPaidAt(LocalDateTime.now()); orders.save(order);
        LocalDateTime from = profile.getSubscriptionExpiresAt() != null && profile.getSubscriptionExpiresAt().isAfter(LocalDateTime.now())
                ? profile.getSubscriptionExpiresAt() : LocalDateTime.now();
        profile.setSubscriptionType("premium"); profile.setSubscriptionExpiresAt(from.plusDays(plan.days())); profiles.save(profile);
        return ApiResponse.success(Map.of("orderNo", orderNo, "status", "PAID", "subscriptionExpiresAt", profile.getSubscriptionExpiresAt()));
    }

    private Long userId() { Long id = AuthController.currentUserId(); if (id == null) throw BusinessException.unauthorized("未登录或登录已过期"); return id; }
    public record Plan(String code, String name, int amountFen, int days) {}
    public record CreateOrderRequest(String planCode) {}
}
