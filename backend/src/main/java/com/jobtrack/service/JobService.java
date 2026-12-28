package com.jobtrack.service;

import com.jobtrack.dto.common.PageResponse;
import com.jobtrack.dto.job.JobCreateRequest;
import com.jobtrack.dto.job.JobDto;
import com.jobtrack.dto.job.JobReportDto;
import com.jobtrack.dto.job.JobReportRequest;
import com.jobtrack.dto.job.JobUpdateRequest;
import com.jobtrack.entity.*;
import com.jobtrack.entity.enums.*;
import com.jobtrack.exception.BadRequestException;
import com.jobtrack.exception.DuplicateResourceException;
import com.jobtrack.exception.ForbiddenException;
import com.jobtrack.exception.ResourceNotFoundException;
import com.jobtrack.mapper.JobMapper;
import com.jobtrack.repository.*;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.JoinType;
import jakarta.persistence.criteria.Predicate;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class JobService {

    private final JobRepository jobRepository;
    private final RecruiterProfileRepository recruiterProfileRepository;
    private final StudentProfileRepository studentProfileRepository;
    private final ApplicationRepository applicationRepository;
    private final JobReportRepository jobReportRepository;
    private final UserRepository userRepository;
    private final NotificationService notificationService;
    private final JobMapper jobMapper;

    @Transactional(readOnly = true)
    public PageResponse<JobDto> browseJobs(String search,
                                           String company,
                                           String location,
                                           String employmentType,
                                           String workMode,
                                           BigDecimal studentCgpa,
                                           boolean includeExpired,
                                           int page,
                                           int size,
                                           String sortBy,
                                           String sortDir,
                                           User currentUser) {
        String safeSort = switch (sortBy == null ? "createdAt" : sortBy) {
            case "applicationDeadline", "title", "minSalaryLpa", "createdAt" -> sortBy;
            default -> "createdAt";
        };
        Sort.Direction direction = "asc".equalsIgnoreCase(sortDir) ? Sort.Direction.ASC : Sort.Direction.DESC;
        Pageable pageable = PageRequest.of(Math.max(page, 0), Math.min(Math.max(size, 1), 50), Sort.by(direction, safeSort));

        Specification<Job> spec = (root, query, cb) -> {
            if (query != null) {
                query.distinct(true);
            }
            List<Predicate> predicates = new ArrayList<>();
            predicates.add(cb.equal(root.get("status"), JobStatus.ACTIVE));

            if (!includeExpired) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("applicationDeadline"), LocalDate.now()));
            }
            if (search != null && !search.isBlank()) {
                String pattern = "%" + search.trim().toLowerCase() + "%";
                Join<Job, String> skillsJoin = root.join("requiredSkills", JoinType.LEFT);
                predicates.add(cb.or(
                        cb.like(cb.lower(root.get("title")), pattern),
                        cb.like(cb.lower(root.get("company").get("name")), pattern),
                        cb.like(cb.lower(root.get("description")), pattern),
                        cb.like(cb.lower(skillsJoin), pattern)
                ));
            }
            if (company != null && !company.isBlank()) {
                predicates.add(cb.like(cb.lower(root.get("company").get("name")), "%" + company.trim().toLowerCase() + "%"));
            }
            if (location != null && !location.isBlank()) {
                predicates.add(cb.like(cb.lower(root.get("location")), "%" + location.trim().toLowerCase() + "%"));
            }
            if (employmentType != null && !employmentType.isBlank()) {
                predicates.add(cb.equal(cb.upper(root.get("employmentType")), employmentType.trim().toUpperCase()));
            }
            if (workMode != null && !workMode.isBlank()) {
                predicates.add(cb.equal(cb.upper(root.get("workMode")), workMode.trim().toUpperCase()));
            }
            if (studentCgpa != null) {
                predicates.add(cb.or(
                        cb.isNull(root.get("minCgpa")),
                        cb.lessThanOrEqualTo(root.get("minCgpa"), studentCgpa)
                ));
            }
            return cb.and(predicates.toArray(new Predicate[0]));
        };

        Page<Job> jobPage = jobRepository.findAll(spec, pageable);
        Set<Long> appliedIds = resolveAppliedJobIds(currentUser);
        return PageResponse.from(jobPage.map(j ->
                jobMapper.toDto(j, applicationRepository.countByJobId(j.getId()), appliedIds.contains(j.getId()))));
    }

    @Transactional(readOnly = true)
    public JobDto getJobById(Long id, User currentUser) {
        Job job = jobRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Job posting not found."));
        boolean isOwnerOrAdmin = currentUser != null && (currentUser.getRole() == Role.ADMIN
                || (currentUser.getRole() == Role.RECRUITER && job.getRecruiter().getUser().getId().equals(currentUser.getId())));
        if (job.getStatus() == JobStatus.REMOVED && !isOwnerOrAdmin) {
            throw new ResourceNotFoundException("Job posting is no longer available.");
        }
        Set<Long> appliedIds = resolveAppliedJobIds(currentUser);
        return jobMapper.toDto(job, applicationRepository.countByJobId(job.getId()), appliedIds.contains(job.getId()));
    }

    @Transactional(readOnly = true)
    public PageResponse<JobDto> getMyRecruiterJobs(User user, int page, int size) {
        RecruiterProfile recruiter = recruiterProfileRepository.findByUserId(user.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Recruiter profile not found."));
        Page<Job> jobPage = jobRepository.findByRecruiterId(
                recruiter.getId(),
                PageRequest.of(Math.max(page, 0), Math.min(Math.max(size, 1), 50), Sort.by(Sort.Direction.DESC, "createdAt")));
        return PageResponse.from(jobPage.map(j ->
                jobMapper.toDto(j, applicationRepository.countByJobId(j.getId()), false)));
    }

    @Transactional
    public JobDto createJob(JobCreateRequest request, User currentUser) {
        if (currentUser.getRole() != Role.RECRUITER && currentUser.getRole() != Role.ADMIN) {
            throw new ForbiddenException("Only recruiters can publish job postings.");
        }
        if (currentUser.getRole() == Role.RECRUITER && currentUser.getStatus() != AccountStatus.ACTIVE) {
            throw new ForbiddenException("Your recruiter account must be approved by an administrator before posting jobs.");
        }

        RecruiterProfile recruiter = recruiterProfileRepository.findByUserId(currentUser.getId())
                .orElseThrow(() -> new BadRequestException("Please complete your recruiter profile and company information first."));
        Company company = recruiter.getCompany();
        if (company == null) {
            throw new BadRequestException("Please add your company details in your Recruiter Profile before posting a job.");
        }

        if (request.getMinSalaryLpa() != null && request.getMaxSalaryLpa() != null
                && request.getMaxSalaryLpa().compareTo(request.getMinSalaryLpa()) < 0) {
            throw new BadRequestException("Maximum salary cannot be less than minimum salary.");
        }

        Job job = Job.builder()
                .recruiter(recruiter)
                .company(company)
                .title(request.getTitle().trim())
                .description(request.getDescription().trim())
                .location(request.getLocation().trim())
                .employmentType(request.getEmploymentType() != null ? request.getEmploymentType().trim().toUpperCase() : "FULL_TIME")
                .workMode(request.getWorkMode() != null ? request.getWorkMode().trim().toUpperCase() : "HYBRID")
                .salaryCtc(request.getSalaryCtc())
                .minSalaryLpa(request.getMinSalaryLpa())
                .maxSalaryLpa(request.getMaxSalaryLpa())
                .eligibilityCriteria(request.getEligibilityCriteria())
                .minCgpa(request.getMinCgpa())
                .openings(request.getOpenings() != null ? request.getOpenings() : 1)
                .applicationDeadline(request.getApplicationDeadline())
                .status(JobStatus.ACTIVE)
                .requiredSkills(cleanSkills(request.getRequiredSkills()))
                .build();

        Job saved = jobRepository.save(job);
        return jobMapper.toDto(saved, 0L, false);
    }

    @Transactional
    public JobDto updateJob(Long id, JobUpdateRequest request, User currentUser) {
        Job job = jobRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Job posting not found."));
        verifyOwnerOrAdmin(job, currentUser);

        if (request.getTitle() != null && !request.getTitle().isBlank()) job.setTitle(request.getTitle().trim());
        if (request.getDescription() != null && !request.getDescription().isBlank()) job.setDescription(request.getDescription().trim());
        if (request.getLocation() != null && !request.getLocation().isBlank()) job.setLocation(request.getLocation().trim());
        if (request.getEmploymentType() != null) job.setEmploymentType(request.getEmploymentType().trim().toUpperCase());
        if (request.getWorkMode() != null) job.setWorkMode(request.getWorkMode().trim().toUpperCase());
        if (request.getSalaryCtc() != null) job.setSalaryCtc(request.getSalaryCtc().trim());
        if (request.getMinSalaryLpa() != null) job.setMinSalaryLpa(request.getMinSalaryLpa());
        if (request.getMaxSalaryLpa() != null) job.setMaxSalaryLpa(request.getMaxSalaryLpa());
        if (request.getEligibilityCriteria() != null) job.setEligibilityCriteria(request.getEligibilityCriteria().trim());
        if (request.getMinCgpa() != null) job.setMinCgpa(request.getMinCgpa());
        if (request.getOpenings() != null) job.setOpenings(request.getOpenings());
        if (request.getApplicationDeadline() != null) job.setApplicationDeadline(request.getApplicationDeadline());
        if (request.getStatus() != null) {
            if (currentUser.getRole() != Role.ADMIN && (request.getStatus() == JobStatus.REMOVED || request.getStatus() == JobStatus.FLAGGED)) {
                throw new ForbiddenException("Only administrators can flag or remove job listings.");
            }
            job.setStatus(request.getStatus());
        }
        if (request.getRequiredSkills() != null) job.setRequiredSkills(cleanSkills(request.getRequiredSkills()));

        if (job.getMinSalaryLpa() != null && job.getMaxSalaryLpa() != null
                && job.getMaxSalaryLpa().compareTo(job.getMinSalaryLpa()) < 0) {
            throw new BadRequestException("Maximum salary cannot be less than minimum salary.");
        }

        Job saved = jobRepository.save(job);
        return jobMapper.toDto(saved, applicationRepository.countByJobId(saved.getId()), false);
    }

    @Transactional
    public void deleteJob(Long id, User currentUser) {
        Job job = jobRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Job posting not found."));
        verifyOwnerOrAdmin(job, currentUser);
        if (applicationRepository.countByJobId(id) > 0 && currentUser.getRole() != Role.ADMIN) {
            // Soft close to preserve candidate application records
            job.setStatus(JobStatus.CLOSED);
            jobRepository.save(job);
            return;
        }
        jobRepository.delete(job);
    }

    @Transactional
    public JobReportDto reportJob(Long jobId, JobReportRequest request, User reporter) {
        Job job = jobRepository.findById(jobId)
                .orElseThrow(() -> new ResourceNotFoundException("Job posting not found."));
        if (jobReportRepository.existsByJobIdAndReporterIdAndStatus(jobId, reporter.getId(), ReportStatus.OPEN)) {
            throw new DuplicateResourceException("You already have an open report for this job listing.");
        }

        JobReport report = JobReport.builder()
                .job(job)
                .reporter(reporter)
                .reason(request.getReason().trim())
                .details(request.getDetails() != null ? request.getDetails().trim() : null)
                .status(ReportStatus.OPEN)
                .build();
        JobReport saved = jobReportRepository.save(report);

        for (User admin : userRepository.findByRole(Role.ADMIN)) {
            notificationService.create(
                    admin,
                    NotificationType.JOB_REPORTED,
                    "Job Listing Reported",
                    reporter.getFullName() + " reported \"" + job.getTitle() + "\" for: " + saved.getReason(),
                    "JOB_REPORT",
                    saved.getId(),
                    false
            );
        }
        return jobMapper.toReportDto(saved);
    }

    private void verifyOwnerOrAdmin(Job job, User user) {
        boolean isAdmin = user.getRole() == Role.ADMIN;
        boolean isOwner = user.getRole() == Role.RECRUITER
                && job.getRecruiter().getUser().getId().equals(user.getId());
        if (!isAdmin && !isOwner) {
            throw new ForbiddenException("You do not have permission to modify this job posting.");
        }
    }

    private Set<Long> resolveAppliedJobIds(User user) {
        if (user == null || user.getRole() != Role.STUDENT) {
            return Collections.emptySet();
        }
        return studentProfileRepository.findByUserId(user.getId())
                .map(sp -> (Set<Long>) new HashSet<>(applicationRepository.findAppliedJobIdsByStudentId(sp.getId())))
                .orElse(Collections.emptySet());
    }

    private Set<String> cleanSkills(Set<String> skills) {
        if (skills == null) return new HashSet<>();
        return skills.stream()
                .filter(Objects::nonNull)
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .collect(Collectors.toSet());
    }
}
