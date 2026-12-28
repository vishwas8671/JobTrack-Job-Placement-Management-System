package com.jobtrack.dto.job;

import com.jobtrack.entity.enums.JobStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Set;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class JobDto {
    private Long id;
    private String title;
    private String description;
    private String location;
    private String employmentType;
    private String workMode;
    private String salaryCtc;
    private BigDecimal minSalaryLpa;
    private BigDecimal maxSalaryLpa;
    private String eligibilityCriteria;
    private BigDecimal minCgpa;
    private Integer openings;
    private LocalDate applicationDeadline;
    private boolean deadlinePassed;
    private JobStatus status;
    private Set<String> requiredSkills;

    private Long companyId;
    private String companyName;
    private String companyIndustry;
    private String companyLogoUrl;
    private String companyWebsite;
    private String companyHeadquarters;

    private Long recruiterId;
    private Long recruiterUserId;
    private String recruiterName;

    private long applicantCount;
    private boolean alreadyApplied;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
