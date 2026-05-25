package com.club.service.impl;

import com.club.common.Result;
import com.club.dto.LoginDto;
import com.club.dto.RegisterDto;
import com.club.entity.SysUser;
import com.club.repository.SysUserRepository;
import com.club.security.JwtUtils;
import com.club.service.SysUserService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class SysUserServiceImpl implements SysUserService {

    private final SysUserRepository sysUserRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtils jwtUtils;

    @Override
    public Result<?> login(LoginDto dto) {
        Optional<SysUser> userOpt = sysUserRepository.findByUsername(dto.getUsername());
        if (userOpt.isEmpty()) {
            return Result.error(401, "Incorrect username or password");
        }
        SysUser user = userOpt.get();
        if (!passwordEncoder.matches(dto.getPassword(), user.getPassword())) {
            return Result.error(401, "Incorrect username or password");
        }
        if (user.getStatus() == 0) {
            return Result.error(403, "Account has been disabled");
        }
        String token = jwtUtils.generateToken(user.getId(), user.getUsername(), user.getRole());

        Map<String, Object> userInfo = new HashMap<>();
        userInfo.put("id", user.getId());
        userInfo.put("username", user.getUsername());
        userInfo.put("realName", user.getRealName());
        userInfo.put("phone", user.getPhone());
        userInfo.put("email", user.getEmail());
        userInfo.put("role", user.getRole());
        userInfo.put("avatarUrl", user.getAvatarUrl());

        Map<String, Object> result = new HashMap<>();
        result.put("token", token);
        result.put("user", userInfo);

        return Result.success(result);
    }

    @Override
    public Result<?> register(RegisterDto dto) {
        if (sysUserRepository.existsByUsername(dto.getUsername())) {
            return Result.error("Username already exists");
        }
        SysUser user = new SysUser();
        user.setUsername(dto.getUsername());
        user.setPassword(passwordEncoder.encode(dto.getPassword()));
        user.setRealName(dto.getRealName());
        user.setPhone(dto.getPhone());
        user.setEmail(dto.getEmail());
        user.setRole("USER");
        user.setStatus(1);
        sysUserRepository.save(user);

        Map<String, Object> data = new HashMap<>();
        data.put("id", user.getId());
        data.put("username", user.getUsername());
        return Result.success(data);
    }

    @Override
    public Result<?> getUserInfo(Long userId) {
        Optional<SysUser> userOpt = sysUserRepository.findById(userId);
        if (userOpt.isEmpty()) {
            return Result.notFound("User not found");
        }
        SysUser user = userOpt.get();

        Map<String, Object> userInfo = new HashMap<>();
        userInfo.put("id", user.getId());
        userInfo.put("username", user.getUsername());
        userInfo.put("realName", user.getRealName());
        userInfo.put("phone", user.getPhone());
        userInfo.put("email", user.getEmail());
        userInfo.put("role", user.getRole());
        userInfo.put("avatarUrl", user.getAvatarUrl());

        return Result.success(userInfo);
    }
}
