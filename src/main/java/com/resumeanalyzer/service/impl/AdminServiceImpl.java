package com.resumeanalyzer.service.impl;

import com.resumeanalyzer.dto.ActivityLogDto;
import com.resumeanalyzer.dto.AdminDashboardDto;
import com.resumeanalyzer.dto.UserDto;
import com.resumeanalyzer.entity.ResumeAnalysis;
import com.resumeanalyzer.entity.User;
import com.resumeanalyzer.exception.UserNotFoundException;
import com.resumeanalyzer.mapper.ActivityLogMapper;
import com.resumeanalyzer.mapper.UserMapper;
import com.resumeanalyzer.repository.ActivityLogRepository;
import com.resumeanalyzer.repository.ResumeAnalysisRepository;
import com.resumeanalyzer.repository.ResumeRepository;
import com.resumeanalyzer.repository.UserRepository;
import com.resumeanalyzer.service.AdminService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class AdminServiceImpl implements AdminService {

    private final UserRepository userRepository;
    private final ResumeRepository resumeRepository;
    private final ResumeAnalysisRepository analysisRepository;
    private final ActivityLogRepository activityLogRepository;
    private final UserMapper userMapper;
    private final ActivityLogMapper activityLogMapper;

    private static final int RECENT_ACTIVITY_LIMIT = 20;

    @Override
    public AdminDashboardDto getDashboard() {
        long totalUsers = userRepository.count();
        long activeUsers = userRepository.countByEnabled(true);
        long totalResumes = resumeRepository.count();

        List<ResumeAnalysis> allAnalyses = analysisRepository.findAll();
        long totalAnalyses = allAnalyses.size();

        double averageAtsScore = allAnalyses.stream()
                .mapToInt(ResumeAnalysis::getAtsScore)
                .average()
                .orElse(0.0);

        long totalTokensUsed = allAnalyses.stream()
                .mapToLong(ResumeAnalysis::getTotalTokens)
                .sum();

        List<ActivityLogDto> recentActivity = activityLogMapper.toDtoList(
                activityLogRepository.findAllByOrderByCreatedAtDesc(
                        PageRequest.of(0, RECENT_ACTIVITY_LIMIT)
                )
        );

        return AdminDashboardDto.builder()
                .totalUsers(totalUsers)
                .activeUsers(activeUsers)
                .totalResumes(totalResumes)
                .averageAtsScore(Math.round(averageAtsScore * 100.0) / 100.0)
                .totalAnalyses(totalAnalyses)
                .totalTokensUsed(totalTokensUsed)
                .recentActivity(recentActivity)
                .build();
    }

    @Override
    public List<UserDto> getAllUsers() {
        List<User> users = userRepository.findAll();
        return userMapper.toDtoList(users);
    }

    @Override
    public void deleteUser(String userId) {
        User user = findUserById(userId);
        userRepository.delete(user);
        log.info("Admin deleted user: id={}, email={}", userId, user.getEmail());
    }

    @Override
    public void deactivateUser(String userId) {
        User user = findUserById(userId);
        user.setEnabled(false);
        userRepository.save(user);
        log.info("Admin deactivated user: id={}, email={}", userId, user.getEmail());
    }

    @Override
    public void activateUser(String userId) {
        User user = findUserById(userId);
        user.setEnabled(true);
        userRepository.save(user);
        log.info("Admin activated user: id={}, email={}", userId, user.getEmail());
    }

    private User findUserById(String userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new UserNotFoundException("id", userId));
    }
}
