package com.jobtrack.service;

import com.jobtrack.dto.admin.*;
import com.jobtrack.dto.application.ApplicationDto;
import com.jobtrack.dto.common.PageResponse;
import com.jobtrack.dto.job.JobDto;
import com.jobtrack.dto.job.JobReportDto;
import com.jobtrack.entity.Job;
import com.jobtrack.entity.JobReport;
import com.jobtrack.entity.User;
import com.jobtrack.entity.enums.*;
import com.jobtrack.exception.BadRequestException;
import com.jobtrack.exception.ResourceNotFoundException;
import com.jobtrack.mapper.ApplicationMapper;
import com.jobtrack.mapper.JobMapper;
import com.jobtrack.mapper.UserMapper;
import com.jobtrack.repository.*;
import jakarta.persistence.criteria.Predicate;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.*;

@Service
@RequiredArgsConstructor
public class AdminService {

    private final UserRepository userRepository;
    private final JobRepository jobRepository;
    private final ApplicationRepository applicationRepository;
    private final JobReportRepository jobReportRepository;
    private final NotificationService notificationService;
    private final UserMapper userMapper;
    private final JobMapper jobMapper;
    private final ApplicationMapper applicationMapper;

    @Transactional(readOnly = true)
    public AdminDashboardDto getDashboard() {
        long totalStudents = userRepository.countByRole(Role.STUDENT);
        long totalRecruiters = userRepository.countByRole(Role.RECRUITER);
        long pendingRecruiters = userRepository.countByRoleAndStatus(Role.RECRUITER, AccountStatus.PENDING_APPROVAL);
        long totalJobs = jobRepository.count();
        long activeJobs = jobRepository.countByStatusAndApplicationDeadlineGreaterThanEqual(JobStatus.ACTIVE, LocalDate.now());
        long totalApplications = applicationRepository.count();
        long selectedApplications = applicationRepository.countByStatus(ApplicationStatus.SELECTED);
        long openReports = jobReportRepository.countByStatus(ReportStatus.OPEN);

        Specification<User> pendingSpec = (root, query, cb) -> cb.and(
                cb.equal(root.get("role"), Role.RECRUITER),
                cb.equal(root.get("status"), AccountStatus.PENDING_APPROVAL)
        );
        List<AdminUserDto> pendingList = userRepository.findAll(
                pendingSpec, PageRequest.of(0, 5, Sort.by(Sort.Direction.DESC, "createdAt")))
                .map(userMapper::toAdminUserDto).getContent();

        List<JobDto> recentJobs = jobRepository.findTop5ByOrderByCreatedAtDesc().stream()
                .map(j -> jobMapper.toDto(j, applicationRepository.countByJobId(j.getId()), false))
                .toList();

        List<JobReportDto> recentReports = jobReportRepository.findAllByOrderByCreatedAtDesc(PageRequest.of(0, 5))
                .map(jobMapper::toReportDto).getContent();

        return AdminDashboardDto.builder()
                .totalStudents(totalStudents)
                .totalRecruiters(totalRecruiters)
                .pendingRecruiters(pendingRecruiters)
                .totalJobs(totalJobs)
                .activeJobs(activeJobs)
                .totalApplications(totalApplications)
                .selectedApplications(selectedApplications)
                .openReports(openReports)
                .pendingRecruiterList(pendingList)
                .recentJobs(recentJobs)
                .recentReports(recentReports)
                .build();
    }

    @Transactional(readOnly = true)
    public PageResponse<AdminUserDto> getUsers(Role role, AccountStatus status, String search, int page, int size) {
        Specification<User> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (role != null) predicates.add(cb.equal(root.get("role"), role));
            if (status != null) predicates.add(cb.equal(root.get("status"), status));
            if (search != null && !search.isBlank()) {
                String pattern = "%" + search.trim().toLowerCase() + "%";
                predicates.add(cb.or(
                        cb.like(cb.lower(root.get("fullName")), pattern),
                        cb.like(cb.lower(root.get("email")), pattern)
                ));
            }
            return cb.and(predicates.toArray(new Predicate[0]));
        };
        Page<User> result = userRepository.findAll(
                spec, PageRequest.of(Math.max(page, 0), Math.min(Math.max(size, 1), 50), Sort.by(Sort.Direction.DESC, "createdAt")));
        return PageResponse.from(result.map(userMapper::toAdminUserDto));
    }

    @Transactional
    public AdminUserDto updateUserStatus(Long userId, AccountStatus newStatus, User admin) {
        if (userId.equals(admin.getId()) && newStatus == AccountStatus.DEACTIVATED) {
            throw new BadRequestException("You cannot deactivate your own administrator account.");
        }
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found."));
        user.setStatus(newStatus);
        User saved = userRepository.save(user);

        notificationService.create(
                saved,
                NotificationType.ACCOUNT_STATUS_CHANGED,
                "Account Status Updated",
                "Your JobTrack account status has been changed to " + newStatus.name().replace('_', ' ') + ".",
                "USER",
                saved.getId(),
                true
        );

        return userMapper.toAdminUserDto(saved);
    }

    @Transactional(readOnly = true)
    public PageResponse<JobDto> getAllJobs(JobStatus status, String search, int page, int size) {
        Specification<Job> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (status != null) predicates.add(cb.equal(root.get("status"), status));
            if (search != null && !search.isBlank()) {
                String pattern = "%" + search.trim().toLowerCase() + "%";
                predicates.add(cb.or(
                        cb.like(cb.lower(root.get("title")), pattern),
                        cb.like(cb.lower(root.get("company").get("name")), pattern)
                ));
            }
            return cb.and(predicates.toArray(new Predicate[0]));
        };
        Page<Job> result = jobRepository.findAll(
                spec, PageRequest.of(Math.max(page, 0), Math.min(Math.max(size, 1), 50), Sort.by(Sort.Direction.DESC, "createdAt")));
        return PageResponse.from(result.map(j -> jobMapper.toDto(j, applicationRepository.countByJobId(j.getId()), false)));
    }

    @Transactional
    public JobDto updateJobStatus(Long jobId, JobStatus status) {
        Job job = jobRepository.findById(jobId)
                .orElseThrow(() -> new ResourceNotFoundException("Job posting not found."));
        job.setStatus(status);
        Job saved = jobRepository.save(job);
        return jobMapper.toDto(saved, applicationRepository.countByJobId(saved.getId()), false);
    }

    @Transactional(readOnly = true)
    public PageResponse<ApplicationDto> getAllApplications(ApplicationStatus status, String search, int page, int size) {
        Specification<com.jobtrack.entity.Application> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (status != null) predicates.add(cb.equal(root.get("status"), status));
            if (search != null && !search.isBlank()) {
                String pattern = "%" + search.trim().toLowerCase() + "%";
                predicates.add(cb.or(
                        cb.like(cb.lower(root.get("student").get("user").get("fullName")), pattern),
                        cb.like(cb.lower(root.get("job").get("title")), pattern),
                        cb.like(cb.lower(root.get("job").get("company").get("name")), pattern)
                ));
            }
            return cb.and(predicates.toArray(new Predicate[0]));
        };
        Page<com.jobtrack.entity.Application> result = applicationRepository.findAll(
                spec, PageRequest.of(Math.max(page, 0), Math.min(Math.max(size, 1), 50), Sort.by(Sort.Direction.DESC, "createdAt")));
        return PageResponse.from(result.map(applicationMapper::toDto));
    }

    @Transactional(readOnly = true)
    public PageResponse<JobReportDto> getReports(ReportStatus status, int page, int size) {
        PageRequest pageable = PageRequest.of(Math.max(page, 0), Math.min(Math.max(size, 1), 50));
        Page<JobReport> result = status != null
                ? jobReportRepository.findByStatusOrderByCreatedAtDesc(status, pageable)
                : jobReportRepository.findAllByOrderByCreatedAtDesc(pageable);
        return PageResponse.from(result.map(jobMapper::toReportDto));
    }

    @Transactional
    public JobReportDto resolveReport(Long reportId, ResolveReportRequest request) {
        JobReport report = jobReportRepository.findById(reportId)
                .orElseThrow(() -> new ResourceNotFoundException("Report not found."));
        report.setStatus(request.getStatus());
        if (request.getAdminNotes() != null) {
            report.setAdminNotes(request.getAdminNotes().trim());
        }
        if (request.isRemoveJob()) {
            Job job = report.getJob();
            job.setStatus(JobStatus.REMOVED);
            jobRepository.save(job);
            notificationService.create(
                    job.getRecruiter().getUser(),
                    NotificationType.JOB_REPORTED,
                    "Job Listing Removed",
                    "Your job listing \"" + job.getTitle() + "\" was removed following an administrator review.",
                    "JOB",
                    job.getId(),
                    true
            );
        }
        return jobMapper.toReportDto(jobReportRepository.save(report));
    }

    @Transactional(readOnly = true)
    public AdminAnalyticsDto getAnalytics() {
        long totalStudents = userRepository.countByRole(Role.STUDENT);
        long totalRecruiters = userRepository.countByRole(Role.RECRUITER);
        long totalAdmins = userRepository.countByRole(Role.ADMIN);
        long totalJobs = jobRepository.count();
        long totalApps = applicationRepository.count();
        long selectedApps = applicationRepository.countByStatus(ApplicationStatus.SELECTED);

        double placementRate = totalApps == 0 ? 0.0 : Math.round((selectedApps * 10000.0) / totalApps) / 100.0;

        Map<ApplicationStatus, Long> appMap = new EnumMap<>(ApplicationStatus.class);
        for (ApplicationStatus s : ApplicationStatus.values()) appMap.put(s, 0L);
        for (Object[] row : applicationRepository.countApplicationsByStatus()) {
            appMap.put((ApplicationStatus) row[0], (Long) row[1]);
        }

        Map<JobStatus, Long> jobMap = new EnumMap<>(JobStatus.class);
        for (JobStatus s : JobStatus.values()) jobMap.put(s, 0L);
        for (Object[] row : jobRepository.countJobsByStatus()) {
            jobMap.put((JobStatus) row[0], (Long) row[1]);
        }

        List<CategoryCount> topCompanies = jobRepository.countJobsByCompany().stream()
                .limit(6)
                .map(row -> CategoryCount.builder().label(String.valueOf(row[0])).count((Long) row[1]).build())
                .toList();

        return AdminAnalyticsDto.builder()
                .totalUsers(totalStudents + totalRecruiters + totalAdmins)
                .totalStudents(totalStudents)
                .totalRecruiters(totalRecruiters)
                .totalJobs(totalJobs)
                .totalApplications(totalApps)
                .placementRate(placementRate)
                .applicationsByStatus(appMap.entrySet().stream()
                        .map(e -> CategoryCount.builder().label(e.getKey().name()).count(e.getValue()).build()).toList())
                .jobsByStatus(jobMap.entrySet().stream()
                        .map(e -> CategoryCount.builder().label(e.getKey().name()).count(e.getValue()).build()).toList())
                .topCompaniesByJobs(topCompanies)
                .usersByRole(List.of(
                        CategoryCount.builder().label("STUDENT").count(totalStudents).build(),
                        CategoryCount.builder().label("RECRUITER").count(totalRecruiters).build(),
                        CategoryCount.builder().label("ADMIN").count(totalAdmins).build()
                ))
                .build();
    }
}
