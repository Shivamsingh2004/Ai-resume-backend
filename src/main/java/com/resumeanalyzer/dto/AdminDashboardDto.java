package com.resumeanalyzer.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AdminDashboardDto {

    private long totalUsers;
    private long activeUsers;
    private long totalResumes;
    private double averageAtsScore;
    private long totalAnalyses;
    private long totalTokensUsed;
    private List<ActivityLogDto> recentActivity;
}
