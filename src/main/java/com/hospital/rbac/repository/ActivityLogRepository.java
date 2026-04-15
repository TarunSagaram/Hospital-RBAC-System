package com.hospital.rbac.repository;

import com.hospital.rbac.model.ActivityLog;
import com.hospital.rbac.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * ActivityLogRepository — Spring Data JPA repository for ActivityLog entities.
 * Used by Admin to monitor all system actions in chronological order.
 */
@Repository
public interface ActivityLogRepository extends JpaRepository<ActivityLog, Long> {

    List<ActivityLog> findAllByOrderByTimestampDesc();

    List<ActivityLog> findByUserOrderByTimestampDesc(User user);

    List<ActivityLog> findByActionContainingIgnoreCaseOrderByTimestampDesc(String action);
}
