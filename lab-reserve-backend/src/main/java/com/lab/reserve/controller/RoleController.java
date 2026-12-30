package com.lab.reserve.controller;

import com.lab.reserve.common.ApiResponse;
import com.lab.reserve.dto.RoleRequest;
import com.lab.reserve.entity.Permission;
import com.lab.reserve.entity.Role;
import com.lab.reserve.repository.PermissionRepository;
import com.lab.reserve.service.RoleService;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/roles")
public class RoleController {

    private final RoleService roleService;
    private final PermissionRepository permissionRepository;

    public RoleController(RoleService roleService, PermissionRepository permissionRepository) {
        this.roleService = roleService;
        this.permissionRepository = permissionRepository;
    }

    @GetMapping
    @PreAuthorize("hasAuthority('role:list')")
    public ApiResponse<List<Role>> list() {
        return ApiResponse.success(roleService.list());
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('role:list')")
    public ApiResponse<Role> get(@PathVariable Long id) {
        return ApiResponse.success(roleService.getById(id));
    }

    @GetMapping("/{id}/permissions")
    @PreAuthorize("hasAuthority('role:list')")
    public ApiResponse<List<Permission>> getPermissions(@PathVariable Long id) {
        return ApiResponse.success(roleService.getPermissionsByRole(id));
    }

    @PostMapping
    @PreAuthorize("hasAuthority('role:manage')")
    public ApiResponse<Role> create(@Valid @RequestBody RoleRequest request) {
        return ApiResponse.success(roleService.create(request));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('role:manage')")
    public ApiResponse<Role> update(@PathVariable Long id, @Valid @RequestBody RoleRequest request) {
        return ApiResponse.success(roleService.update(id, request));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('role:manage')")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        roleService.delete(id);
        return ApiResponse.success();
    }

    @GetMapping("/all-permissions")
    @PreAuthorize("hasAuthority('role:list')")
    public ApiResponse<List<Permission>> allPermissions() {
        return ApiResponse.success(permissionRepository.findAll());
    }
}
