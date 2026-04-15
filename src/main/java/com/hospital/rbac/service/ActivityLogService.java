package com.hospital.rbac.service;

import com.hospital.rbac.model.ActivityLog;
import com.hospital.rbac.model.User;
import com.hospital.rbac.repository.ActivityLogRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * ActivityLogService — records all user actions for the admin audit trail.
 */
@Service
public class ActivityLogService {

    private final ActivityLogRepository activityLogRepository;

    @Autowired
    public ActivityLogService(ActivityLogRepository activityLogRepository) {
        this.activityLogRepository = activityLogRepository;
    }

    @Transactional
    public void log(User user, String action, String details) {
        ActivityLog entry = ActivityLog.builder()
                .user(user)
                .action(action)
                .details(details)
                .build();
        activityLogRepository.save(entry);
    }

    @Transactional(readOnly = true)
    public List<ActivityLog> getAllLogs() {
        return activityLogRepository.findAllByOrderByTimestampDesc();
    }

    @Transactional(readOnly = true)
    public List<ActivityLog> getLogsByUser(User user) {
        return activityLogRepository.findByUserOrderByTimestampDesc(user);
    }

    /**
     * Delete all activity logs for a specific user.
     * This should be called before deleting a user to avoid foreign key constraint violations.
     */
    @Transactional
    public void deleteLogsByUserId(Long userId) {
        activityLogRepository.deleteByUserId(userId);
    }
}
