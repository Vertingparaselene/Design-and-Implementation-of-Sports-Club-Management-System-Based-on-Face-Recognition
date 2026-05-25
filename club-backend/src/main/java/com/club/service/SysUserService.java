package com.club.service;

import com.club.common.Result;
import com.club.dto.LoginDto;
import com.club.dto.RegisterDto;

public interface SysUserService {
    Result<?> login(LoginDto dto);
    Result<?> register(RegisterDto dto);
    Result<?> getUserInfo(Long userId);
}
