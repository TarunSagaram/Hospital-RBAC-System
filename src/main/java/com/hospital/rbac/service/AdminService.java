package com.hospital.rbac.service;

import com.hospital.rbac.model.ActivityLog;
import com.hospital.rbac.model.Role;
import com.hospital.rbac.model.User;
import com.hospital.rbac.repository.UserRepository;
import com.hospital.rbac.util.PasswordUtil;
import com.hospital.rbac.util.SessionManager;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * AdminService — business logic for Admin-role operations.
 * All methods enforce ADMIN role via assertAdmin().
 */
@Service
public class AdminService {

    private final UserRepository userRepository;
    private final PasswordUtil passwordUtil;
    private final ActivityLogService activityLogService;
    private final SessionManager sessionManager;

    @Autowired
    public AdminService(UserRepository userRepository,
                        PasswordUtil passwordUtil,
                        ActivityLogService activityLogService,
                        SessionManager sessionManager) {
        this.userRepository = userRepository;
        this.passwordUtil = passwordUtil;
        this.activityLogService = activityLogService;
        this.sessionManager = sessionManager;
    }

    private void assertAdmin() {
        User current = sessionManager.getCurrentUser();
        if (current == null || current.getRole() != Role.ADMIN) {
            throw new SecurityException("Access Denied: Admin role required.");
        }
    }

    @Transactional(readOnly = true)
    public List<User> getAllUsers() {
        assertAdmin();
        return userRepository.findAll();
    }

    @Transactional
    public User createUser(String username, String plainPassword, Role role, String fullName, String email) {
        assertAdmin();
        if (userRepository.existsByUsername(username)) {
            throw new IllegalArgumentException("Username '" + username + "' already exists.");
        }
        User user = User.builder()
                .username(username)
                .password(passwordUtil.hashPassword(plainPassword))
                .role(role)
                .fullName(fullName)
                .email(email)
                .build();
        User saved = userRepository.save(user);
        activityLogService.log(sessionManager.getCurrentUser(), "CREATE_USER",
                "Admin created user: " + username + " with role " + role);
        return saved;
    }

    @Transactional
    public User updateUserRole(Long userId, Role newRole) {
        assertAdmin();
        User current = sessionManager.getCurrentUser();
        
        // Prevent self-demotion from ADMIN role
        if (current.getId().equals(userId) && newRole != Role.ADMIN) {
            throw new SecurityException("Cannot demote yourself from ADMIN role. Please assign another admin first.");
        }
        
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found."));
        Role oldRole = user.getRole();
        user.setRole(newRole);
        User updated = userRepository.save(user);
        activityLogService.log(sessionManager.getCurrentUser(), "UPDATE_ROLE",
                "Role changed for " + user.getUsername() + ": " + oldRole + " → " + newRole);
        return updated;
    }

    @Transactional
    public void deactivateUser(Long userId) {
        assertAdmin();
        User current = sessionManager.getCurrentUser();
        
        // Prevent deactivating themselves
        if (current.getId().equals(userId)) {
            throw new SecurityException("Cannot deactivate your own account. Please have another admin do this.");
        }
        
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found."));
        user.setActive(false);
        userRepository.save(user);
        activityLogService.log(sessionManager.getCurrentUser(), "DEACTIVATE_USER",
                "Admin deactivated user: " + user.getUsername());
    }

    @Transactional
    public void activateUser(Long userId) {
        assertAdmin();
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found."));
        user.setActive(true);
        userRepository.save(user);
        activityLogService.log(sessionManager.getCurrentUser(), "ACTIVATE_USER",
                "Admin activated user: " + user.getUsername());
    }

    @Transactional
    public void deleteUser(Long userId) {
        assertAdmin();
        User current = sessionManager.getCurrentUser();
        
        // Prevent deleting their own account
        if (current.getId().equals(userId)) {
            throw new SecurityException("Cannot delete your own account. Please have another admin do this.");
        }
        
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found."));
        String uname = user.getUsername();
        
        // Delete all activity logs for this user first to satisfy foreign key constraints
        activityLogService.deleteLogsByUserId(userId);
        
        userRepository.delete(user);
        activityLogService.log(sessionManager.getCurrentUser(), "DELETE_USER",
                "Admin deleted user: " + uname);
    }

    @Transactional(readOnly = true)
    public List<ActivityLog> getAllActivityLogs() {
        assertAdmin();
        return activityLogService.getAllLogs();
    }
}
