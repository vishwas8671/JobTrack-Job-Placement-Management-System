package com.jobtrack.dto.admin;

import com.jobtrack.entity.enums.ReportStatus;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class ResolveReportRequest {
    @NotNull(message = "Report status is required")
    private ReportStatus status;

    @Size(max = 1500)
    private String adminNotes;

    private boolean removeJob;
}
