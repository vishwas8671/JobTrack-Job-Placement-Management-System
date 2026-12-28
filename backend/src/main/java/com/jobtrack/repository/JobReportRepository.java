package com.jobtrack.repository;

import com.jobtrack.entity.JobReport;
import com.jobtrack.entity.enums.ReportStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface JobReportRepository extends JpaRepository<JobReport, Long> {
    Page<JobReport> findByStatusOrderByCreatedAtDesc(ReportStatus status, Pageable pageable);
    Page<JobReport> findAllByOrderByCreatedAtDesc(Pageable pageable);
    long countByStatus(ReportStatus status);
    boolean existsByJobIdAndReporterIdAndStatus(Long jobId, Long reporterId, ReportStatus status);
}
