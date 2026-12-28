package com.jobtrack.mapper;

import com.jobtrack.dto.job.JobDto;
import com.jobtrack.dto.job.JobReportDto;
import com.jobtrack.entity.Job;
import com.jobtrack.entity.JobReport;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.Collections;
import java.util.TreeSet;

@Component
public class JobMapper {

    public JobDto toDto(Job job, long applicantCount, boolean alreadyApplied) {
        return JobDto.builder()
                .id(job.getId())
                .title(job.getTitle())
                .description(job.getDescription())
                .location(job.getLocation())
                .employmentType(job.getEmploymentType())
                .workMode(job.getWorkMode())
                .salaryCtc(job.getSalaryCtc())
                .minSalaryLpa(job.getMinSalaryLpa())
                .maxSalaryLpa(job.getMaxSalaryLpa())
                .eligibilityCriteria(job.getEligibilityCriteria())
                .minCgpa(job.getMinCgpa())
                .openings(job.getOpenings())
                .applicationDeadline(job.getApplicationDeadline())
                .deadlinePassed(job.getApplicationDeadline() != null && job.getApplicationDeadline().isBefore(LocalDate.now()))
                .status(job.getStatus())
                .requiredSkills(job.getRequiredSkills() != null ? new TreeSet<>(job.getRequiredSkills()) : Collections.emptySet())
                .companyId(job.getCompany().getId())
                .companyName(job.getCompany().getName())
                .companyIndustry(job.getCompany().getIndustry())
                .companyLogoUrl(job.getCompany().getLogoUrl())
                .companyWebsite(job.getCompany().getWebsite())
                .companyHeadquarters(job.getCompany().getHeadquarters())
                .recruiterId(job.getRecruiter().getId())
                .recruiterUserId(job.getRecruiter().getUser().getId())
                .recruiterName(job.getRecruiter().getUser().getFullName())
                .applicantCount(applicantCount)
                .alreadyApplied(alreadyApplied)
                .createdAt(job.getCreatedAt())
                .updatedAt(job.getUpdatedAt())
                .build();
    }

    public JobReportDto toReportDto(JobReport report) {
        return JobReportDto.builder()
                .id(report.getId())
                .jobId(report.getJob().getId())
                .jobTitle(report.getJob().getTitle())
                .companyName(report.getJob().getCompany().getName())
                .jobStatus(report.getJob().getStatus())
                .reporterId(report.getReporter().getId())
                .reporterName(report.getReporter().getFullName())
                .reporterEmail(report.getReporter().getEmail())
                .reason(report.getReason())
                .details(report.getDetails())
                .status(report.getStatus())
                .adminNotes(report.getAdminNotes())
                .createdAt(report.getCreatedAt())
                .updatedAt(report.getUpdatedAt())
                .build();
    }
}
