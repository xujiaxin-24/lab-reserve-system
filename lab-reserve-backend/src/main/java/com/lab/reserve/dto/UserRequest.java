package com.lab.reserve.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.util.List;

/**
 * 用户管理请求（增改）
 */
@Data
public class UserRequest {
    @NotBlank(message = "用户名不能为空")
    @Size(min = 3, max = 50, message = "用户名长度需在3-50之间")
    private String username;

    @Size(min = 6, message = "密码长度至少6位")
    private String password;

    private String nickname;
    private String email;
    private String phone;
    private Boolean enabled;

    /** 分配的角色ID列表 */
    private List<Long> roleIds;
}
