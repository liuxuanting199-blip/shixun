package com.lexical.spark.controller;

import com.lexical.spark.entity.PaymentOrder;
import com.lexical.spark.entity.User;
import com.lexical.spark.entity.UserProfile;
import com.lexical.spark.entity.AuditLog;
import com.lexical.spark.exception.BusinessException;
import com.lexical.spark.repository.PaymentOrderRepository;
import com.lexical.spark.repository.AuditLogRepository;
import com.lexical.spark.repository.UserProfileRepository;
import com.lexical.spark.repository.UserRepository;
import com.lexical.spark.security.AuthPrincipal;
import com.lexical.spark.util.ApiResponse;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.core.Authentication;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/** Administrative membership and mock-payment operations. Real payment settlement remains provider-owned. */
@RestController
@RequestMapping("/api/v1/admin/memberships")
public class AdminMembershipController {
    private final UserRepository users;
    private final UserProfileRepository profiles;
    private final PaymentOrderRepository orders;
    private final AuditLogRepository auditLogs;

    public AdminMembershipController(UserRepository users, UserProfileRepository profiles, PaymentOrderRepository orders,
                                     AuditLogRepository auditLogs) {
        this.users = users;
        this.profiles = profiles;
        this.orders = orders;
        this.auditLogs = auditLogs;
    }

    @GetMapping("/overview")
    public ApiResponse<Map<String, Object>> overview() {
        List<UserProfile> allProfiles = profiles.findAll();
        LocalDateTime now = LocalDateTime.now();
        long activeMembers = allProfiles.stream().filter(this::isPremiumActive).count();
        long expiredMembers = allProfiles.stream().filter(profile -> "premium".equalsIgnoreCase(profile.getSubscriptionType()))
                .filter(profile -> profile.getSubscriptionExpiresAt() != null && !profile.getSubscriptionExpiresAt().isAfter(now)).count();
        List<PaymentOrder> allOrders = orders.findAll();
        long paidOrders = allOrders.stream().filter(order -> "PAID".equalsIgnoreCase(order.getStatus())).count();
        long pendingOrders = allOrders.stream().filter(order -> "PENDING".equalsIgnoreCase(order.getStatus())).count();
        long revenueFen = allOrders.stream().filter(order -> "PAID".equalsIgnoreCase(order.getStatus()))
                .map(PaymentOrder::getAmountFen).filter(Objects::nonNull).mapToLong(Integer::longValue).sum();

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("activeMembers", activeMembers);
        result.put("expiredMembers", expiredMembers);
        result.put("paidOrders", paidOrders);
        result.put("pendingOrders", pendingOrders);
        result.put("revenueFen", revenueFen);
        result.put("mockPaymentOnly", true);
        return ApiResponse.success(result);
    }

    @GetMapping("/users")
    public ApiResponse<Map<String, Object>> members(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int pageSize,
            @RequestParam(required = false) String keyword) {
        int safeSize = Math.max(1, Math.min(pageSize, 100));
        Pageable pageable = PageRequest.of(Math.max(0, page - 1), safeSize, Sort.by(Sort.Direction.DESC, "id"));
        Page<User> resultPage = keyword == null || keyword.isBlank()
                ? users.findAll(pageable)
                : users.findByUsernameContainingIgnoreCaseOrEmailContainingIgnoreCase(keyword.trim(), keyword.trim(), pageable);
        Map<Long, UserProfile> profileMap = profiles.findByUserIdIn(resultPage.getContent().stream().map(User::getId).toList())
                .stream().collect(Collectors.toMap(UserProfile::getUserId, profile -> profile));
        List<Map<String, Object>> list = resultPage.getContent().stream()
                .map(user -> memberView(user, profileMap.get(user.getId()))).toList();
        return ApiResponse.success(pageResult(list, resultPage));
    }

    @GetMapping("/orders")
    public ApiResponse<Map<String, Object>> orders(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int pageSize,
            @RequestParam(defaultValue = "all") String status) {
        int safeSize = Math.max(1, Math.min(pageSize, 100));
        Pageable pageable = PageRequest.of(Math.max(0, page - 1), safeSize, Sort.by(Sort.Direction.DESC, "createdAt"));
        Page<PaymentOrder> resultPage = "all".equalsIgnoreCase(status)
                ? orders.findAll(pageable) : orders.findByStatusOrderByCreatedAtDesc(status.toUpperCase(Locale.ROOT), pageable);
        Map<Long, User> userMap = users.findAllById(resultPage.getContent().stream().map(PaymentOrder::getUserId).toList())
                .stream().collect(Collectors.toMap(User::getId, user -> user));
        List<Map<String, Object>> list = resultPage.getContent().stream().map(order -> {
            User user = userMap.get(order.getUserId());
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("id", order.getId()); item.put("orderNo", order.getOrderNo()); item.put("userId", order.getUserId());
            item.put("username", user == null ? "用户 #" + order.getUserId() : user.getUsername());
            item.put("email", user == null ? "" : user.getEmail()); item.put("planCode", order.getPlanCode());
            item.put("amountFen", order.getAmountFen()); item.put("status", order.getStatus()); item.put("provider", order.getProvider());
            item.put("paidAt", order.getPaidAt()); item.put("createdAt", order.getCreatedAt());
            return item;
        }).toList();
        return ApiResponse.success(pageResult(list, resultPage));
    }

    @PatchMapping("/users/{userId}")
    @Transactional
    public ApiResponse<Map<String, Object>> updateMembership(@PathVariable Long userId, @RequestBody MembershipRequest request,
                                                             Authentication authentication, HttpServletRequest httpRequest) {
        User user = users.findById(userId).orElseThrow(() -> BusinessException.notFound("用户不存在"));
        UserProfile profile = profiles.findByUserId(userId).orElseGet(() -> {
            UserProfile created = new UserProfile(); created.setUserId(userId); return created;
        });
        String action = request.action() == null ? "" : request.action().trim().toLowerCase(Locale.ROOT);
        if ("grant".equals(action)) {
            int days = request.days() == null ? 30 : request.days();
            if (days < 1 || days > 365) throw BusinessException.badRequest("会员天数需在 1 到 365 天之间");
            LocalDateTime now = LocalDateTime.now();
            LocalDateTime from = profile.getSubscriptionExpiresAt() != null && profile.getSubscriptionExpiresAt().isAfter(now)
                    ? profile.getSubscriptionExpiresAt() : now;
            profile.setSubscriptionType("premium"); profile.setSubscriptionExpiresAt(from.plusDays(days));
            profiles.save(profile);
            PaymentOrder grant = new PaymentOrder();
            grant.setOrderNo("ADMIN" + UUID.randomUUID().toString().replace("-", "").substring(0, 20).toUpperCase(Locale.ROOT));
            grant.setUserId(userId); grant.setPlanCode("admin_grant_" + days + "d"); grant.setAmountFen(0);
            grant.setStatus("PAID"); grant.setProvider("admin"); grant.setPaidAt(now); orders.save(grant);
        } else if ("revoke".equals(action)) {
            profile.setSubscriptionType("free"); profile.setSubscriptionExpiresAt(null); profiles.save(profile);
        } else {
            throw BusinessException.badRequest("不支持的会员操作");
        }
        AuditLog auditLog = new AuditLog();
        if (authentication != null && authentication.getPrincipal() instanceof AuthPrincipal principal) {
            auditLog.setAdminId(principal.getId());
        }
        auditLog.setAction("membership_" + action);
        auditLog.setTargetType("user");
        auditLog.setTargetId(userId);
        auditLog.setDetails("{\"action\":\"" + action + "\",\"days\":"
                + (request.days() == null ? "null" : request.days()) + "}");
        auditLog.setIpAddress(httpRequest.getRemoteAddr());
        auditLog.setUserAgent(httpRequest.getHeader("User-Agent"));
        auditLogs.save(auditLog);
        return ApiResponse.success(memberView(user, profile));
    }

    private Map<String, Object> memberView(User user, UserProfile profile) {
        Optional<PaymentOrder> latestPaid = orders.findTopByUserIdAndStatusOrderByPaidAtDesc(user.getId(), "PAID");
        Map<String, Object> item = new LinkedHashMap<>();
        item.put("id", user.getId()); item.put("username", user.getUsername()); item.put("email", user.getEmail());
        item.put("avatarUrl", user.getAvatarUrl()); item.put("status", user.getStatus());
        item.put("subscriptionType", profile == null || profile.getSubscriptionType() == null ? "free" : profile.getSubscriptionType());
        item.put("subscriptionExpiresAt", profile == null ? null : profile.getSubscriptionExpiresAt());
        item.put("membershipActive", profile != null && isPremiumActive(profile));
        item.put("latestPaidAt", latestPaid.map(PaymentOrder::getPaidAt).orElse(null));
        item.put("latestPlanCode", latestPaid.map(PaymentOrder::getPlanCode).orElse(null));
        return item;
    }

    private boolean isPremiumActive(UserProfile profile) {
        return "premium".equalsIgnoreCase(profile.getSubscriptionType())
                && (profile.getSubscriptionExpiresAt() == null || profile.getSubscriptionExpiresAt().isAfter(LocalDateTime.now()));
    }

    private Map<String, Object> pageResult(List<Map<String, Object>> list, Page<?> page) {
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("list", list); result.put("total", page.getTotalElements()); result.put("page", page.getNumber() + 1);
        result.put("pageSize", page.getSize()); result.put("totalPages", page.getTotalPages());
        return result;
    }

    public record MembershipRequest(String action, Integer days) {}
}
