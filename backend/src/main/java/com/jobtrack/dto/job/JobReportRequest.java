package com.jobtrack.dto.job;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class JobReportRequest {

    @NotBlank(message = "Reason is required")
    @Size(max = 120)
    private String reason;

    @Size(max = 1500)
    private String details;
}
