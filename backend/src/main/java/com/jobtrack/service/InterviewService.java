package com.jobtrack.service;

import com.jobtrack.dto.common.PageResponse;
import com.jobtrack.dto.interview.CreateInterviewRequest;
import com.jobtrack.dto.interview.InterviewDto;
import com.jobtrack.dto.interview.UpdateInterviewRequest;
import com.jobtrack.entity.Application;
import com.jobtrack.entity.Interview;
import com.jobtrack.entity.User;
import com.jobtrack.entity.enums.*;
import com.jobtrack.exception.BadRequestException;
import com.jobtrack.exception.ForbiddenException;
import com.jobtrack.exception.ResourceNotFoundException;
import com.jobtrack.mapper.InterviewMapper;
import com.jobtrack.repository.ApplicationRepository;
import com.jobtrack.repository.InterviewRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.format.DateTimeFormatter;

@Service
@RequiredArgsConstructor
public class InterviewService {

    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("MMM dd, yyyy 'at' hh:mm a");

    private final InterviewRepository interviewRepository;
    private final ApplicationRepository applicationRepository;
    private final NotificationService notificationService;
    private final InterviewMapper interviewMapper;

    @Transactional
    public InterviewDto scheduleInterview(CreateInterviewRequest request, User currentUser) {
        Application app = applicationRepository.findById(request.getApplicationId())
                .orElseThrow(() -> new ResourceNotFoundException("Application not found."));

        boolean isAdmin = currentUser.getRole() == Role.ADMIN;
        boolean isOwner = currentUser.getRole() == Role.RECRUITER
                && app.getJob().getRecruiter().getUser().getId().equals(currentUser.getId());
        if (!isAdmin && !isOwner) {
            throw new ForbiddenException("You do not have permission to schedule interviews for this application.");
        }

        if (request.getMode() == InterviewMode.ONLINE
                && (request.getMeetingLink() == null || request.getMeetingLink().isBlank())) {
            throw new BadRequestException("Meeting link is required for online interviews.");
        }

        Interview interview = Interview.builder()
                .application(app)
                .title(request.getTitle().trim())
                .scheduledAt(request.getScheduledAt())
                .durationMinutes(request.getDurationMinutes() != null ? request.getDurationMinutes() : 45)
                .mode(request.getMode())
                .meetingLink(request.getMeetingLink() != null ? request.getMeetingLink().trim() : null)
                .location(request.getLocation() != null ? request.getLocation().trim() : null)
                .instructions(request.getInstructions() != null ? request.getInstructions().trim() : null)
                .status(InterviewStatus.SCHEDULED)
                .reminderSent(false)
                .build();

        if (app.getStatus() == ApplicationStatus.APPLIED || app.getStatus() == ApplicationStatus.UNDER_REVIEW) {
            app.setStatus(ApplicationStatus.SHORTLISTED);
            applicationRepository.save(app);
        }

        Interview saved = interviewRepository.save(interview);

        notificationService.create(
                app.getStudent().getUser(),
                NotificationType.INTERVIEW_SCHEDULED,
                "Interview Scheduled: " + saved.getTitle(),
                "Your interview for \"" + app.getJob().getTitle() + "\" at " + app.getJob().getCompany().getName()
                        + " is scheduled for " + saved.getScheduledAt().format(FMT) + ".",
                "INTERVIEW",
                saved.getId(),
                true
        );

        return interviewMapper.toDto(saved);
    }

    @Transactional(readOnly = true)
    public PageResponse<InterviewDto> getMyInterviews(User currentUser, int page, int size) {
        PageRequest pageRequest = PageRequest.of(Math.max(page, 0), Math.min(Math.max(size, 1), 50));
        Page<Interview> result;
        if (currentUser.getRole() == Role.STUDENT) {
            result = interviewRepository.findByStudentUserId(currentUser.getId(), pageRequest);
        } else if (currentUser.getRole() == Role.RECRUITER) {
            result = interviewRepository.findByRecruiterUserId(currentUser.getId(), pageRequest);
        } else {
            result = interviewRepository.findAll(pageRequest);
        }
        return PageResponse.from(result.map(interviewMapper::toDto));
    }

    @Transactional
    public InterviewDto updateInterview(Long id, UpdateInterviewRequest request, User currentUser) {
        Interview interview = interviewRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Interview not found."));
        boolean isAdmin = currentUser.getRole() == Role.ADMIN;
        boolean isOwner = currentUser.getRole() == Role.RECRUITER
                && interview.getApplication().getJob().getRecruiter().getUser().getId().equals(currentUser.getId());
        if (!isAdmin && !isOwner) {
            throw new ForbiddenException("You do not have permission to update this interview.");
        }

        if (request.getTitle() != null && !request.getTitle().isBlank()) {
            interview.setTitle(request.getTitle().trim());
        }
        if (request.getScheduledAt() != null) {
            if (!request.getScheduledAt().equals(interview.getScheduledAt())) {
                interview.setScheduledAt(request.getScheduledAt());
                interview.setReminderSent(false);
                if (request.getStatus() == null) {
                    interview.setStatus(InterviewStatus.RESCHEDULED);
                }
            }
        }
        if (request.getDurationMinutes() != null) interview.setDurationMinutes(request.getDurationMinutes());
        if (request.getMode() != null) interview.setMode(request.getMode());
        if (request.getMeetingLink() != null) interview.setMeetingLink(request.getMeetingLink().trim());
        if (request.getLocation() != null) interview.setLocation(request.getLocation().trim());
        if (request.getInstructions() != null) interview.setInstructions(request.getInstructions().trim());
        if (request.getStatus() != null) interview.setStatus(request.getStatus());

        Interview saved = interviewRepository.save(interview);

        notificationService.create(
                saved.getApplication().getStudent().getUser(),
                NotificationType.INTERVIEW_UPDATED,
                "Interview Updated: " + saved.getTitle(),
                "Your interview for \"" + saved.getApplication().getJob().getTitle() + "\" has been updated ("
                        + saved.getStatus().name() + ", scheduled for " + saved.getScheduledAt().format(FMT) + ").",
                "INTERVIEW",
                saved.getId(),
                true
        );

        return interviewMapper.toDto(saved);
    }
}
