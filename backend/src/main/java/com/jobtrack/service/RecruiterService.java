package com.jobtrack.service;

import com.jobtrack.dto.admin.CategoryCount;
import com.jobtrack.dto.application.ApplicationDto;
import com.jobtrack.dto.common.PageResponse;
import com.jobtrack.dto.recruiter.RecruiterDashboardDto;
import com.jobtrack.dto.recruiter.RecruiterProfileDto;
import com.jobtrack.dto.recruiter.RecruiterProfileUpdateRequest;
import com.jobtrack.entity.Application;
import com.jobtrack.entity.Company;
import com.jobtrack.entity.RecruiterProfile;
import com.jobtrack.entity.User;
import com.jobtrack.entity.enums.ApplicationStatus;
import com.jobtrack.entity.enums.JobStatus;
import com.jobtrack.exception.ResourceNotFoundException;
import com.jobtrack.mapper.ApplicationMapper;
import com.jobtrack.mapper.InterviewMapper;
import com.jobtrack.mapper.ProfileMapper;
import com.jobtrack.repository.*;
import jakarta.persistence.criteria.Predicate;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;

@Service
@RequiredArgsConstructor
public class RecruiterService {

    private final RecruiterProfileRepository recruiterProfileRepository;
    private final CompanyRepository companyRepository;
    private final UserRepository userRepository;
    private final JobRepository jobRepository;
    private final ApplicationRepository applicationRepository;
    private final InterviewRepository interviewRepository;
    private final ProfileMapper profileMapper;
    private final ApplicationMapper applicationMapper;
    private final InterviewMapper interviewMapper;

    @Transactional(readOnly = true)
    public RecruiterProfileDto getProfile(Long userId) {
        RecruiterProfile profile = getOrThrowByUserId(userId);
        return profileMapper.toRecruiterProfileDto(profile);
    }

    @Transactional
    public RecruiterProfileDto updateProfile(Long userId, RecruiterProfileUpdateRequest request) {
        RecruiterProfile profile = getOrThrowByUserId(userId);
        User user = profile.getUser();

        if (request.getFullName() != null && !request.getFullName().isBlank()) {
            user.setFullName(request.getFullName().trim());
        }
        if (request.getPhone() != null) user.setPhone(request.getPhone().trim());
        if (request.getDesignation() != null) profile.setDesignation(request.getDesignation().trim());
        if (request.getDepartment() != null) profile.setDepartment(request.getDepartment().trim());
        if (request.getWorkEmail() != null) profile.setWorkEmail(request.getWorkEmail().trim().toLowerCase());
        if (request.getLinkedinUrl() != null) profile.setLinkedinUrl(request.getLinkedinUrl().trim());

        if (request.getCompanyName() != null && !request.getCompanyName().isBlank()) {
            Company company = profile.getCompany();
            if (company == null) {
                company = companyRepository.findByNameIgnoreCase(request.getCompanyName().trim())
                        .orElseGet(() -> Company.builder().name(request.getCompanyName().trim()).build());
            } else {
                company.setName(request.getCompanyName().trim());
            }
            if (request.getCompanyIndustry() != null) company.setIndustry(request.getCompanyIndustry().trim());
            if (request.getCompanyWebsite() != null) company.setWebsite(request.getCompanyWebsite().trim());
            if (request.getCompanyHeadquarters() != null) company.setHeadquarters(request.getCompanyHeadquarters().trim());
            if (request.getCompanyDescription() != null) company.setDescription(request.getCompanyDescription().trim());
            if (request.getCompanyLogoUrl() != null) company.setLogoUrl(request.getCompanyLogoUrl().trim());
            if (request.getCompanySize() != null) company.setCompanySize(request.getCompanySize().trim());
            profile.setCompany(companyRepository.save(company));
        }

        userRepository.save(user);
        return profileMapper.toRecruiterProfileDto(recruiterProfileRepository.save(profile));
    }

    @Transactional(readOnly = true)
    public RecruiterDashboardDto getDashboard(Long userId) {
        RecruiterProfile profile = getOrThrowByUserId(userId);
        Long recruiterId = profile.getId();

        Map<ApplicationStatus, Long> counts = new EnumMap<>(ApplicationStatus.class);
        for (ApplicationStatus s : ApplicationStatus.values()) {
            counts.put(s, 0L);
        }
        for (Object[] row : applicationRepository.countApplicationsByStatusForRecruiter(recruiterId)) {
            counts.put((ApplicationStatus) row[0], (Long) row[1]);
        }

        List<CategoryCount> breakdown = counts.entrySet().stream()
                .map(e -> CategoryCount.builder().label(e.getKey().name()).count(e.getValue()).build())
                .toList();

        Specification<Application> spec = (root, query, cb) ->
                cb.equal(root.get("job").get("recruiter").get("id"), recruiterId);

        List<ApplicationDto> recentApps = applicationRepository.findAll(
                spec, PageRequest.of(0, 6, Sort.by(Sort.Direction.DESC, "createdAt")))
                .map(applicationMapper::toDto).getContent();

        var nextInterviews = interviewRepository.findByRecruiterUserId(userId, PageRequest.of(0, 5))
                .map(interviewMapper::toDto).getContent();

        return RecruiterDashboardDto.builder()
                .accountStatus(profile.getUser().getStatus())
                .totalJobs(jobRepository.countByRecruiterId(recruiterId))
                .activeJobs(jobRepository.countByRecruiterIdAndStatus(recruiterId, JobStatus.ACTIVE))
                .totalApplicants(applicationRepository.countByRecruiterId(recruiterId))
                .shortlistedCount(counts.get(ApplicationStatus.SHORTLISTED))
                .selectedCount(counts.get(ApplicationStatus.SELECTED))
                .upcomingInterviews(interviewRepository.countUpcomingForRecruiter(recruiterId, LocalDateTime.now()))
                .applicationStatusBreakdown(breakdown)
                .recentApplications(recentApps)
                .nextInterviews(nextInterviews)
                .build();
    }

    @Transactional(readOnly = true)
    public PageResponse<ApplicationDto> getAllApplicants(Long userId,
                                                         String search,
                                                         ApplicationStatus status,
                                                         Long jobId,
                                                         int page,
                                                         int size) {
        RecruiterProfile profile = getOrThrowByUserId(userId);
        Specification<Application> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            predicates.add(cb.equal(root.get("job").get("recruiter").get("id"), profile.getId()));
            if (jobId != null) {
                predicates.add(cb.equal(root.get("job").get("id"), jobId));
            }
            if (status != null) {
                predicates.add(cb.equal(root.get("status"), status));
            }
            if (search != null && !search.isBlank()) {
                String pattern = "%" + search.trim().toLowerCase() + "%";
                predicates.add(cb.or(
                        cb.like(cb.lower(root.get("student").get("user").get("fullName")), pattern),
                        cb.like(cb.lower(root.get("student").get("user").get("email")), pattern),
                        cb.like(cb.lower(root.get("job").get("title")), pattern)
                ));
            }
            return cb.and(predicates.toArray(new Predicate[0]));
        };
        Page<Application> result = applicationRepository.findAll(
                spec, PageRequest.of(Math.max(page, 0), Math.min(Math.max(size, 1), 50), Sort.by(Sort.Direction.DESC, "createdAt")));
        return PageResponse.from(result.map(applicationMapper::toDto));
    }

    public RecruiterProfile getOrThrowByUserId(Long userId) {
        return recruiterProfileRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Recruiter profile not found."));
    }
}
