package com.pkb.user.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.pkb.common.core.result.Result;
import com.pkb.user.entity.User;
import com.pkb.user.service.UserService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import org.springframework.beans.factory.annotation.Autowired;
import javax.servlet.http.HttpServletRequest;
import javax.validation.constraints.NotNull;

/**
 * 用户控制器
 */
@Slf4j
@RestController
@RequestMapping("/user")
public class UserController {

    @Autowired
    private UserService userService;

    /**
     * 获取用户信息
     */
    @GetMapping("/info")
    public Result<User> getUserInfo(HttpServletRequest request) {
        String token = extractToken(request);
        if (token == null) {
            return Result.failed("令牌不存在");
        }
        User user = userService.validateToken(token);
        return Result.success(user);
    }

    /**
     * 更新用户信息
     */
    @PutMapping("/info")
    public Result<User> updateUserInfo(@Validated @RequestBody User user, HttpServletRequest request) {
        String token = extractToken(request);
        if (token == null) {
            return Result.failed("令牌不存在");
        }
        User currentUser = userService.validateToken(token);
        
        // 更新用户信息
        currentUser.setNickname(user.getNickname());
        currentUser.setEmail(user.getEmail());
        currentUser.setPhone(user.getPhone());
        currentUser.setBio(user.getBio());
        currentUser.setAvatar(user.getAvatar());
        
        userService.updateById(currentUser);
        return Result.success(currentUser);
    }

    /**
     * 修改密码
     */
    @PutMapping("/password")
    public Result<Void> changePassword(@RequestParam String oldPassword, 
                                     @RequestParam String newPassword,
                                     HttpServletRequest request) {
        String token = extractToken(request);
        if (token == null) {
            return Result.failed("令牌不存在");
        }
        User currentUser = userService.validateToken(token);
        
        // 验证旧密码
        if (!userService.verifyPassword(oldPassword, currentUser.getPasswordHash())) {
            return Result.failed("原密码错误");
        }
        
        // 更新密码
        currentUser.setPasswordHash(userService.encodePassword(newPassword));
        userService.updateById(currentUser);
        
        return Result.success();
    }

    /**
     * 分页查询用户列表
     */
    @GetMapping("/list")
    public Result<Page<User>> getUserList(@RequestParam(defaultValue = "1") Integer current,
                                        @RequestParam(defaultValue = "10") Integer size,
                                        @RequestParam(required = false) String keyword) {
        Page<User> page = new Page<>(current, size);
        LambdaQueryWrapper<User> queryWrapper = new LambdaQueryWrapper<>();
        
        if (keyword != null && !keyword.trim().isEmpty()) {
            queryWrapper.like(User::getUsername, keyword)
                       .or()
                       .like(User::getNickname, keyword)
                       .or()
                       .like(User::getEmail, keyword);
        }
        
        queryWrapper.orderByDesc(User::getCreateTime);
        Page<User> result = userService.page(page, queryWrapper);
        return Result.success(result);
    }

    /**
     * 根据ID获取用户信息
     */
    @GetMapping("/{id}")
    public Result<User> getUserById(@PathVariable @NotNull Long id) {
        User user = userService.getById(id);
        if (user == null) {
            return Result.failed("用户不存在");
        }
        return Result.success(user);
    }

    /**
     * 删除用户
     */
    @DeleteMapping("/{id}")
    public Result<Void> deleteUser(@PathVariable @NotNull Long id) {
        boolean success = userService.removeById(id);
        if (success) {
            return Result.success();
        } else {
            return Result.failed("删除失败");
        }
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
