package com.jobtrack.dto.student;

import com.jobtrack.dto.admin.CategoryCount;
import com.jobtrack.dto.application.ApplicationDto;
import com.jobtrack.dto.interview.InterviewDto;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StudentDashboardDto {
    private long totalApplications;
    private long appliedCount;
    private long underReviewCount;
    private long shortlistedCount;
    private long selectedCount;
    private long rejectedCount;
    private long upcomingInterviews;
    private long availableJobs;
    private int profileCompletion;
    private boolean hasResume;
    private List<CategoryCount> statusBreakdown;
    private List<ApplicationDto> recentApplications;
    private List<InterviewDto> nextInterviews;
}
