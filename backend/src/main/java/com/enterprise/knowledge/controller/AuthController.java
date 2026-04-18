package com.enterprise.knowledge.controller;

import com.enterprise.knowledge.annotation.RateLimiter;
import com.enterprise.knowledge.dto.LoginRequest;
import com.enterprise.knowledge.dto.RegisterRequest;
import com.enterprise.knowledge.service.UserService;
import com.enterprise.knowledge.vo.UserVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * 认证控制器
 */
@Tag(name = "认证管理", description = "用户注册、登录接口")
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@CrossOrigin(originPatterns = "*")
public class AuthController {

    private final UserService userService;

    /**
     * 用户注册
     * 限制：每分钟10次
     */
    @RateLimiter(key = "auth:register:", window = 60, maxRequests = 10, message = "注册请求过于频繁，请稍后再试")
    @Operation(summary = "用户注册", description = "注册新用户，返回JWT Token")
    @PostMapping("/register")
    public ResponseEntity<ApiResponse<UserVO>> register(@Valid @RequestBody RegisterRequest request) {
        UserVO userVO = userService.register(request);
        return ResponseEntity.ok(ApiResponse.success("注册成功", userVO));
    }

    /**
     * 用户登录
     * 限制：每分钟5次（防止暴力破解）
     */
    @RateLimiter(key = "auth:login:", window = 60, maxRequests = 5, message = "登录尝试过于频繁，请稍后再试")
    @Operation(summary = "用户登录", description = "用户名密码登录，返回JWT Token")
    @PostMapping("/login")
    public ResponseEntity<ApiResponse<UserVO>> login(@Valid @RequestBody LoginRequest request) {
        UserVO userVO = userService.login(request);
        return ResponseEntity.ok(ApiResponse.success("登录成功", userVO));
    }

    /**
     * 退出登录
     */
    @Operation(summary = "退出登录", description = "清除本地会话（JWT无状态认证，后端无需处理）")
    @PostMapping("/logout")
    public ResponseEntity<ApiResponse<Void>> logout() {
        return ResponseEntity.ok(ApiResponse.success("退出成功", null));
    }
}
