package com.pkb.user.controller;

import com.pkb.common.core.result.Result;
import com.pkb.user.dto.LoginRequest;
import com.pkb.user.dto.LoginResponse;
import com.pkb.user.dto.RegisterRequest;
import com.pkb.user.entity.User;
import com.pkb.user.service.UserService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import org.springframework.beans.factory.annotation.Autowired;
import javax.servlet.http.HttpServletRequest;

/**
 * 认证控制器
 */
@Slf4j
@RestController
@RequestMapping("/auth")
public class AuthController {

    @Autowired
    private UserService userService;

    /**
     * 用户登录
     */
    @PostMapping("/login")
    public Result<LoginResponse> login(@Validated @RequestBody LoginRequest loginRequest) {
        LoginResponse response = userService.login(loginRequest);
        return Result.success(response);
    }

    /**
     * 用户注册
     */
    @PostMapping("/register")
    public Result<User> register(@Validated @RequestBody RegisterRequest registerRequest) {
        User user = userService.register(registerRequest);
        return Result.success(user);
    }

    /**
     * 用户登出
     */
    @PostMapping("/logout")
    public Result<Void> logout(HttpServletRequest request) {
        String token = extractToken(request);
        if (token != null) {
            userService.logout(token);
        }
        return Result.success();
    }

    /**
     * 刷新令牌
     */
    @PostMapping("/refresh")
    public Result<String> refreshToken(HttpServletRequest request) {
        String token = extractToken(request);
        if (token == null) {
            return Result.failed("令牌不存在");
        }
        String newToken = userService.refreshToken(token);
        return Result.success(newToken);
    }

    /**
     * 获取当前用户信息
     */
    @GetMapping("/me")
    public Result<User> getCurrentUser(HttpServletRequest request) {
        String token = extractToken(request);
        if (token == null) {
            return Result.failed("令牌不存在");
        }
        User user = userService.validateToken(token);
        return Result.success(user);
    }

    /**
     * 从请求中提取令牌
     */
    private String extractToken(HttpServletRequest request) {
        String bearerToken = request.getHeader("Authorization");
        if (bearerToken != null && bearerToken.startsWith("Bearer ")) {
            return bearerToken.substring(7);
        }
        return null;
    }
}
