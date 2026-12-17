package com.cityhospital.hospital.repository;

import com.cityhospital.hospital.model.ActivityLog;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ActivityLogRepository extends JpaRepository<ActivityLog, Long> {

    // One user's history, newest first
    List<ActivityLog> findByUserIdOrderByIdDesc(Long userId);

    // Everyone's history (admin), newest first
    List<ActivityLog> findAllByOrderByIdDesc();
}
