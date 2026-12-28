package com.jobtrack.controller;

import com.jobtrack.dto.admin.*;
import com.jobtrack.dto.application.ApplicationDto;
import com.jobtrack.dto.common.ApiResponse;
import com.jobtrack.dto.common.PageResponse;
import com.jobtrack.dto.job.JobDto;
import com.jobtrack.dto.job.JobReportDto;
import com.jobtrack.entity.enums.*;
import com.jobtrack.service.AdminService;
import com.jobtrack.service.CurrentUserService;
import com.jobtrack.service.JobService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin")
@PreAuthorize("hasRole('ADMIN')")
@RequiredArgsConstructor
@Tag(name = "Admin", description = "Administrator dashboard, moderation, user management, and analytics")
public class AdminController {

    private final AdminService adminService;
    private final JobService jobService;
    private final CurrentUserService currentUserService;

    @GetMapping("/dashboard")
    @Operation(summary = "Get admin dashboard overview")
    public ResponseEntity<ApiResponse<AdminDashboardDto>> getDashboard() {
        return ResponseEntity.ok(ApiResponse.ok(adminService.getDashboard()));
    }

    @GetMapping("/users")
    @Operation(summary = "List and filter all users")
    public ResponseEntity<ApiResponse<PageResponse<AdminUserDto>>> getUsers(
            @RequestParam(required = false) Role role,
            @RequestParam(required = false) AccountStatus status,
            @RequestParam(required = false) String search,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(ApiResponse.ok(adminService.getUsers(role, status, search, page, size)));
    }

    @PatchMapping("/users/{id}/status")
    @Operation(summary = "Approve, activate, reject, or deactivate a user account")
    public ResponseEntity<ApiResponse<AdminUserDto>> updateUserStatus(
            @PathVariable Long id,
            @Valid @RequestBody UpdateUserStatusRequest request) {
        return ResponseEntity.ok(ApiResponse.ok("User account status updated.",
                adminService.updateUserStatus(id, request.getStatus(), currentUserService.getCurrentUser())));
    }

    @GetMapping("/jobs")
    @Operation(summary = "List all jobs across the platform for moderation")
    public ResponseEntity<ApiResponse<PageResponse<JobDto>>> getJobs(
            @RequestParam(required = false) JobStatus status,
            @RequestParam(required = false) String search,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(ApiResponse.ok(adminService.getAllJobs(status, search, page, size)));
    }

    @PatchMapping("/jobs/{id}/status")
    @Operation(summary = "Update a job posting status (ACTIVE, CLOSED, FLAGGED, REMOVED)")
    public ResponseEntity<ApiResponse<JobDto>> updateJobStatus(
            @PathVariable Long id,
            @RequestParam JobStatus status) {
        return ResponseEntity.ok(ApiResponse.ok("Job status updated.", adminService.updateJobStatus(id, status)));
    }

    @DeleteMapping("/jobs/{id}")
    @Operation(summary = "Permanently delete a job listing")
    public ResponseEntity<ApiResponse<Void>> deleteJob(@PathVariable Long id) {
        jobService.deleteJob(id, currentUserService.getCurrentUser());
        return ResponseEntity.ok(ApiResponse.okMessage("Job listing removed."));
    }

    @GetMapping("/applications")
    @Operation(summary = "Monitor all applications across the platform")
    public ResponseEntity<ApiResponse<PageResponse<ApplicationDto>>> getApplications(
            @RequestParam(required = false) ApplicationStatus status,
            @RequestParam(required = false) String search,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(ApiResponse.ok(adminService.getAllApplications(status, search, page, size)));
    }

    @GetMapping("/reports")
    @Operation(summary = "List reported job listings")
    public ResponseEntity<ApiResponse<PageResponse<JobReportDto>>> getReports(
            @RequestParam(required = false) ReportStatus status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(ApiResponse.ok(adminService.getReports(status, page, size)));
    }

    @PatchMapping("/reports/{id}/resolve")
    @Operation(summary = "Resolve or dismiss a job report")
    public ResponseEntity<ApiResponse<JobReportDto>> resolveReport(
            @PathVariable Long id,
            @Valid @RequestBody ResolveReportRequest request) {
        return ResponseEntity.ok(ApiResponse.ok("Report updated.", adminService.resolveReport(id, request)));
    }

    @GetMapping("/analytics")
    @Operation(summary = "Get platform-wide analytics and metrics")
    public ResponseEntity<ApiResponse<AdminAnalyticsDto>> getAnalytics() {
        return ResponseEntity.ok(ApiResponse.ok(adminService.getAnalytics()));
    }
}
