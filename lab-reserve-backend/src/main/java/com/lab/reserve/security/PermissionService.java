package com.lab.reserve.security;

import com.lab.reserve.entity.Role;
import com.lab.reserve.entity.Permission;
import com.lab.reserve.repository.*;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * 权限查询服务：根据用户ID加载其角色编码与接口级权限编码。
 * 每次都实时查库，保证管理员修改角色权限后重新登录/刷新即生效。
 */
@Service
public class PermissionService {

    private final UserRoleRepository userRoleRepository;
    private final RolePermissionRepository rolePermissionRepository;
    private final RoleRepository roleRepository;
    private final PermissionRepository permissionRepository;

    public PermissionService(UserRoleRepository userRoleRepository,
                             RolePermissionRepository rolePermissionRepository,
                             RoleRepository roleRepository,
                             PermissionRepository permissionRepository) {
        this.userRoleRepository = userRoleRepository;
        this.rolePermissionRepository = rolePermissionRepository;
        this.roleRepository = roleRepository;
        this.permissionRepository = permissionRepository;
    }

    /** 返回该用户的授权标识列表：ROLE_xxx 角色编码 + xxx:yyy 权限编码 */
    public List<String> loadAuthoritiesByUserId(Long userId) {
        List<String> result = new ArrayList<>();

        List<Long> roleIds = userRoleRepository.findByUserId(userId).stream()
                .map(ur -> ur.getRoleId()).toList();

        for (Long roleId : roleIds) {
            roleRepository.findById(roleId).ifPresent(role -> {
                result.add(role.getRoleCode());
                // 该角色的接口级权限
                List<Long> permIds = rolePermissionRepository.findByRoleId(roleId).stream()
                        .map(rp -> rp.getPermissionId()).toList();
                for (Long permId : permIds) {
                    permissionRepository.findById(permId).ifPresent(p ->
                            result.add(p.getPermCode()));
                }
            });
        }
        return result;
    }

    /** 查询用户拥有的角色列表 */
    public List<Role> loadRolesByUserId(Long userId) {
        List<Long> roleIds = userRoleRepository.findByUserId(userId).stream()
                .map(ur -> ur.getRoleId()).toList();
        return roleRepository.findAll().stream()
                .filter(r -> roleIds.contains(r.getId()))
                .toList();
    }

    /** 查询用户拥有的权限列表 */
    public List<Permission> loadPermissionsByUserId(Long userId) {
        List<Long> roleIds = userRoleRepository.findByUserId(userId).stream()
                .map(ur -> ur.getRoleId()).toList();
        List<Long> permIds = new ArrayList<>();
        for (Long roleId : roleIds) {
            rolePermissionRepository.findByRoleId(roleId).stream()
                    .map(rp -> rp.getPermissionId())
                    .forEach(permIds::add);
        }
        List<Long> distinct = permIds.stream().distinct().toList();
        return permissionRepository.findAll().stream()
                .filter(p -> distinct.contains(p.getId()))
                .toList();
    }
}
