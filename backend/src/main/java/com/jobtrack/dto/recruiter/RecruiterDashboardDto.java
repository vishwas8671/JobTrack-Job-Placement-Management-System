package com.jobtrack.dto.recruiter;

import com.jobtrack.dto.admin.CategoryCount;
import com.jobtrack.dto.application.ApplicationDto;
import com.jobtrack.dto.interview.InterviewDto;
import com.jobtrack.entity.enums.AccountStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RecruiterDashboardDto {
    private AccountStatus accountStatus;
    private long totalJobs;
    private long activeJobs;
    private long totalApplicants;
    private long shortlistedCount;
    private long selectedCount;
    private long upcomingInterviews;
    private List<CategoryCount> applicationStatusBreakdown;
    private List<ApplicationDto> recentApplications;
    private List<InterviewDto> nextInterviews;
}
