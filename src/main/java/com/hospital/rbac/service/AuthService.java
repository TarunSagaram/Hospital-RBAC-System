package com.hospital.rbac.service;

import com.hospital.rbac.model.Role;
import com.hospital.rbac.model.User;
import com.hospital.rbac.repository.UserRepository;
import com.hospital.rbac.util.PasswordUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * AuthService — handles user registration and login with BCrypt password security.
 */
@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordUtil passwordUtil;
    private final ActivityLogService activityLogService;

    @Autowired
    public AuthService(UserRepository userRepository,
                       PasswordUtil passwordUtil,
                       ActivityLogService activityLogService) {
        this.userRepository = userRepository;
        this.passwordUtil = passwordUtil;
        this.activityLogService = activityLogService;
    }

    @Transactional
    public User register(String username, String plainPassword, Role role, String fullName, String email) {
        if (userRepository.existsByUsername(username)) {
            throw new IllegalArgumentException("Username '" + username + "' is already in use.");
        }
        User user = User.builder()
                .username(username)
                .password(passwordUtil.hashPassword(plainPassword))
                .role(role)
                .fullName(fullName)
                .email(email)
                .build();
        User saved = userRepository.save(user);
        activityLogService.log(saved, "REGISTER", "New user registered with role " + role);
        return saved;
    }

    @Transactional(readOnly = true)
    public User login(String username, String plainPassword) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new IllegalArgumentException("Invalid username or password."));

        if (!user.isActive()) {
            throw new IllegalArgumentException("Account is deactivated. Contact admin.");
        }
        if (!passwordUtil.checkPassword(plainPassword, user.getPassword())) {
            throw new IllegalArgumentException("Invalid username or password.");
        }

        activityLogService.log(user, "LOGIN", "User logged in successfully");
        return user;
    }
}
