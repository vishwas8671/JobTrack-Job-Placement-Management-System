package com.jobtrack.dto.interview;

import com.jobtrack.entity.enums.InterviewMode;
import com.jobtrack.entity.enums.InterviewStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class InterviewDto {
    private Long id;
    private Long applicationId;
    private Long jobId;
    private String jobTitle;
    private String companyName;
    private Long studentId;
    private String studentName;
    private String studentEmail;
    private String recruiterName;
    private String title;
    private LocalDateTime scheduledAt;
    private Integer durationMinutes;
    private InterviewMode mode;
    private String meetingLink;
    private String location;
    private String instructions;
    private InterviewStatus status;
    private boolean reminderSent;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
