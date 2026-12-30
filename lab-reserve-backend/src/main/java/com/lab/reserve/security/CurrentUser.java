package com.lab.reserve.security;

import com.lab.reserve.entity.User;
import com.lab.reserve.repository.UserRepository;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

/**
 * 当前登录用户工具
 */
@Component
public class CurrentUser {

    private final UserRepository userRepository;

    public CurrentUser(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public String username() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        return auth != null ? auth.getName() : null;
    }

    public User user() {
        String name = username();
        if (name == null) {
            return null;
        }
        return userRepository.findByUsername(name).orElse(null);
    }

    public Long id() {
        User u = user();
        return u != null ? u.getId() : null;
    }
}
