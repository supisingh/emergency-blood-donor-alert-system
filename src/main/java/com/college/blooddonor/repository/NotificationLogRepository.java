package com.college.blooddonor.repository;

import com.college.blooddonor.model.NotificationLog;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface NotificationLogRepository extends JpaRepository<NotificationLog, Long> {

    // Translates to: SELECT * FROM notification_logs WHERE request_id = ?
    List<NotificationLog> findByRequestId(Long requestId);
}
