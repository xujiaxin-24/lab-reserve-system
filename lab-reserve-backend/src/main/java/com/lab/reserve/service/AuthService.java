package com.lab.reserve.service;

import com.lab.reserve.dto.LoginRequest;
import com.lab.reserve.dto.LoginResponse;
import com.lab.reserve.dto.RegisterRequest;
import com.lab.reserve.entity.Role;
import com.lab.reserve.entity.User;
import com.lab.reserve.entity.UserRole;
import com.lab.reserve.exception.BusinessException;
import com.lab.reserve.repository.RoleRepository;
import com.lab.reserve.repository.UserRepository;
import com.lab.reserve.repository.UserRoleRepository;
import com.lab.reserve.security.JwtUtil;
import com.lab.reserve.security.PermissionService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 认证与注册服务
 */
@Service
public class AuthService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final UserRoleRepository userRoleRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    private final PermissionService permissionService;

    public AuthService(UserRepository userRepository,
                       RoleRepository roleRepository,
                       UserRoleRepository userRoleRepository,
                       PasswordEncoder passwordEncoder,
                       JwtUtil jwtUtil,
                       PermissionService permissionService) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.userRoleRepository = userRoleRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtil = jwtUtil;
        this.permissionService = permissionService;
    }

    /**
     * 登录：校验用户名密码（统一错误提示，不泄露"用户不存在/密码错误"）
     */
    public LoginResponse login(LoginRequest request) {
        User user = userRepository.findByUsername(request.getUsername())
                .orElseThrow(() -> new BusinessException(401, "用户名或密码错误"));

        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new BusinessException(401, "用户名或密码错误");
        }
        if (!Boolean.TRUE.equals(user.getEnabled())) {
            throw new BusinessException(403, "账号已被禁用");
        }

        String token = jwtUtil.generateToken(user.getUsername(), user.getId());

        LoginResponse resp = new LoginResponse();
        resp.setToken(token);
        resp.setUserId(user.getId());
        resp.setUsername(user.getUsername());
        resp.setNickname(user.getNickname());
        resp.setRoles(permissionService.loadRolesByUserId(user.getId()).stream()
                .map(Role::getRoleCode).toList());
        resp.setPermissions(permissionService.loadPermissionsByUserId(user.getId()).stream()
                .map(p -> p.getPermCode()).toList());
        return resp;
    }

    /**
     * 注册：用户名唯一性校验 + 密码强度校验（由 DTO 注解完成）+ 默认分配最低权限角色（ROLE_STUDENT）
     */
    @Transactional
    public void register(RegisterRequest request) {
        if (userRepository.existsByUsername(request.getUsername())) {
            throw new BusinessException("用户名已存在");
        }

        User user = new User();
        user.setUsername(request.getUsername());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setNickname(request.getNickname());
        user.setEmail(request.getEmail());
        user.setPhone(request.getPhone());
        user.setEnabled(true);
        userRepository.save(user);

        // 默认分配最低权限角色
        Role studentRole = roleRepository.findByRoleCode("ROLE_STUDENT")
                .orElseThrow(() -> new BusinessException("系统角色未初始化"));
        UserRole userRole = new UserRole();
        userRole.setUserId(user.getId());
        userRole.setRoleId(studentRole.getId());
        userRoleRepository.save(userRole);
    }

    public User getByUsername(String username) {
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new BusinessException("用户不存在"));
    }
}
