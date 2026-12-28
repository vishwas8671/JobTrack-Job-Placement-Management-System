package com.jobtrack.controller;

import com.jobtrack.dto.common.ApiResponse;
import com.jobtrack.dto.common.PageResponse;
import com.jobtrack.dto.interview.CreateInterviewRequest;
import com.jobtrack.dto.interview.InterviewDto;
import com.jobtrack.dto.interview.UpdateInterviewRequest;
import com.jobtrack.service.CurrentUserService;
import com.jobtrack.service.InterviewService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/interviews")
@RequiredArgsConstructor
@Tag(name = "Interviews", description = "Schedule, list, and manage interviews")
public class InterviewController {

    private final InterviewService interviewService;
    private final CurrentUserService currentUserService;

    @PostMapping
    @PreAuthorize("hasAnyRole('RECRUITER', 'ADMIN')")
    @Operation(summary = "Schedule an interview for an application")
    public ResponseEntity<ApiResponse<InterviewDto>> scheduleInterview(
            @Valid @RequestBody CreateInterviewRequest request) {
        InterviewDto created = interviewService.scheduleInterview(request, currentUserService.getCurrentUser());
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Interview scheduled successfully.", created));
    }

    @GetMapping("/me")
    @Operation(summary = "List interviews for the authenticated user")
    public ResponseEntity<ApiResponse<PageResponse<InterviewDto>>> getMyInterviews(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(ApiResponse.ok(
                interviewService.getMyInterviews(currentUserService.getCurrentUser(), page, size)));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('RECRUITER', 'ADMIN')")
    @Operation(summary = "Update or reschedule an interview")
    public ResponseEntity<ApiResponse<InterviewDto>> updateInterview(
            @PathVariable Long id,
            @Valid @RequestBody UpdateInterviewRequest request) {
        return ResponseEntity.ok(ApiResponse.ok("Interview updated successfully.",
                interviewService.updateInterview(id, request, currentUserService.getCurrentUser())));
    }
}
