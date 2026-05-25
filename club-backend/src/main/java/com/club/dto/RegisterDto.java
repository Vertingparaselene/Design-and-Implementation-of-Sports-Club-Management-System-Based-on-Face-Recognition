package com.club.dto;

import lombok.Data;

@Data
public class RegisterDto {
    private String username;
    private String password;
    private String realName;
    private String phone;
    private String email;
}
