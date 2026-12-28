package com.jobtrack.dto.interview;

import com.jobtrack.entity.enums.InterviewMode;
import com.jobtrack.entity.enums.InterviewStatus;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class UpdateInterviewRequest {

    @Size(max = 160)
    private String title;

    private LocalDateTime scheduledAt;

    @Min(15)
    @Max(240)
    private Integer durationMinutes;

    private InterviewMode mode;

    @Size(max = 500)
    private String meetingLink;

    @Size(max = 255)
    private String location;

    @Size(max = 2000)
    private String instructions;

    private InterviewStatus status;
}
