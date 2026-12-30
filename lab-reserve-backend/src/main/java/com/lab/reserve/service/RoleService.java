package com.lab.reserve.service;

import com.lab.reserve.dto.RoleRequest;
import com.lab.reserve.entity.Permission;
import com.lab.reserve.entity.Role;
import com.lab.reserve.entity.RolePermission;
import com.lab.reserve.exception.BusinessException;
import com.lab.reserve.repository.PermissionRepository;
import com.lab.reserve.repository.RolePermissionRepository;
import com.lab.reserve.repository.RoleRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

/**
 * 角色管理服务（增删改查、分配权限）
 */
@Service
public class RoleService {

    private final RoleRepository roleRepository;
    private final PermissionRepository permissionRepository;
    private final RolePermissionRepository rolePermissionRepository;

    public RoleService(RoleRepository roleRepository,
                       PermissionRepository permissionRepository,
                       RolePermissionRepository rolePermissionRepository) {
        this.roleRepository = roleRepository;
        this.permissionRepository = permissionRepository;
        this.rolePermissionRepository = rolePermissionRepository;
    }

    public List<Role> list() {
        return roleRepository.findAll();
    }

    public Role getById(Long id) {
        return roleRepository.findById(id)
                .orElseThrow(() -> new BusinessException("角色不存在"));
    }

    public List<Permission> getPermissionsByRole(Long roleId) {
        List<Long> permIds = rolePermissionRepository.findByRoleId(roleId).stream()
                .map(RolePermission::getPermissionId).toList();
        return permissionRepository.findAll().stream()
                .filter(p -> permIds.contains(p.getId()))
                .toList();
    }

    @Transactional
    public Role create(RoleRequest request) {
        if (roleRepository.findByRoleCode(request.getRoleCode()).isPresent()) {
            throw new BusinessException("角色编码已存在");
        }
        Role role = new Role();
        role.setRoleName(request.getRoleName());
        role.setRoleCode(request.getRoleCode());
        role.setDescription(request.getDescription());
        roleRepository.save(role);

        assignPermissions(role.getId(), request.getPermissionIds());
        return role;
    }

    @Transactional
    public Role update(Long id, RoleRequest request) {
        Role role = roleRepository.findById(id)
                .orElseThrow(() -> new BusinessException("角色不存在"));
        role.setRoleName(request.getRoleName());
        role.setDescription(request.getDescription());
        roleRepository.save(role);

        if (request.getPermissionIds() != null) {
            rolePermissionRepository.deleteByRoleId(id);
            rolePermissionRepository.flush();
            assignPermissions(id, request.getPermissionIds());
        }
        return role;
    }

    @Transactional
    public void delete(Long id) {
        if (!roleRepository.existsById(id)) {
            throw new BusinessException("角色不存在");
        }
        rolePermissionRepository.deleteByRoleId(id);
        roleRepository.deleteById(id);
    }

    private void assignPermissions(Long roleId, List<Long> permissionIds) {
        if (permissionIds == null || permissionIds.isEmpty()) {
            return;
        }
        for (Long permId : permissionIds) {
            if (!permissionRepository.existsById(permId)) {
                continue;
            }
            RolePermission rp = new RolePermission();
            rp.setRoleId(roleId);
            rp.setPermissionId(permId);
            rolePermissionRepository.save(rp);
        }
    }
}
