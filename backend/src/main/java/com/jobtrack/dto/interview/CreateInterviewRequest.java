package com.jobtrack.dto.interview;

import com.jobtrack.entity.enums.InterviewMode;
import jakarta.validation.constraints.*;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class CreateInterviewRequest {

    @NotNull(message = "Application ID is required")
    private Long applicationId;

    @NotBlank(message = "Interview title is required")
    @Size(max = 160)
    private String title;

    @NotNull(message = "Interview date and time are required")
    @Future(message = "Interview must be scheduled in the future")
    private LocalDateTime scheduledAt;

    @Min(value = 15, message = "Duration must be at least 15 minutes")
    @Max(value = 240, message = "Duration must not exceed 240 minutes")
    private Integer durationMinutes = 45;

    @NotNull(message = "Interview mode is required")
    private InterviewMode mode = InterviewMode.ONLINE;

    @Size(max = 500)
    private String meetingLink;

    @Size(max = 255)
    private String location;

    @Size(max = 2000)
    private String instructions;
}
