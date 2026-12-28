package com.jobtrack.controller;

import com.jobtrack.dto.common.ApiResponse;
import com.jobtrack.dto.student.ResumeDto;
import com.jobtrack.dto.student.StudentDashboardDto;
import com.jobtrack.dto.student.StudentProfileDto;
import com.jobtrack.dto.student.StudentProfileUpdateRequest;
import com.jobtrack.service.CurrentUserService;
import com.jobtrack.service.StudentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/students")
@RequiredArgsConstructor
@Tag(name = "Students", description = "Student profile, dashboard, and PDF resume management")
public class StudentController {

    private final StudentService studentService;
    private final CurrentUserService currentUserService;

    @GetMapping("/profile")
    @PreAuthorize("hasRole('STUDENT')")
    @Operation(summary = "Get current student profile")
    public ResponseEntity<ApiResponse<StudentProfileDto>> getMyProfile() {
        return ResponseEntity.ok(ApiResponse.ok(
                studentService.getProfileByUserId(currentUserService.getCurrentUserDetails().getId())));
    }

    @PutMapping("/profile")
    @PreAuthorize("hasRole('STUDENT')")
    @Operation(summary = "Update current student profile and skills")
    public ResponseEntity<ApiResponse<StudentProfileDto>> updateMyProfile(
            @Valid @RequestBody StudentProfileUpdateRequest request) {
        return ResponseEntity.ok(ApiResponse.ok("Profile updated successfully.",
                studentService.updateProfile(currentUserService.getCurrentUserDetails().getId(), request)));
    }

    @GetMapping("/dashboard")
    @PreAuthorize("hasRole('STUDENT')")
    @Operation(summary = "Get student dashboard statistics and overview")
    public ResponseEntity<ApiResponse<StudentDashboardDto>> getDashboard() {
        return ResponseEntity.ok(ApiResponse.ok(
                studentService.getDashboard(currentUserService.getCurrentUserDetails().getId())));
    }

    @PostMapping(value = "/resume", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasRole('STUDENT')")
    @Operation(summary = "Upload a PDF resume")
    public ResponseEntity<ApiResponse<ResumeDto>> uploadResume(@RequestParam("file") MultipartFile file) {
        ResumeDto dto = studentService.uploadResume(currentUserService.getCurrentUserDetails().getId(), file);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Resume uploaded successfully.", dto));
    }

    @GetMapping("/resume")
    @PreAuthorize("hasRole('STUDENT')")
    @Operation(summary = "List uploaded resumes for current student")
    public ResponseEntity<ApiResponse<List<ResumeDto>>> listResumes() {
        return ResponseEntity.ok(ApiResponse.ok(
                studentService.getResumes(currentUserService.getCurrentUserDetails().getId())));
    }

    @PatchMapping("/resumes/{resumeId}/active")
    @PreAuthorize("hasRole('STUDENT')")
    @Operation(summary = "Set a resume as the active default resume")
    public ResponseEntity<ApiResponse<ResumeDto>> setActiveResume(@PathVariable Long resumeId) {
        return ResponseEntity.ok(ApiResponse.ok("Active resume updated.",
                studentService.setActiveResume(currentUserService.getCurrentUserDetails().getId(), resumeId)));
    }

    @DeleteMapping("/resumes/{resumeId}")
    @PreAuthorize("hasRole('STUDENT')")
    @Operation(summary = "Delete an uploaded resume")
    public ResponseEntity<ApiResponse<Void>> deleteResume(@PathVariable Long resumeId) {
        studentService.deleteResume(currentUserService.getCurrentUserDetails().getId(), resumeId);
        return ResponseEntity.ok(ApiResponse.okMessage("Resume deleted successfully."));
    }

    @GetMapping("/resumes/{resumeId}/download")
    @Operation(summary = "Download a student resume PDF (authorized student, recruiter of applicant, or admin)")
    public ResponseEntity<Resource> downloadResume(@PathVariable Long resumeId) {
        StudentService.ResumeDownload download = studentService.downloadResume(resumeId, currentUserService.getCurrentUser());
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_PDF)
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + download.filename().replace("\"", "") + "\"")
                .body(download.resource());
    }

    @GetMapping("/{studentProfileId}")
    @PreAuthorize("hasAnyRole('RECRUITER', 'ADMIN')")
    @Operation(summary = "View a student profile (for recruiters viewing their applicants or admins)")
    public ResponseEntity<ApiResponse<StudentProfileDto>> viewStudentProfile(@PathVariable Long studentProfileId) {
        return ResponseEntity.ok(ApiResponse.ok(
                studentService.getProfileForViewer(studentProfileId, currentUserService.getCurrentUser())));
    }
}
