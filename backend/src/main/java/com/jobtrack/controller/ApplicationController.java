package com.jobtrack.controller;

import com.jobtrack.dto.application.ApplicationDto;
import com.jobtrack.dto.application.ApplyJobRequest;
import com.jobtrack.dto.application.UpdateApplicationStatusRequest;
import com.jobtrack.dto.common.ApiResponse;
import com.jobtrack.dto.common.PageResponse;
import com.jobtrack.entity.enums.ApplicationStatus;
import com.jobtrack.service.ApplicationService;
import com.jobtrack.service.CurrentUserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
@Tag(name = "Applications", description = "Apply for jobs and manage candidate applications")
public class ApplicationController {

    private final ApplicationService applicationService;
    private final CurrentUserService currentUserService;

    @PostMapping("/jobs/{id}/apply")
    @PreAuthorize("hasRole('STUDENT')")
    @Operation(summary = "Apply for a job listing")
    public ResponseEntity<ApiResponse<ApplicationDto>> applyForJob(
            @PathVariable Long id,
            @Valid @RequestBody(required = false) ApplyJobRequest request) {
        ApplicationDto dto = applicationService.applyForJob(id, request, currentUserService.getCurrentUser());
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Application submitted successfully.", dto));
    }

    @GetMapping("/applications/me")
    @PreAuthorize("hasRole('STUDENT')")
    @Operation(summary = "List applications submitted by the current student")
    public ResponseEntity<ApiResponse<PageResponse<ApplicationDto>>> getMyApplications(
            @RequestParam(required = false) ApplicationStatus status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(ApiResponse.ok(
                applicationService.getMyApplications(currentUserService.getCurrentUser(), status, page, size)));
    }

    @GetMapping("/jobs/{id}/applications")
    @PreAuthorize("hasAnyRole('RECRUITER', 'ADMIN')")
    @Operation(summary = "List applicants for a specific job listing")
    public ResponseEntity<ApiResponse<PageResponse<ApplicationDto>>> getJobApplications(
            @PathVariable Long id,
            @RequestParam(required = false) String search,
            @RequestParam(required = false) ApplicationStatus status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(ApiResponse.ok(applicationService.getApplicationsForJob(
                id, search, status, page, size, currentUserService.getCurrentUser())));
    }

    @GetMapping("/applications/{id}")
    @Operation(summary = "Get details of a single application")
    public ResponseEntity<ApiResponse<ApplicationDto>> getApplicationById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.ok(
                applicationService.getApplicationById(id, currentUserService.getCurrentUser())));
    }

    @PatchMapping("/applications/{id}/status")
    @PreAuthorize("hasAnyRole('RECRUITER', 'ADMIN')")
    @Operation(summary = "Update the status of an application")
    public ResponseEntity<ApiResponse<ApplicationDto>> updateStatus(
            @PathVariable Long id,
            @Valid @RequestBody UpdateApplicationStatusRequest request) {
        return ResponseEntity.ok(ApiResponse.ok("Application status updated.",
                applicationService.updateStatus(id, request, currentUserService.getCurrentUser())));
    }
}
