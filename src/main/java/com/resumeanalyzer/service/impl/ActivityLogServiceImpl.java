package com.resumeanalyzer.service.impl;

import com.resumeanalyzer.dto.ActivityLogDto;
import com.resumeanalyzer.entity.ActivityLog;
import com.resumeanalyzer.mapper.ActivityLogMapper;
import com.resumeanalyzer.repository.ActivityLogRepository;
import com.resumeanalyzer.service.ActivityLogService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class ActivityLogServiceImpl implements ActivityLogService {

    private final ActivityLogRepository activityLogRepository;
    private final ActivityLogMapper activityLogMapper;

    @Override
    public void logActivity(String userId, String userEmail, String action,
                            String entityType, String entityId, String details, String ipAddress) {
        ActivityLog activityLog = ActivityLog.builder()
                .userId(userId)
                .userEmail(userEmail)
                .action(action)
                .entityType(entityType)
                .entityId(entityId)
                .details(details)
                .ipAddress(ipAddress)
                .build();

        activityLogRepository.save(activityLog);
        log.debug("Activity logged: action={}, user={}, entity={}:{}", action, userEmail, entityType, entityId);
    }

    @Override
    public List<ActivityLogDto> getActivityForUser(String userId) {
        List<ActivityLog> logs = activityLogRepository.findByUserIdOrderByCreatedAtDesc(userId);
        return activityLogMapper.toDtoList(logs);
    }
}
