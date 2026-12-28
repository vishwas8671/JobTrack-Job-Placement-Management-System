package com.jobtrack;

import com.jobtrack.dto.application.ApplicationDto;
import com.jobtrack.dto.application.ApplyJobRequest;
import com.jobtrack.dto.application.UpdateApplicationStatusRequest;
import com.jobtrack.entity.*;
import com.jobtrack.entity.enums.ApplicationStatus;
import com.jobtrack.entity.enums.JobStatus;
import com.jobtrack.entity.enums.NotificationType;
import com.jobtrack.entity.enums.Role;
import com.jobtrack.exception.BadRequestException;
import com.jobtrack.exception.DuplicateResourceException;
import com.jobtrack.mapper.ApplicationMapper;
import com.jobtrack.repository.ApplicationRepository;
import com.jobtrack.repository.JobRepository;
import com.jobtrack.repository.ResumeRepository;
import com.jobtrack.repository.StudentProfileRepository;
import com.jobtrack.service.ApplicationService;
import com.jobtrack.service.NotificationService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ApplicationServiceTest {

    @Mock private ApplicationRepository applicationRepository;
    @Mock private JobRepository jobRepository;
    @Mock private StudentProfileRepository studentProfileRepository;
    @Mock private ResumeRepository resumeRepository;
    @Mock private NotificationService notificationService;
    @Spy private ApplicationMapper applicationMapper = new ApplicationMapper();

    @InjectMocks private ApplicationService applicationService;

    private Job activeJob(LocalDate deadline, BigDecimal minCgpa) {
        User recruiterUser = User.builder().id(20L).fullName("Recruiter").email("rec@c.com").role(Role.RECRUITER).build();
        RecruiterProfile recruiter = RecruiterProfile.builder().id(2L).user(recruiterUser).build();
        Company company = Company.builder().id(1L).name("Apex Cloud").build();
        return Job.builder()
                .id(100L)
                .title("SDE")
                .company(company)
                .recruiter(recruiter)
                .status(JobStatus.ACTIVE)
                .applicationDeadline(deadline)
                .minCgpa(minCgpa)
                .build();
    }

    @Test
    void applyForJob_success() {
        User studentUser = User.builder().id(1L).fullName("Aarav").email("a@s.com").role(Role.STUDENT).build();
        Resume resume = Resume.builder().id(50L).originalFilename("aarav.pdf").build();
        StudentProfile student = StudentProfile.builder().id(10L).user(studentUser).cgpa(new BigDecimal("8.5")).activeResume(resume).build();
        Job job = activeJob(LocalDate.now().plusDays(10), new BigDecimal("7.0"));

        when(jobRepository.findById(100L)).thenReturn(Optional.of(job));
        when(studentProfileRepository.findByUserId(1L)).thenReturn(Optional.of(student));
        when(applicationRepository.existsByJobIdAndStudentId(100L, 10L)).thenReturn(false);
        when(applicationRepository.save(any(Application.class))).thenAnswer(inv -> {
            Application a = inv.getArgument(0);
            a.setId(500L);
            return a;
        });

        ApplicationDto dto = applicationService.applyForJob(100L, new ApplyJobRequest(), studentUser);

        assertThat(dto.getId()).isEqualTo(500L);
        assertThat(dto.getStatus()).isEqualTo(ApplicationStatus.APPLIED);
        verify(notificationService).create(eq(studentUser), eq(NotificationType.APPLICATION_SUBMITTED), any(), any(), any(), eq(500L), eq(true));
    }

    @Test
    void applyForJob_duplicate_throwsConflict() {
        User studentUser = User.builder().id(1L).role(Role.STUDENT).build();
        StudentProfile student = StudentProfile.builder().id(10L).user(studentUser).build();
        Job job = activeJob(LocalDate.now().plusDays(5), null);

        when(jobRepository.findById(100L)).thenReturn(Optional.of(job));
        when(studentProfileRepository.findByUserId(1L)).thenReturn(Optional.of(student));
        when(applicationRepository.existsByJobIdAndStudentId(100L, 10L)).thenReturn(true);

        assertThatThrownBy(() -> applicationService.applyForJob(100L, new ApplyJobRequest(), studentUser))
                .isInstanceOf(DuplicateResourceException.class);
    }

    @Test
    void applyForJob_deadlinePassed_throwsBadRequest() {
        User studentUser = User.builder().id(1L).role(Role.STUDENT).build();
        Job job = activeJob(LocalDate.now().minusDays(1), null);
        when(jobRepository.findById(100L)).thenReturn(Optional.of(job));

        assertThatThrownBy(() -> applicationService.applyForJob(100L, new ApplyJobRequest(), studentUser))
                .isInstanceOf(BadRequestException.class)
                .hasMessageContaining("deadline");
    }

    @Test
    void applyForJob_belowMinCgpa_throwsBadRequest() {
        User studentUser = User.builder().id(1L).role(Role.STUDENT).build();
        StudentProfile student = StudentProfile.builder().id(10L).user(studentUser).cgpa(new BigDecimal("6.2")).build();
        Job job = activeJob(LocalDate.now().plusDays(5), new BigDecimal("7.5"));

        when(jobRepository.findById(100L)).thenReturn(Optional.of(job));
        when(studentProfileRepository.findByUserId(1L)).thenReturn(Optional.of(student));
        when(applicationRepository.existsByJobIdAndStudentId(100L, 10L)).thenReturn(false);

        assertThatThrownBy(() -> applicationService.applyForJob(100L, new ApplyJobRequest(), studentUser))
                .isInstanceOf(BadRequestException.class)
                .hasMessageContaining("CGPA");
    }

    @Test
    void updateStatus_notifiesStudent() {
        Job job = activeJob(LocalDate.now().plusDays(10), null);
        User recruiterUser = job.getRecruiter().getUser();
        User studentUser = User.builder().id(1L).fullName("Aarav").email("a@s.com").role(Role.STUDENT).build();
        Application app = Application.builder()
                .id(500L)
                .job(job)
                .student(StudentProfile.builder().id(10L).user(studentUser).build())
                .status(ApplicationStatus.APPLIED)
                .build();

        when(applicationRepository.findById(500L)).thenReturn(Optional.of(app));
        when(applicationRepository.save(any(Application.class))).thenReturn(app);

        UpdateApplicationStatusRequest req = new UpdateApplicationStatusRequest();
        req.setStatus(ApplicationStatus.SHORTLISTED);
        req.setRecruiterNotes("Great profile");

        ApplicationDto updated = applicationService.updateStatus(500L, req, recruiterUser);

        assertThat(updated.getStatus()).isEqualTo(ApplicationStatus.SHORTLISTED);
        verify(notificationService).create(eq(studentUser), eq(NotificationType.APPLICATION_STATUS_CHANGED), any(), any(), any(), eq(500L), eq(true));
    }
}
