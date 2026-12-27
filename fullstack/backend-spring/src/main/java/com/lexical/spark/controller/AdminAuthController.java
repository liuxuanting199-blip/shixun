package com.lexical.spark.controller;

import com.lexical.spark.exception.BusinessException;
import com.lexical.spark.service.AdminAuthService;
import com.lexical.spark.util.ApiResponse;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/admin/auth")
public class AdminAuthController {

    private final AdminAuthService adminAuthService;

    public AdminAuthController(AdminAuthService adminAuthService) {
        this.adminAuthService = adminAuthService;
    }

    @PostMapping("/login")
    public ApiResponse<Map<String, Object>> login(@RequestBody Map<String, String> body) {
        String username = body.get("username");
        String password = body.get("password");
        if (username == null || password == null) {
            throw BusinessException.badRequest("用户名和密码不能为空");
        }
        return ApiResponse.success("登录成功", adminAuthService.login(username, password));
    }
}