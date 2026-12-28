package com.jobtrack.service;

import com.jobtrack.dto.admin.CategoryCount;
import com.jobtrack.dto.student.ResumeDto;
import com.jobtrack.dto.student.StudentDashboardDto;
import com.jobtrack.dto.student.StudentProfileDto;
import com.jobtrack.dto.student.StudentProfileUpdateRequest;
import com.jobtrack.entity.Application;
import com.jobtrack.entity.Resume;
import com.jobtrack.entity.StudentProfile;
import com.jobtrack.entity.User;
import com.jobtrack.entity.enums.ApplicationStatus;
import com.jobtrack.entity.enums.JobStatus;
import com.jobtrack.entity.enums.Role;
import com.jobtrack.exception.ForbiddenException;
import com.jobtrack.exception.ResourceNotFoundException;
import com.jobtrack.mapper.ApplicationMapper;
import com.jobtrack.mapper.InterviewMapper;
import com.jobtrack.mapper.ProfileMapper;
import com.jobtrack.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class StudentService {

    private final StudentProfileRepository studentProfileRepository;
    private final UserRepository userRepository;
    private final ResumeRepository resumeRepository;
    private final ApplicationRepository applicationRepository;
    private final InterviewRepository interviewRepository;
    private final JobRepository jobRepository;
    private final FileStorageService fileStorageService;
    private final ProfileMapper profileMapper;
    private final ApplicationMapper applicationMapper;
    private final InterviewMapper interviewMapper;

    @Transactional(readOnly = true)
    public StudentProfileDto getProfileByUserId(Long userId) {
        StudentProfile profile = getOrThrowByUserId(userId);
        List<Resume> resumes = resumeRepository.findByStudentProfileIdOrderByCreatedAtDesc(profile.getId());
        return profileMapper.toStudentProfileDto(profile, resumes);
    }

    @Transactional(readOnly = true)
    public StudentProfileDto getProfileForViewer(Long studentProfileId, User viewer) {
        StudentProfile profile = studentProfileRepository.findById(studentProfileId)
                .orElseThrow(() -> new ResourceNotFoundException("Student profile not found."));
        if (viewer.getRole() == Role.STUDENT && !profile.getUser().getId().equals(viewer.getId())) {
            throw new ForbiddenException("You cannot view another student's profile.");
        }
        if (viewer.getRole() == Role.RECRUITER
                && !applicationRepository.existsByStudentIdAndRecruiterUserId(studentProfileId, viewer.getId())) {
            throw new ForbiddenException("You can only view profiles of candidates who applied to your jobs.");
        }
        List<Resume> resumes = resumeRepository.findByStudentProfileIdOrderByCreatedAtDesc(profile.getId());
        return profileMapper.toStudentProfileDto(profile, resumes);
    }

    @Transactional
    public StudentProfileDto updateProfile(Long userId, StudentProfileUpdateRequest request) {
        StudentProfile profile = getOrThrowByUserId(userId);
        User user = profile.getUser();

        if (request.getFullName() != null && !request.getFullName().isBlank()) {
            user.setFullName(request.getFullName().trim());
        }
        if (request.getPhone() != null) user.setPhone(request.getPhone().trim());
        if (request.getRollNumber() != null) profile.setRollNumber(request.getRollNumber().trim());
        if (request.getCollege() != null) profile.setCollege(request.getCollege().trim());
        if (request.getDegree() != null) profile.setDegree(request.getDegree().trim());
        if (request.getBranch() != null) profile.setBranch(request.getBranch().trim());
        if (request.getGraduationYear() != null) profile.setGraduationYear(request.getGraduationYear());
        if (request.getCgpa() != null) profile.setCgpa(request.getCgpa());
        if (request.getLocation() != null) profile.setLocation(request.getLocation().trim());
        if (request.getBio() != null) profile.setBio(request.getBio().trim());
        if (request.getLinkedinUrl() != null) profile.setLinkedinUrl(request.getLinkedinUrl().trim());
        if (request.getGithubUrl() != null) profile.setGithubUrl(request.getGithubUrl().trim());
        if (request.getPortfolioUrl() != null) profile.setPortfolioUrl(request.getPortfolioUrl().trim());
        if (request.getSkills() != null) {
            Set<String> cleaned = request.getSkills().stream()
                    .filter(Objects::nonNull)
                    .map(String::trim)
                    .filter(s -> !s.isEmpty())
                    .collect(Collectors.toSet());
            profile.setSkills(cleaned);
        }

        userRepository.save(user);
        StudentProfile saved = studentProfileRepository.save(profile);
        List<Resume> resumes = resumeRepository.findByStudentProfileIdOrderByCreatedAtDesc(saved.getId());
        return profileMapper.toStudentProfileDto(saved, resumes);
    }

    @Transactional
    public ResumeDto uploadResume(Long userId, MultipartFile file) {
        StudentProfile profile = getOrThrowByUserId(userId);
        FileStorageService.StoredFile stored = fileStorageService.storePdf(file);

        Resume resume = Resume.builder()
                .studentProfile(profile)
                .originalFilename(stored.originalFilename())
                .storedFilename(stored.storedFilename())
                .contentType(stored.contentType())
                .fileSize(stored.fileSize())
                .storagePath(stored.storagePath())
                .build();
        Resume saved = resumeRepository.save(resume);

        profile.setActiveResume(saved);
        studentProfileRepository.save(profile);

        return profileMapper.toResumeDto(saved, saved.getId());
    }

    @Transactional(readOnly = true)
    public List<ResumeDto> getResumes(Long userId) {
        StudentProfile profile = getOrThrowByUserId(userId);
        Long activeId = profile.getActiveResume() != null ? profile.getActiveResume().getId() : null;
        return resumeRepository.findByStudentProfileIdOrderByCreatedAtDesc(profile.getId()).stream()
                .map(r -> profileMapper.toResumeDto(r, activeId))
                .toList();
    }

    @Transactional
    public ResumeDto setActiveResume(Long userId, Long resumeId) {
        StudentProfile profile = getOrThrowByUserId(userId);
        Resume resume = resumeRepository.findByIdAndStudentProfileId(resumeId, profile.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Resume not found."));
        profile.setActiveResume(resume);
        studentProfileRepository.save(profile);
        return profileMapper.toResumeDto(resume, resume.getId());
    }

    @Transactional
    public void deleteResume(Long userId, Long resumeId) {
        StudentProfile profile = getOrThrowByUserId(userId);
        Resume resume = resumeRepository.findByIdAndStudentProfileId(resumeId, profile.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Resume not found."));

        // Detach from any applications so historical applications stay intact
        List<Application> linkedApps = applicationRepository.findByResumeId(resumeId);
        for (Application app : linkedApps) {
            app.setResume(null);
        }
        if (!linkedApps.isEmpty()) {
            applicationRepository.saveAll(linkedApps);
        }

        if (profile.getActiveResume() != null && profile.getActiveResume().getId().equals(resumeId)) {
            profile.setActiveResume(null);
            studentProfileRepository.save(profile);
        }

        String storedFilename = resume.getStoredFilename();
        resumeRepository.delete(resume);
        fileStorageService.deleteQuietly(storedFilename);
    }

    @Transactional(readOnly = true)
    public ResumeDownload downloadResume(Long resumeId, User viewer) {
        Resume resume = resumeRepository.findById(resumeId)
                .orElseThrow(() -> new ResourceNotFoundException("Resume not found."));

        boolean allowed = viewer.getRole() == Role.ADMIN
                || resume.getStudentProfile().getUser().getId().equals(viewer.getId())
                || (viewer.getRole() == Role.RECRUITER
                && applicationRepository.existsByResumeIdAndRecruiterUserId(resumeId, viewer.getId()));

        if (!allowed) {
            throw new ForbiddenException("You do not have permission to download this resume.");
        }

        Resource resource = fileStorageService.loadAsResource(resume.getStoredFilename());
        return new ResumeDownload(resource, resume.getOriginalFilename(), resume.getContentType());
    }

    @Transactional(readOnly = true)
    public StudentDashboardDto getDashboard(Long userId) {
        StudentProfile profile = getOrThrowByUserId(userId);
        Long studentId = profile.getId();

        Map<ApplicationStatus, Long> counts = new EnumMap<>(ApplicationStatus.class);
        for (ApplicationStatus s : ApplicationStatus.values()) {
            counts.put(s, 0L);
        }
        for (Object[] row : applicationRepository.countApplicationsByStatusForStudent(studentId)) {
            counts.put((ApplicationStatus) row[0], (Long) row[1]);
        }

        List<CategoryCount> breakdown = counts.entrySet().stream()
                .map(e -> CategoryCount.builder().label(e.getKey().name()).count(e.getValue()).build())
                .toList();

        var recentApps = applicationRepository.findByStudentId(
                studentId, PageRequest.of(0, 5, Sort.by(Sort.Direction.DESC, "createdAt")))
                .map(applicationMapper::toDto).getContent();

        var nextInterviews = interviewRepository.findByStudentUserId(userId, PageRequest.of(0, 5))
                .map(interviewMapper::toDto).getContent();

        return StudentDashboardDto.builder()
                .totalApplications(applicationRepository.countByStudentId(studentId))
                .appliedCount(counts.get(ApplicationStatus.APPLIED))
                .underReviewCount(counts.get(ApplicationStatus.UNDER_REVIEW))
                .shortlistedCount(counts.get(ApplicationStatus.SHORTLISTED))
                .selectedCount(counts.get(ApplicationStatus.SELECTED))
                .rejectedCount(counts.get(ApplicationStatus.REJECTED))
                .upcomingInterviews(interviewRepository.countUpcomingForStudent(studentId, LocalDateTime.now()))
                .availableJobs(jobRepository.countByStatusAndApplicationDeadlineGreaterThanEqual(JobStatus.ACTIVE, LocalDate.now()))
                .profileCompletion(profileMapper.calculateCompletion(profile))
                .hasResume(profile.getActiveResume() != null)
                .statusBreakdown(breakdown)
                .recentApplications(recentApps)
                .nextInterviews(nextInterviews)
                .build();
    }

    public StudentProfile getOrThrowByUserId(Long userId) {
        return studentProfileRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Student profile not found."));
    }

    public record ResumeDownload(Resource resource, String filename, String contentType) {}
}
