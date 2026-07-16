package com.resumeanalyzer.service;

import com.resumeanalyzer.dto.ActivityLogDto;

import java.util.List;

public interface ActivityLogService {

    void logActivity(String userId, String userEmail, String action,
                     String entityType, String entityId, String details, String ipAddress);

    List<ActivityLogDto> getActivityForUser(String userId);
}
