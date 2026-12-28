package com.jobtrack.mapper;

import com.jobtrack.dto.interview.InterviewDto;
import com.jobtrack.entity.Interview;
import org.springframework.stereotype.Component;

@Component
public class InterviewMapper {

    public InterviewDto toDto(Interview interview) {
        return InterviewDto.builder()
                .id(interview.getId())
                .applicationId(interview.getApplication().getId())
                .jobId(interview.getApplication().getJob().getId())
                .jobTitle(interview.getApplication().getJob().getTitle())
                .companyName(interview.getApplication().getJob().getCompany().getName())
                .studentId(interview.getApplication().getStudent().getId())
                .studentName(interview.getApplication().getStudent().getUser().getFullName())
                .studentEmail(interview.getApplication().getStudent().getUser().getEmail())
                .recruiterName(interview.getApplication().getJob().getRecruiter().getUser().getFullName())
                .title(interview.getTitle())
                .scheduledAt(interview.getScheduledAt())
                .durationMinutes(interview.getDurationMinutes())
                .mode(interview.getMode())
                .meetingLink(interview.getMeetingLink())
                .location(interview.getLocation())
                .instructions(interview.getInstructions())
                .status(interview.getStatus())
                .reminderSent(interview.isReminderSent())
                .createdAt(interview.getCreatedAt())
                .updatedAt(interview.getUpdatedAt())
                .build();
    }
}
