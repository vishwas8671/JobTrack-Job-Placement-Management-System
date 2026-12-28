package com.jobtrack.controller;

import com.jobtrack.dto.application.ApplicationDto;
import com.jobtrack.dto.common.ApiResponse;
import com.jobtrack.dto.common.PageResponse;
import com.jobtrack.dto.recruiter.RecruiterDashboardDto;
import com.jobtrack.dto.recruiter.RecruiterProfileDto;
import com.jobtrack.dto.recruiter.RecruiterProfileUpdateRequest;
import com.jobtrack.entity.enums.ApplicationStatus;
import com.jobtrack.service.CurrentUserService;
import com.jobtrack.service.RecruiterService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/recruiters")
@PreAuthorize("hasRole('RECRUITER')")
@RequiredArgsConstructor
@Tag(name = "Recruiters", description = "Recruiter/company profile, dashboard, and applicant management")
public class RecruiterController {

    private final RecruiterService recruiterService;
    private final CurrentUserService currentUserService;

    @GetMapping("/profile")
    @Operation(summary = "Get current recruiter and company profile")
    public ResponseEntity<ApiResponse<RecruiterProfileDto>> getMyProfile() {
        return ResponseEntity.ok(ApiResponse.ok(
                recruiterService.getProfile(currentUserService.getCurrentUserDetails().getId())));
    }

    @PutMapping("/profile")
    @Operation(summary = "Update recruiter and company profile")
    public ResponseEntity<ApiResponse<RecruiterProfileDto>> updateMyProfile(
            @Valid @RequestBody RecruiterProfileUpdateRequest request) {
        return ResponseEntity.ok(ApiResponse.ok("Recruiter profile updated successfully.",
                recruiterService.updateProfile(currentUserService.getCurrentUserDetails().getId(), request)));
    }

    @GetMapping("/dashboard")
    @Operation(summary = "Get recruiter recruitment dashboard statistics")
    public ResponseEntity<ApiResponse<RecruiterDashboardDto>> getDashboard() {
        return ResponseEntity.ok(ApiResponse.ok(
                recruiterService.getDashboard(currentUserService.getCurrentUserDetails().getId())));
    }

    @GetMapping("/applications")
    @Operation(summary = "List and filter all applicants across the recruiter's jobs")
    public ResponseEntity<ApiResponse<PageResponse<ApplicationDto>>> getAllApplicants(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) ApplicationStatus status,
            @RequestParam(required = false) Long jobId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(ApiResponse.ok(recruiterService.getAllApplicants(
                currentUserService.getCurrentUserDetails().getId(), search, status, jobId, page, size)));
    }
}
