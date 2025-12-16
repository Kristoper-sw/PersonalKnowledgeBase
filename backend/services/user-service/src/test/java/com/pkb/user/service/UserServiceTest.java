package com.pkb.user.service;

import com.pkb.user.dto.LoginRequest;
import com.pkb.user.dto.RegisterRequest;
import com.pkb.user.entity.User;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 用户服务测试
 */
@SpringBootTest
@ActiveProfiles("test")
@Transactional
public class UserServiceTest {

    @Autowired
    private UserService userService;

    @Test
    public void testRegisterUser() {
        // 准备测试数据
        RegisterRequest request = new RegisterRequest();
        request.setUsername("testuser");
        request.setEmail("test@example.com");
        request.setPassword("123456");
        request.setConfirmPassword("123456");
        request.setNickname("测试用户");

        // 执行注册
        User user = userService.register(request);

        // 验证结果
        assertNotNull(user);
        assertEquals("testuser", user.getUsername());
        assertEquals("test@example.com", user.getEmail());
        assertEquals("测试用户", user.getNickname());
        assertEquals("USER", user.getRole());
        assertEquals(1, user.getStatus());
        assertNotNull(user.getPasswordHash());
    }

    @Test
    public void testLoginUser() {
        // 先注册用户
        RegisterRequest registerRequest = new RegisterRequest();
        registerRequest.setUsername("logintest");
        registerRequest.setEmail("logintest@example.com");
        registerRequest.setPassword("123456");
        registerRequest.setConfirmPassword("123456");
        userService.register(registerRequest);

        // 准备登录请求
        LoginRequest loginRequest = new LoginRequest();
        loginRequest.setUsername("logintest");
        loginRequest.setPassword("123456");

        // 执行登录
        var response = userService.login(loginRequest);

        // 验证结果
        assertNotNull(response);
        assertNotNull(response.getToken());
        assertNotNull(response.getUser());
        assertEquals("logintest", response.getUser().getUsername());
    }

    @Test
    public void testFindByUsername() {
        // 先注册用户
        RegisterRequest request = new RegisterRequest();
        request.setUsername("findtest");
        request.setEmail("findtest@example.com");
        request.setPassword("123456");
        request.setConfirmPassword("123456");
        userService.register(request);

        // 查找用户
        User user = userService.findByUsername("findtest");

        // 验证结果
        assertNotNull(user);
        assertEquals("findtest", user.getUsername());
    }

    @Test
    public void testPasswordVerification() {
        String rawPassword = "123456";
        String encodedPassword = userService.encodePassword(rawPassword);

        // 验证密码
        assertTrue(userService.verifyPassword(rawPassword, encodedPassword));
        assertFalse(userService.verifyPassword("wrongpassword", encodedPassword));
    }

    @Test
    public void testTokenGeneration() {
        // 先注册用户
        RegisterRequest request = new RegisterRequest();
        request.setUsername("tokentest");
        request.setEmail("tokentest@example.com");
        request.setPassword("123456");
        request.setConfirmPassword("123456");
        User user = userService.register(request);

        // 生成令牌
        String token = userService.generateToken(user);

        // 验证结果
        assertNotNull(token);
        assertFalse(token.isEmpty());

        // 验证令牌
        User validatedUser = userService.validateToken(token);
        assertNotNull(validatedUser);
        assertEquals(user.getUsername(), validatedUser.getUsername());
    }
}
