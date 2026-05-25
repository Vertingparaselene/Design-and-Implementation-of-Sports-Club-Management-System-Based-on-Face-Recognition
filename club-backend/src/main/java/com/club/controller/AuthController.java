package com.club.controller;

import com.club.common.Result;
import com.club.dto.LoginDto;
import com.club.dto.RegisterDto;
import com.club.repository.SysUserRepository;
import com.club.service.SysUserService;
import jakarta.annotation.security.PermitAll;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final SysUserService sysUserService;
    private final SysUserRepository sysUserRepository;

    @PermitAll
    @PostMapping("/login")
    public Result<?> login(@RequestBody LoginDto dto) {
        return sysUserService.login(dto);
    }

    @PermitAll
    @PostMapping("/register")
    public Result<?> register(@RequestBody RegisterDto dto) {
        return sysUserService.register(dto);
    }

    @GetMapping("/info")
    public Result<?> getInfo() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated()) {
            return Result.unauthorized("Not authenticated");
        }
        String username = auth.getName();
        return sysUserRepository.findByUsername(username)
                .map(user -> {
                    var data = new java.util.HashMap<String, Object>();
                    data.put("id", user.getId());
                    data.put("username", user.getUsername());
                    data.put("realName", user.getRealName());
                    data.put("phone", user.getPhone());
                    data.put("email", user.getEmail());
                    data.put("role", user.getRole());
                    data.put("avatarUrl", user.getAvatarUrl());
                    return Result.success(data);
                })
                .orElseGet(() -> Result.notFound("User not found"));
    }
}
