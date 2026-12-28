package com.jobtrack.dto.application;

import com.jobtrack.entity.enums.ApplicationStatus;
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
public class ApplicationDto {
    private Long id;
    private Long jobId;
    private String jobTitle;
    private String jobLocation;
    private String salaryCtc;
    private LocalDate applicationDeadline;
    private Long companyId;
    private String companyName;

    private Long studentId;
    private Long studentUserId;
    private String studentName;
    private String studentEmail;
    private String studentPhone;
    private String studentCollege;
    private String studentDegree;
    private String studentBranch;
    private Integer graduationYear;
    private BigDecimal studentCgpa;
    private Set<String> studentSkills;

    private Long resumeId;
    private String resumeFilename;

    private ApplicationStatus status;
    private String coverLetter;
    private String recruiterNotes;
    private LocalDateTime appliedAt;
    private LocalDateTime updatedAt;
}
