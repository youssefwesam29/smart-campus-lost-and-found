package com.campus.campuslostfound.repository;

import com.campus.campuslostfound.model.ActivityLog;
import com.campus.campuslostfound.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ActivityLogRepository extends JpaRepository<ActivityLog, Long> {
    List<ActivityLog> findByUser(User user);
}