package com.jobtrack.service;

import com.jobtrack.dto.application.ApplicationDto;
import com.jobtrack.dto.application.ApplyJobRequest;
import com.jobtrack.dto.application.UpdateApplicationStatusRequest;
import com.jobtrack.dto.common.PageResponse;
import com.jobtrack.entity.*;
import com.jobtrack.entity.enums.*;
import com.jobtrack.exception.BadRequestException;
import com.jobtrack.exception.DuplicateResourceException;
import com.jobtrack.exception.ForbiddenException;
import com.jobtrack.exception.ResourceNotFoundException;
import com.jobtrack.mapper.ApplicationMapper;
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
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ApplicationService {

    private final ApplicationRepository applicationRepository;
    private final JobRepository jobRepository;
    private final StudentProfileRepository studentProfileRepository;
    private final ResumeRepository resumeRepository;
    private final NotificationService notificationService;
    private final ApplicationMapper applicationMapper;

    @Transactional
    public ApplicationDto applyForJob(Long jobId, ApplyJobRequest request, User currentUser) {
        if (currentUser.getRole() != Role.STUDENT) {
            throw new ForbiddenException("Only students can apply for jobs.");
        }

        Job job = jobRepository.findById(jobId)
                .orElseThrow(() -> new ResourceNotFoundException("Job posting not found."));
        if (job.getStatus() != JobStatus.ACTIVE) {
            throw new BadRequestException("This job posting is no longer accepting applications.");
        }
        if (job.getApplicationDeadline() != null && job.getApplicationDeadline().isBefore(LocalDate.now())) {
            throw new BadRequestException("The application deadline for this job has passed.");
        }

        StudentProfile student = studentProfileRepository.findByUserId(currentUser.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Student profile not found."));

        if (applicationRepository.existsByJobIdAndStudentId(jobId, student.getId())) {
            throw new DuplicateResourceException("You have already applied for this job.");
        }

        if (job.getMinCgpa() != null && student.getCgpa() != null
                && student.getCgpa().compareTo(job.getMinCgpa()) < 0) {
            throw new BadRequestException("Your CGPA (" + student.getCgpa() + ") does not meet the minimum requirement (" + job.getMinCgpa() + ").");
        }

        Resume resume = null;
        if (request != null && request.getResumeId() != null) {
            resume = resumeRepository.findByIdAndStudentProfileId(request.getResumeId(), student.getId())
                    .orElseThrow(() -> new BadRequestException("Selected resume was not found in your profile."));
        } else {
            resume = student.getActiveResume();
        }

        if (resume == null) {
            throw new BadRequestException("Please upload a PDF resume in your profile before applying.");
        }

        Application application = Application.builder()
                .job(job)
                .student(student)
                .resume(resume)
                .status(ApplicationStatus.APPLIED)
                .coverLetter(request != null ? request.getCoverLetter() : null)
                .build();
        Application saved = applicationRepository.save(application);

        // Notify student
        notificationService.create(
                currentUser,
                NotificationType.APPLICATION_SUBMITTED,
                "Application Submitted",
                "Your application for \"" + job.getTitle() + "\" at " + job.getCompany().getName() + " has been submitted successfully.",
                "APPLICATION",
                saved.getId(),
                true
        );

        // Notify recruiter
        notificationService.create(
                job.getRecruiter().getUser(),
                NotificationType.APPLICATION_SUBMITTED,
                "New Candidate Applied",
                currentUser.getFullName() + " applied for \"" + job.getTitle() + "\".",
                "APPLICATION",
                saved.getId(),
                false
        );

        return applicationMapper.toDto(saved);
    }

    @Transactional(readOnly = true)
    public PageResponse<ApplicationDto> getMyApplications(User currentUser, ApplicationStatus status, int page, int size) {
        StudentProfile student = studentProfileRepository.findByUserId(currentUser.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Student profile not found."));
        Specification<Application> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            predicates.add(cb.equal(root.get("student").get("id"), student.getId()));
            if (status != null) {
                predicates.add(cb.equal(root.get("status"), status));
            }
            return cb.and(predicates.toArray(new Predicate[0]));
        };
        Page<Application> result = applicationRepository.findAll(
                spec, PageRequest.of(Math.max(page, 0), Math.min(Math.max(size, 1), 50), Sort.by(Sort.Direction.DESC, "createdAt")));
        return PageResponse.from(result.map(applicationMapper::toDto));
    }

    @Transactional(readOnly = true)
    public PageResponse<ApplicationDto> getApplicationsForJob(Long jobId,
                                                              String search,
                                                              ApplicationStatus status,
                                                              int page,
                                                              int size,
                                                              User currentUser) {
        Job job = jobRepository.findById(jobId)
                .orElseThrow(() -> new ResourceNotFoundException("Job posting not found."));
        verifyRecruiterOwnerOrAdmin(job, currentUser);

        Specification<Application> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            predicates.add(cb.equal(root.get("job").get("id"), jobId));
            if (status != null) {
                predicates.add(cb.equal(root.get("status"), status));
            }
            if (search != null && !search.isBlank()) {
                String pattern = "%" + search.trim().toLowerCase() + "%";
                predicates.add(cb.or(
                        cb.like(cb.lower(root.get("student").get("user").get("fullName")), pattern),
                        cb.like(cb.lower(root.get("student").get("user").get("email")), pattern),
                        cb.like(cb.lower(root.get("student").get("branch")), pattern)
                ));
            }
            return cb.and(predicates.toArray(new Predicate[0]));
        };

        Page<Application> result = applicationRepository.findAll(
                spec, PageRequest.of(Math.max(page, 0), Math.min(Math.max(size, 1), 50), Sort.by(Sort.Direction.DESC, "createdAt")));
        return PageResponse.from(result.map(applicationMapper::toDto));
    }

    @Transactional(readOnly = true)
    public ApplicationDto getApplicationById(Long id, User currentUser) {
        Application app = applicationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Application not found."));
        boolean allowed = currentUser.getRole() == Role.ADMIN
                || app.getStudent().getUser().getId().equals(currentUser.getId())
                || app.getJob().getRecruiter().getUser().getId().equals(currentUser.getId());
        if (!allowed) {
            throw new ForbiddenException("You do not have permission to view this application.");
        }
        return applicationMapper.toDto(app);
    }

    @Transactional
    public ApplicationDto updateStatus(Long applicationId, UpdateApplicationStatusRequest request, User currentUser) {
        Application app = applicationRepository.findById(applicationId)
                .orElseThrow(() -> new ResourceNotFoundException("Application not found."));
        verifyRecruiterOwnerOrAdmin(app.getJob(), currentUser);

        ApplicationStatus previousStatus = app.getStatus();
        app.setStatus(request.getStatus());
        if (request.getRecruiterNotes() != null) {
            app.setRecruiterNotes(request.getRecruiterNotes().trim());
        }
        Application saved = applicationRepository.save(app);

        if (previousStatus != saved.getStatus()) {
            String readableStatus = saved.getStatus().name().replace('_', ' ');
            notificationService.create(
                    saved.getStudent().getUser(),
                    NotificationType.APPLICATION_STATUS_CHANGED,
                    "Application Status Updated",
                    "Your application for \"" + saved.getJob().getTitle() + "\" at " + saved.getJob().getCompany().getName()
                            + " has been updated to " + readableStatus + ".",
                    "APPLICATION",
                    saved.getId(),
                    true
            );
        }

        return applicationMapper.toDto(saved);
    }

    private void verifyRecruiterOwnerOrAdmin(Job job, User user) {
        boolean isAdmin = user.getRole() == Role.ADMIN;
        boolean isOwner = user.getRole() == Role.RECRUITER
                && job.getRecruiter().getUser().getId().equals(user.getId());
        if (!isAdmin && !isOwner) {
            throw new ForbiddenException("You do not have permission to manage applications for this job.");
        }
    }
}
