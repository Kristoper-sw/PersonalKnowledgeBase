package com.pkb.user.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.pkb.user.dto.LoginRequest;
import com.pkb.user.dto.LoginResponse;
import com.pkb.user.dto.RegisterRequest;
import com.pkb.user.entity.User;

/**
 * 用户服务接口
 */
public interface UserService extends IService<User> {

    /**
     * 用户登录
     *
     * @param loginRequest 登录请求
     * @return 登录响应
     */
    LoginResponse login(LoginRequest loginRequest);

    /**
     * 用户注册
     *
     * @param registerRequest 注册请求
     * @return 用户信息
     */
    User register(RegisterRequest registerRequest);

    /**
     * 根据用户名查找用户
     *
     * @param username 用户名
     * @return 用户信息
     */
    User findByUsername(String username);

    /**
     * 根据邮箱查找用户
     *
     * @param email 邮箱
     * @return 用户信息
     */
    User findByEmail(String email);

    /**
     * 验证密码
     *
     * @param rawPassword 原始密码
     * @param encodedPassword 加密密码
     * @return 是否匹配
     */
    boolean verifyPassword(String rawPassword, String encodedPassword);

    /**
     * 加密密码
     *
     * @param rawPassword 原始密码
     * @return 加密后的密码
     */
    String encodePassword(String rawPassword);

    /**
     * 生成JWT令牌
     *
     * @param user 用户信息
     * @return JWT令牌
     */
    String generateToken(User user);

    /**
     * 验证JWT令牌
     *
     * @param token JWT令牌
     * @return 用户信息
     */
    User validateToken(String token);

    /**
     * 刷新令牌
     *
     * @param token 当前令牌
     * @return 新的令牌
     */
    String refreshToken(String token);

    /**
     * 登出
     *
     * @param token 令牌
     */
    void logout(String token);
}
