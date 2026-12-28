package com.jobtrack.dto.job;

import com.jobtrack.entity.enums.JobStatus;
import com.jobtrack.entity.enums.ReportStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class JobReportDto {
    private Long id;
    private Long jobId;
    private String jobTitle;
    private String companyName;
    private JobStatus jobStatus;
    private Long reporterId;
    private String reporterName;
    private String reporterEmail;
    private String reason;
    private String details;
    private ReportStatus status;
    private String adminNotes;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
