package com.lexical.spark.controller;

import com.lexical.spark.exception.BusinessException;
import com.lexical.spark.security.AuthPrincipal;
import com.lexical.spark.service.AuthService;
import com.lexical.spark.util.ApiResponse;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    /** 简化版注册：只需要 username + password，email 可选。 */
    @PostMapping("/register")
    public ApiResponse<Map<String, Object>> register(@RequestBody Map<String, String> body) {
        String username = body.get("username");
        String email = body.get("email");
        String password = body.get("password");
        if (username == null || username.isBlank()) {
            throw BusinessException.badRequest("用户名不能为空");
        }
        if (password == null || password.isBlank()) {
            throw BusinessException.badRequest("密码不能为空");
        }
        return ApiResponse.success("注册成功", authService.register(username, email, password));
    }

    @PostMapping("/login")
    public ApiResponse<Map<String, Object>> login(@RequestBody Map<String, String> body) {
        String identifier = body.getOrDefault("identifier", body.get("email"));
        String password = body.get("password");
        if (identifier == null || password == null) {
            throw BusinessException.badRequest("账号和密码不能为空");
        }
        return ApiResponse.success("登录成功", authService.login(identifier, password));
    }

    @GetMapping("/me")
    public ApiResponse<Map<String, Object>> me() {
        Long userId = currentUserId();
        if (userId == null) throw BusinessException.unauthorized("未登录");
        return ApiResponse.success(authService.me(userId));
    }

    public static Long currentUserId() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !(auth.getPrincipal() instanceof AuthPrincipal p)) return null;
        return p.getId();
    }
}
