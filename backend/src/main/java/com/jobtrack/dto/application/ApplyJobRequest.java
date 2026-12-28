package com.jobtrack.dto.application;

import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class ApplyJobRequest {
    private Long resumeId;

    @Size(max = 3000, message = "Cover letter must not exceed 3000 characters")
    private String coverLetter;
}
