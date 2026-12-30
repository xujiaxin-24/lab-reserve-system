package com.lab.reserve.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.util.List;

@Data
public class RoleRequest {
    @NotBlank(message = "角色名不能为空")
    private String roleName;

    @NotBlank(message = "角色编码不能为空")
    private String roleCode;

    private String description;

    /** 分配的权限ID列表 */
    private List<Long> permissionIds;
}
