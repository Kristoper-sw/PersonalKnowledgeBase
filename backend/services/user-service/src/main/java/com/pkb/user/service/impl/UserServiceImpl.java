package com.pkb.user.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.pkb.common.core.exception.BusinessException;
import com.pkb.common.core.result.ResultCode;
import com.pkb.user.dto.LoginRequest;
import com.pkb.user.dto.LoginResponse;
import com.pkb.user.dto.RegisterRequest;
import com.pkb.user.entity.User;
import com.pkb.user.mapper.UserMapper;
import com.pkb.user.service.UserService;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import org.springframework.beans.factory.annotation.Autowired;
import java.nio.charset.StandardCharsets;
import java.security.Key;
import java.time.LocalDateTime;
import java.util.Date;
import java.util.concurrent.TimeUnit;

/**
 * 用户服务实现类
 */
@Slf4j
@Service
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements UserService {

    @SuppressWarnings("unused")
	@Autowired
    private UserMapper userMapper;

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    @Value("${jwt.secret:personal-knowledge-base-secret-key}")
    private String jwtSecret;

    @Value("${jwt.expiration:86400}")
    private Long jwtExpiration;

    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    @Override
    public LoginResponse login(LoginRequest loginRequest) {
        // 查找用户
        User user = findByUsername(loginRequest.getUsername());
        if (user == null) {
            throw new BusinessException(ResultCode.USER_NOT_FOUND);
        }

        // 检查用户状态
        if (user.getStatus() == 0) {
            throw new BusinessException(ResultCode.USER_ACCOUNT_DISABLED);
        }

        // 验证密码
        if (!verifyPassword(loginRequest.getPassword(), user.getPasswordHash())) {
            throw new BusinessException(ResultCode.USER_PASSWORD_ERROR);
        }

        // 生成令牌
        String token = generateToken(user);

        // 将令牌存储到Redis
        String tokenKey = "user:token:" + user.getId();
        redisTemplate.opsForValue().set(tokenKey, token, jwtExpiration, TimeUnit.SECONDS);

        // 更新最后登录时间
        user.setUpdateTime(LocalDateTime.now());
        updateById(user);

        log.info("用户登录成功: {}", user.getUsername());

        return new LoginResponse(token, jwtExpiration, user);
    }

    @Override
    public User register(RegisterRequest registerRequest) {
        // 检查用户名是否已存在
        if (findByUsername(registerRequest.getUsername()) != null) {
            throw new BusinessException(ResultCode.USER_ALREADY_EXISTS);
        }

        // 检查邮箱是否已存在
        if (findByEmail(registerRequest.getEmail()) != null) {
            throw new BusinessException(ResultCode.USER_ALREADY_EXISTS);
        }

        // 验证确认密码
        if (!registerRequest.getPassword().equals(registerRequest.getConfirmPassword())) {
            throw new BusinessException(ResultCode.VALIDATE_FAILED, "两次输入密码不一致");
        }

        // 创建用户
        User user = new User();
        user.setUsername(registerRequest.getUsername());
        user.setEmail(registerRequest.getEmail());
        user.setPasswordHash(encodePassword(registerRequest.getPassword()));
        user.setNickname(StringUtils.hasText(registerRequest.getNickname()) 
            ? registerRequest.getNickname() 
            : registerRequest.getUsername());
        user.setRole("USER");
        user.setStatus(1);

        // 保存用户
        save(user);

        log.info("用户注册成功: {}", user.getUsername());

        return user;
    }

    @Override
    public User findByUsername(String username) {
        LambdaQueryWrapper<User> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(User::getUsername, username);
        return getOne(queryWrapper);
    }

    @Override
    public User findByEmail(String email) {
        LambdaQueryWrapper<User> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(User::getEmail, email);
        return getOne(queryWrapper);
    }

    @Override
    public boolean verifyPassword(String rawPassword, String encodedPassword) {
        return passwordEncoder.matches(rawPassword, encodedPassword);
    }

    @Override
    public String encodePassword(String rawPassword) {
        return passwordEncoder.encode(rawPassword);
    }

    @Override
    public String generateToken(User user) {
        Date now = new Date();
        Date expiryDate = new Date(now.getTime() + jwtExpiration * 1000);

        return Jwts.builder()
                .setSubject(user.getUsername())
                .claim("userId", user.getId())
                .claim("role", user.getRole())
                .setIssuedAt(now)
                .setExpiration(expiryDate)
                .signWith(getSigningKey(), SignatureAlgorithm.HS512)
                .compact();
    }

    @Override
    public User validateToken(String token) {
        try {
            Claims claims = Jwts.parserBuilder()
                    .setSigningKey(getSigningKey())
                    .build()
                    .parseClaimsJws(token)
                    .getBody();

            String username = claims.getSubject();
            Long userId = claims.get("userId", Long.class);

            // 检查Redis中的令牌
            String tokenKey = "user:token:" + userId;
            String redisToken = (String) redisTemplate.opsForValue().get(tokenKey);
            if (!token.equals(redisToken)) {
                throw new BusinessException(ResultCode.UNAUTHORIZED, "令牌已失效");
            }

            return findByUsername(username);
        } catch (Exception e) {
            log.error("令牌验证失败: {}", e.getMessage());
            throw new BusinessException(ResultCode.UNAUTHORIZED, "令牌无效");
        }
    }

    @Override
    public String refreshToken(String token) {
        User user = validateToken(token);
        String newToken = generateToken(user);

        // 更新Redis中的令牌
        String tokenKey = "user:token:" + user.getId();
        redisTemplate.opsForValue().set(tokenKey, newToken, jwtExpiration, TimeUnit.SECONDS);

        return newToken;
    }

    @Override
    public void logout(String token) {
        try {
            Claims claims = Jwts.parserBuilder()
                    .setSigningKey(getSigningKey())
                    .build()
                    .parseClaimsJws(token)
                    .getBody();

            Long userId = claims.get("userId", Long.class);
            String tokenKey = "user:token:" + userId;
            redisTemplate.delete(tokenKey);

            log.info("用户登出成功: {}", claims.getSubject());
        } catch (Exception e) {
            log.error("登出失败: {}", e.getMessage());
        }
    }

    private Key getSigningKey() {
        byte[] keyBytes = jwtSecret.getBytes(StandardCharsets.UTF_8);
        return Keys.hmacShaKeyFor(keyBytes);
    }
}
