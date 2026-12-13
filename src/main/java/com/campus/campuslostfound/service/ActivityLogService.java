package com.campus.campuslostfound.service;

import com.campus.campuslostfound.model.ActivityLog;
import com.campus.campuslostfound.model.User;
import com.campus.campuslostfound.repository.ActivityLogRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class ActivityLogService {

    @Autowired
    private ActivityLogRepository activityLogRepository;

    public void logActivity(User user, String action, String description) {
        ActivityLog log = new ActivityLog();
        log.setUser(user);
        log.setAction(action);
        log.setDescription(description);
        log.setTimestamp(LocalDateTime.now());
        activityLogRepository.save(log);
    }

    public List<ActivityLog> getLogsByUser(User user) {
        return activityLogRepository.findByUser(user);
    }

    public List<ActivityLog> getAllLogs() {
        return activityLogRepository.findAll();
    }
}