package com.jobtrack.dto.admin;

import com.jobtrack.dto.job.JobDto;
import com.jobtrack.dto.job.JobReportDto;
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
    private long totalStudents;
    private long totalRecruiters;
    private long pendingRecruiters;
    private long totalJobs;
    private long activeJobs;
    private long totalApplications;
    private long selectedApplications;
    private long openReports;
    private List<AdminUserDto> pendingRecruiterList;
    private List<JobDto> recentJobs;
    private List<JobReportDto> recentReports;
}
