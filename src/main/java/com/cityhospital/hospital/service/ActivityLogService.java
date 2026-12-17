package com.cityhospital.hospital.service;

import com.cityhospital.hospital.model.ActivityLog;
import com.cityhospital.hospital.repository.ActivityLogRepository;
import com.cityhospital.hospital.repository.UserRepository;
import org.springframework.stereotype.Service;

/** Saves a line in the operations history every time a user does something. */
@Service
public class ActivityLogService {

    private final ActivityLogRepository logRepository;
    private final UserRepository userRepository;

    // Constructor injection: Spring creates the repositories and passes them in
    public ActivityLogService(ActivityLogRepository logRepository, UserRepository userRepository) {
        this.logRepository = logRepository;
        this.userRepository = userRepository;
    }

    public void log(Long userId, String action) {
        logRepository.save(new ActivityLog(userRepository.getReferenceById(userId), action));
    }
}
