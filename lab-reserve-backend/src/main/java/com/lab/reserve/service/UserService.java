package com.lab.reserve.service;

import com.lab.reserve.common.PageResult;
import com.lab.reserve.dto.UserRequest;
import com.lab.reserve.dto.UserVO;
import com.lab.reserve.entity.Role;
import com.lab.reserve.entity.User;
import com.lab.reserve.entity.UserRole;
import com.lab.reserve.exception.BusinessException;
import com.lab.reserve.repository.RoleRepository;
import com.lab.reserve.repository.UserRepository;
import com.lab.reserve.repository.UserRoleRepository;
import com.lab.reserve.security.PermissionService;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.List;

/**
 * 用户管理服务（增删改查、禁用/启用、分配角色）
 */
@Service
public class UserService {

    private final UserRepository userRepository;
    private final UserRoleRepository userRoleRepository;
    private final RoleRepository roleRepository;
    private final PermissionService permissionService;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository,
                       UserRoleRepository userRoleRepository,
                       RoleRepository roleRepository,
                       PermissionService permissionService,
                       PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.userRoleRepository = userRoleRepository;
        this.roleRepository = roleRepository;
        this.permissionService = permissionService;
        this.passwordEncoder = passwordEncoder;
    }

    public PageResult<UserVO> page(int page, int size, String keyword) {
        Specification<User> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (StringUtils.hasText(keyword)) {
                String like = "%" + keyword + "%";
                predicates.add(cb.or(
                        cb.like(root.get("username"), like),
                        cb.like(root.get("nickname"), like)
                ));
            }
            return cb.and(predicates.toArray(new Predicate[0]));
        };
        Page<User> result = userRepository.findAll(spec,
                PageRequest.of(page - 1, size, Sort.by(Sort.Direction.DESC, "id")));
        List<UserVO> list = result.getContent().stream().map(this::toVO).toList();
        return new PageResult<>(result.getTotalElements(), list, page, size);
    }

    public UserVO getById(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new BusinessException("用户不存在"));
        return toVO(user);
    }

    @Transactional
    public UserVO create(UserRequest request) {
        if (userRepository.existsByUsername(request.getUsername())) {
            throw new BusinessException("用户名已存在");
        }
        User user = new User();
        user.setUsername(request.getUsername());
        if (StringUtils.hasText(request.getPassword())) {
            user.setPassword(passwordEncoder.encode(request.getPassword()));
        } else {
            user.setPassword(passwordEncoder.encode("123456"));
        }
        user.setNickname(request.getNickname());
        user.setEmail(request.getEmail());
        user.setPhone(request.getPhone());
        user.setEnabled(request.getEnabled() == null ? true : request.getEnabled());
        userRepository.save(user);

        assignRoles(user.getId(), request.getRoleIds());
        return toVO(user);
    }

    @Transactional
    public UserVO update(Long id, UserRequest request) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new BusinessException("用户不存在"));
        user.setNickname(request.getNickname());
        user.setEmail(request.getEmail());
        user.setPhone(request.getPhone());
        if (request.getEnabled() != null) {
            user.setEnabled(request.getEnabled());
        }
        if (StringUtils.hasText(request.getPassword())) {
            user.setPassword(passwordEncoder.encode(request.getPassword()));
        }
        userRepository.save(user);

        if (request.getRoleIds() != null) {
            userRoleRepository.deleteByUserId(id);
            assignRoles(id, request.getRoleIds());
        }
        return toVO(user);
    }

    @Transactional
    public void delete(Long id) {
        if (!userRepository.existsById(id)) {
            throw new BusinessException("用户不存在");
        }
        userRoleRepository.deleteByUserId(id);
        userRepository.deleteById(id);
    }

    @Transactional
    public void toggleEnabled(Long id, boolean enabled) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new BusinessException("用户不存在"));
        user.setEnabled(enabled);
        userRepository.save(user);
    }

    private void assignRoles(Long userId, List<Long> roleIds) {
        if (roleIds == null || roleIds.isEmpty()) {
            return;
        }
        for (Long roleId : roleIds) {
            if (!roleRepository.existsById(roleId)) {
                continue;
            }
            UserRole ur = new UserRole();
            ur.setUserId(userId);
            ur.setRoleId(roleId);
            userRoleRepository.save(ur);
        }
    }

    private UserVO toVO(User user) {
        UserVO vo = new UserVO();
        vo.setId(user.getId());
        vo.setUsername(user.getUsername());
        vo.setNickname(user.getNickname());
        vo.setEmail(user.getEmail());
        vo.setPhone(user.getPhone());
        vo.setEnabled(user.getEnabled());
        vo.setRoleCodes(permissionService.loadRolesByUserId(user.getId()).stream()
                .map(Role::getRoleCode).toList());
        return vo;
    }
}
