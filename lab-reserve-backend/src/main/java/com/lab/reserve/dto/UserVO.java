package com.lab.reserve.dto;

import lombok.Data;

import java.util.List;

/**
 * 用户 VO：不包含密码字段
 */
@Data
public class UserVO {
    private Long id;
    private String username;
    private String nickname;
    private String email;
    private String phone;
    private Boolean enabled;
    private List<String> roleCodes;
}
