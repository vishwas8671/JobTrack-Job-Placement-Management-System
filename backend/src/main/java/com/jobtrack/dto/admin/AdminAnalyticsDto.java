package com.jobtrack.dto.admin;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AdminAnalyticsDto {
    private long totalUsers;
    private long totalStudents;
    private long totalRecruiters;
    private long totalJobs;
    private long totalApplications;
    private double placementRate;
    private List<CategoryCount> applicationsByStatus;
    private List<CategoryCount> jobsByStatus;
    private List<CategoryCount> topCompaniesByJobs;
    private List<CategoryCount> usersByRole;
}
