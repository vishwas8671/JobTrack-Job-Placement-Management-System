package com.jobtrack.controller;

import com.jobtrack.dto.common.ApiResponse;
import com.jobtrack.dto.common.PageResponse;
import com.jobtrack.dto.job.*;
import com.jobtrack.entity.User;
import com.jobtrack.repository.UserRepository;
import com.jobtrack.service.CurrentUserService;
import com.jobtrack.service.JobService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;

@RestController
@RequestMapping("/api/jobs")
@RequiredArgsConstructor
@Tag(name = "Jobs", description = "Browse, search, create, update, delete, and report job listings")
public class JobController {

    private final JobService jobService;
    private final CurrentUserService currentUserService;
    private final UserRepository userRepository;

    @GetMapping
    @Operation(summary = "Browse and filter active job listings with pagination and sorting")
    public ResponseEntity<ApiResponse<PageResponse<JobDto>>> browseJobs(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String company,
            @RequestParam(required = false) String location,
            @RequestParam(required = false) String employmentType,
            @RequestParam(required = false) String workMode,
            @RequestParam(required = false) BigDecimal studentCgpa,
            @RequestParam(defaultValue = "false") boolean includeExpired,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "9") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir) {
        User currentUser = resolveOptionalUser();
        return ResponseEntity.ok(ApiResponse.ok(jobService.browseJobs(
                search, company, location, employmentType, workMode, studentCgpa,
                includeExpired, page, size, sortBy, sortDir, currentUser)));
    }

    @GetMapping("/mine")
    @PreAuthorize("hasRole('RECRUITER')")
    @Operation(summary = "Get jobs posted by the currently logged-in recruiter")
    public ResponseEntity<ApiResponse<PageResponse<JobDto>>> getMyJobs(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(ApiResponse.ok(jobService.getMyRecruiterJobs(currentUserService.getCurrentUser(), page, size)));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get job details by ID")
    public ResponseEntity<ApiResponse<JobDto>> getJobById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.ok(jobService.getJobById(id, resolveOptionalUser())));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('RECRUITER', 'ADMIN')")
    @Operation(summary = "Create a new job posting")
    public ResponseEntity<ApiResponse<JobDto>> createJob(@Valid @RequestBody JobCreateRequest request) {
        JobDto created = jobService.createJob(request, currentUserService.getCurrentUser());
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Job posted successfully.", created));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('RECRUITER', 'ADMIN')")
    @Operation(summary = "Update an existing job posting")
    public ResponseEntity<ApiResponse<JobDto>> updateJob(@PathVariable Long id,
                                                         @Valid @RequestBody JobUpdateRequest request) {
        return ResponseEntity.ok(ApiResponse.ok("Job updated successfully.",
                jobService.updateJob(id, request, currentUserService.getCurrentUser())));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('RECRUITER', 'ADMIN')")
    @Operation(summary = "Delete (or close if applicants exist) a job posting")
    public ResponseEntity<ApiResponse<Void>> deleteJob(@PathVariable Long id) {
        jobService.deleteJob(id, currentUserService.getCurrentUser());
        return ResponseEntity.ok(ApiResponse.okMessage("Job listing deleted or closed successfully."));
    }

    @PostMapping("/{id}/report")
    @PreAuthorize("hasAnyRole('STUDENT', 'RECRUITER')")
    @Operation(summary = "Report an inappropriate or misleading job listing")
    public ResponseEntity<ApiResponse<JobReportDto>> reportJob(@PathVariable Long id,
                                                               @Valid @RequestBody JobReportRequest request) {
        JobReportDto report = jobService.reportJob(id, request, currentUserService.getCurrentUser());
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Job report submitted for administrator review.", report));
    }

    private User resolveOptionalUser() {
        return currentUserService.getCurrentUserDetailsOptional()
                .flatMap(d -> userRepository.findById(d.getId()))
                .orElse(null);
    }
}
