package com.jobtrack.mapper;

import com.jobtrack.dto.application.ApplicationDto;
import com.jobtrack.entity.Application;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.TreeSet;

@Component
public class ApplicationMapper {

    public ApplicationDto toDto(Application app) {
        return ApplicationDto.builder()
                .id(app.getId())
                .jobId(app.getJob().getId())
                .jobTitle(app.getJob().getTitle())
                .jobLocation(app.getJob().getLocation())
                .salaryCtc(app.getJob().getSalaryCtc())
                .applicationDeadline(app.getJob().getApplicationDeadline())
                .companyId(app.getJob().getCompany().getId())
                .companyName(app.getJob().getCompany().getName())
                .studentId(app.getStudent().getId())
                .studentUserId(app.getStudent().getUser().getId())
                .studentName(app.getStudent().getUser().getFullName())
                .studentEmail(app.getStudent().getUser().getEmail())
                .studentPhone(app.getStudent().getUser().getPhone())
                .studentCollege(app.getStudent().getCollege())
                .studentDegree(app.getStudent().getDegree())
                .studentBranch(app.getStudent().getBranch())
                .graduationYear(app.getStudent().getGraduationYear())
                .studentCgpa(app.getStudent().getCgpa())
                .studentSkills(app.getStudent().getSkills() != null ? new TreeSet<>(app.getStudent().getSkills()) : Collections.emptySet())
                .resumeId(app.getResume() != null ? app.getResume().getId() : null)
                .resumeFilename(app.getResume() != null ? app.getResume().getOriginalFilename() : null)
                .status(app.getStatus())
                .coverLetter(app.getCoverLetter())
                .recruiterNotes(app.getRecruiterNotes())
                .appliedAt(app.getCreatedAt())
                .updatedAt(app.getUpdatedAt())
                .build();
    }
}
