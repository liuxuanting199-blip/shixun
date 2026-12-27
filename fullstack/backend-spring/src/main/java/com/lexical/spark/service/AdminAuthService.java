package com.lexical.spark.service;

import com.lexical.spark.entity.AdminUser;
import com.lexical.spark.exception.BusinessException;
import com.lexical.spark.repository.AdminUserRepository;
import com.lexical.spark.util.JwtUtil;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;

@Service
public class AdminAuthService {

    private final AdminUserRepository repo;
    private final PasswordEncoder encoder;
    private final JwtUtil jwtUtil;

    public AdminAuthService(AdminUserRepository repo, PasswordEncoder encoder, JwtUtil jwtUtil) {
        this.repo = repo;
        this.encoder = encoder;
        this.jwtUtil = jwtUtil;
    }

    public Map<String, Object> login(String username, String password) {
        AdminUser admin = repo.findByUsername(username)
                .orElseThrow(() -> BusinessException.unauthorized("用户名或密码错误"));

        if (admin.getStatus() == null || admin.getStatus() != 1) {
            throw BusinessException.unauthorized("管理员账号当前不可用");
        }

        boolean matched = encoder.matches(password, admin.getPasswordHash());

        if (!matched) {
            throw BusinessException.unauthorized("用户名或密码错误");
        }

        admin.setLastLoginAt(LocalDateTime.now());
        repo.save(admin);

        String token = jwtUtil.generateToken(admin.getId(), "admin", admin.getRole());

        Map<String, Object> result = new HashMap<>();
        result.put("token", token);
        result.put("admin", toSafeMap(admin));
        return result;
    }

    private Map<String, Object> toSafeMap(AdminUser a) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("id", a.getId());
        m.put("username", a.getUsername());
        m.put("email", a.getEmail());
        m.put("displayName", a.getDisplayName());
        m.put("avatarUrl", a.getAvatarUrl());
        m.put("role", a.getRole());
        m.put("status", a.getStatus());
        m.put("lastLoginAt", a.getLastLoginAt());
        m.put("createdAt", a.getCreatedAt());
        m.put("updatedAt", a.getUpdatedAt());
        return m;
    }
}
