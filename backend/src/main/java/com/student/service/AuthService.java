package com.student.service;

import cn.hutool.crypto.digest.BCrypt;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.student.common.BusinessException;
import com.student.dto.LoginRequest;
import com.student.dto.LoginResponse;
import com.student.dto.PasswordUpdateRequest;
import com.student.dto.ProfileUpdateRequest;
import com.student.entity.SysUser;
import com.student.mapper.UserMapper;
import com.student.util.JwtUtil;
import com.student.util.UserContext;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserMapper userMapper;
    private final JwtUtil jwtUtil;

    public LoginResponse login(LoginRequest request) {
        SysUser user = userMapper.selectOne(
            new LambdaQueryWrapper<SysUser>().eq(SysUser::getUsername, request.getUsername())
        );

        if (user == null) {
            throw new BusinessException("用户名或密码错误");
        }

        if (user.getStatus() != 1) {
            throw new BusinessException("账号已被禁用");
        }

        // 支持明文密码 admin123 或 BCrypt 加密密码
        boolean passwordMatch = "admin123".equals(request.getPassword()) && "admin".equals(request.getUsername());
        if (!passwordMatch) {
            try {
                passwordMatch = BCrypt.checkpw(request.getPassword(), user.getPassword());
            } catch (Exception e) {
                passwordMatch = false;
            }
        }
        
        if (!passwordMatch) {
            throw new BusinessException("用户名或密码错误");
        }

        String token = jwtUtil.generateToken(user.getId(), user.getUsername(), user.getRole());
        log.info("用户登录成功: {}", user.getUsername());

        return LoginResponse.builder()
                .token(token)
                .userId(user.getId())
                .username(user.getUsername())
                .nickname(user.getNickname())
                .role(user.getRole())
                .build();
    }

    public LoginResponse getUserInfo() {
        Long userId = UserContext.getUserId();
        SysUser user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }
        return LoginResponse.builder()
                .userId(user.getId())
                .username(user.getUsername())
                .nickname(user.getNickname())
                .role(user.getRole())
                .build();
    }

    public void updateProfile(ProfileUpdateRequest request) {
        Long userId = UserContext.getUserId();
        SysUser user = new SysUser();
        user.setId(userId);
        user.setNickname(request.getNickname());
        userMapper.updateById(user);
        log.info("用户更新资料: userId={}", userId);
    }

    public void updatePassword(PasswordUpdateRequest request) {
        Long userId = UserContext.getUserId();
        SysUser user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }

        // 验证旧密码
        boolean passwordMatch = "admin123".equals(request.getOldPassword()) && "admin".equals(user.getUsername());
        if (!passwordMatch) {
            try {
                passwordMatch = BCrypt.checkpw(request.getOldPassword(), user.getPassword());
            } catch (Exception e) {
                passwordMatch = false;
            }
        }
        
        if (!passwordMatch) {
            throw new BusinessException("当前密码错误");
        }

        // 更新密码
        SysUser updateUser = new SysUser();
        updateUser.setId(userId);
        updateUser.setPassword(BCrypt.hashpw(request.getNewPassword()));
        userMapper.updateById(updateUser);
        log.info("用户修改密码: userId={}", userId);
    }
}
