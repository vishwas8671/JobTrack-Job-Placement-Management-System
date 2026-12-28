package com.jobtrack.mapper;

import com.jobtrack.dto.recruiter.CompanyDto;
import com.jobtrack.dto.recruiter.RecruiterProfileDto;
import com.jobtrack.dto.student.ResumeDto;
import com.jobtrack.dto.student.StudentProfileDto;
import com.jobtrack.entity.Company;
import com.jobtrack.entity.RecruiterProfile;
import com.jobtrack.entity.Resume;
import com.jobtrack.entity.StudentProfile;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.List;
import java.util.TreeSet;

@Component
public class ProfileMapper {

    public ResumeDto toResumeDto(Resume resume, Long activeResumeId) {
        if (resume == null) return null;
        return ResumeDto.builder()
                .id(resume.getId())
                .originalFilename(resume.getOriginalFilename())
                .contentType(resume.getContentType())
                .fileSize(resume.getFileSize())
                .active(activeResumeId != null && activeResumeId.equals(resume.getId()))
                .uploadedAt(resume.getCreatedAt())
                .build();
    }

    public StudentProfileDto toStudentProfileDto(StudentProfile profile, List<Resume> resumes) {
        Long activeId = profile.getActiveResume() != null ? profile.getActiveResume().getId() : null;
        List<ResumeDto> resumeDtos = resumes == null
                ? Collections.emptyList()
                : resumes.stream().map(r -> toResumeDto(r, activeId)).toList();
        ResumeDto activeDto = profile.getActiveResume() != null
                ? toResumeDto(profile.getActiveResume(), activeId)
                : null;

        return StudentProfileDto.builder()
                .id(profile.getId())
                .userId(profile.getUser().getId())
                .fullName(profile.getUser().getFullName())
                .email(profile.getUser().getEmail())
                .phone(profile.getUser().getPhone())
                .rollNumber(profile.getRollNumber())
                .college(profile.getCollege())
                .degree(profile.getDegree())
                .branch(profile.getBranch())
                .graduationYear(profile.getGraduationYear())
                .cgpa(profile.getCgpa())
                .location(profile.getLocation())
                .bio(profile.getBio())
                .linkedinUrl(profile.getLinkedinUrl())
                .githubUrl(profile.getGithubUrl())
                .portfolioUrl(profile.getPortfolioUrl())
                .skills(profile.getSkills() != null ? new TreeSet<>(profile.getSkills()) : Collections.emptySet())
                .activeResume(activeDto)
                .resumes(resumeDtos)
                .profileCompletion(calculateCompletion(profile))
                .updatedAt(profile.getUpdatedAt())
                .build();
    }

    public int calculateCompletion(StudentProfile profile) {
        int filled = 0;
        int total = 10;
        if (isPresent(profile.getUser().getPhone())) filled++;
        if (isPresent(profile.getRollNumber())) filled++;
        if (isPresent(profile.getCollege())) filled++;
        if (isPresent(profile.getDegree())) filled++;
        if (isPresent(profile.getBranch())) filled++;
        if (profile.getGraduationYear() != null) filled++;
        if (profile.getCgpa() != null) filled++;
        if (isPresent(profile.getBio())) filled++;
        if (profile.getSkills() != null && !profile.getSkills().isEmpty()) filled++;
        if (profile.getActiveResume() != null) filled++;
        return (int) Math.round((filled * 100.0) / total);
    }

    public CompanyDto toCompanyDto(Company company) {
        if (company == null) return null;
        return CompanyDto.builder()
                .id(company.getId())
                .name(company.getName())
                .industry(company.getIndustry())
                .website(company.getWebsite())
                .headquarters(company.getHeadquarters())
                .description(company.getDescription())
                .logoUrl(company.getLogoUrl())
                .companySize(company.getCompanySize())
                .build();
    }

    public RecruiterProfileDto toRecruiterProfileDto(RecruiterProfile profile) {
        return RecruiterProfileDto.builder()
                .id(profile.getId())
                .userId(profile.getUser().getId())
                .fullName(profile.getUser().getFullName())
                .email(profile.getUser().getEmail())
                .phone(profile.getUser().getPhone())
                .accountStatus(profile.getUser().getStatus())
                .designation(profile.getDesignation())
                .department(profile.getDepartment())
                .workEmail(profile.getWorkEmail())
                .linkedinUrl(profile.getLinkedinUrl())
                .company(toCompanyDto(profile.getCompany()))
                .updatedAt(profile.getUpdatedAt())
                .build();
    }

    private boolean isPresent(String value) {
        return value != null && !value.isBlank();
    }
}
