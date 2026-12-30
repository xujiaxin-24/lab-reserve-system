package com.lab.reserve.controller;

import com.lab.reserve.common.ApiResponse;
import com.lab.reserve.dto.LoginRequest;
import com.lab.reserve.dto.LoginResponse;
import com.lab.reserve.dto.RegisterRequest;
import com.lab.reserve.entity.Permission;
import com.lab.reserve.entity.Role;
import com.lab.reserve.security.CurrentUser;
import com.lab.reserve.security.PermissionService;
import com.lab.reserve.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;
    private final PermissionService permissionService;
    private final CurrentUser currentUser;

    public AuthController(AuthService authService,
                          PermissionService permissionService,
                          CurrentUser currentUser) {
        this.authService = authService;
        this.permissionService = permissionService;
        this.currentUser = currentUser;
    }

    @PostMapping("/login")
    public ApiResponse<LoginResponse> login(@Valid @RequestBody LoginRequest request) {
        return ApiResponse.success("登录成功", authService.login(request));
    }

    @PostMapping("/register")
    public ApiResponse<Void> register(@Valid @RequestBody RegisterRequest request) {
        authService.register(request);
        return ApiResponse.success();
    }

    /**
     * 当前用户信息 + 角色 + 权限列表（供前端使用）
     */
    @GetMapping("/me")
    public ApiResponse<Map<String, Object>> me() {
        Long userId = currentUser.id();
        List<Role> roles = permissionService.loadRolesByUserId(userId);
        List<Permission> perms = permissionService.loadPermissionsByUserId(userId);
        Map<String, Object> data = new HashMap<>();
        data.put("username", currentUser.username());
        data.put("roles", roles.stream().map(Role::getRoleCode).toList());
        data.put("permissions", perms.stream().map(Permission::getPermCode).toList());
        return ApiResponse.success(data);
    }
}
