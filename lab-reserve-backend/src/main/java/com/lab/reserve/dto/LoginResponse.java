package com.lab.reserve.dto;

import lombok.Data;

import java.util.List;

/**
 * 登录成功返回
 */
@Data
public class LoginResponse {
    private String token;
    private Long userId;
    private String username;
    private String nickname;
    private List<String> roles;
    private List<String> permissions;
}
