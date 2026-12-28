package com.jobtrack;

import com.jobtrack.dto.job.JobCreateRequest;
import com.jobtrack.dto.job.JobDto;
import com.jobtrack.dto.job.JobUpdateRequest;
import com.jobtrack.entity.Company;
import com.jobtrack.entity.Job;
import com.jobtrack.entity.RecruiterProfile;
import com.jobtrack.entity.User;
import com.jobtrack.entity.enums.AccountStatus;
import com.jobtrack.entity.enums.JobStatus;
import com.jobtrack.entity.enums.Role;
import com.jobtrack.exception.BadRequestException;
import com.jobtrack.exception.ForbiddenException;
import com.jobtrack.mapper.JobMapper;
import com.jobtrack.repository.*;
import com.jobtrack.service.JobService;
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
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class JobServiceTest {

    @Mock private JobRepository jobRepository;
    @Mock private RecruiterProfileRepository recruiterProfileRepository;
    @Mock private StudentProfileRepository studentProfileRepository;
    @Mock private ApplicationRepository applicationRepository;
    @Mock private JobReportRepository jobReportRepository;
    @Mock private UserRepository userRepository;
    @Mock private NotificationService notificationService;
    @Spy private JobMapper jobMapper = new JobMapper();

    @InjectMocks private JobService jobService;

    private User activeRecruiterUser(Long id) {
        return User.builder().id(id).fullName("Recruiter").email("r@c.com")
                .role(Role.RECRUITER).status(AccountStatus.ACTIVE).build();
    }

    @Test
    void createJob_successForApprovedRecruiter() {
        User user = activeRecruiterUser(10L);
        Company company = Company.builder().id(1L).name("Apex Cloud").build();
        RecruiterProfile profile = RecruiterProfile.builder().id(5L).user(user).company(company).build();

        JobCreateRequest req = new JobCreateRequest();
        req.setTitle("Java Backend Engineer");
        req.setDescription("Build scalable Spring Boot microservices and REST APIs.");
        req.setLocation("Bengaluru");
        req.setMinSalaryLpa(new BigDecimal("10"));
        req.setMaxSalaryLpa(new BigDecimal("16"));
        req.setApplicationDeadline(LocalDate.now().plusDays(15));
        req.setRequiredSkills(Set.of("Java", "Spring Boot"));

        when(recruiterProfileRepository.findByUserId(10L)).thenReturn(Optional.of(profile));
        when(jobRepository.save(any(Job.class))).thenAnswer(inv -> {
            Job j = inv.getArgument(0);
            j.setId(99L);
            return j;
        });

        JobDto created = jobService.createJob(req, user);

        assertThat(created.getId()).isEqualTo(99L);
        assertThat(created.getCompanyName()).isEqualTo("Apex Cloud");
        assertThat(created.getStatus()).isEqualTo(JobStatus.ACTIVE);
    }

    @Test
    void createJob_pendingRecruiter_throwsForbidden() {
        User pending = User.builder().id(11L).role(Role.RECRUITER).status(AccountStatus.PENDING_APPROVAL).build();
        JobCreateRequest req = new JobCreateRequest();
        req.setTitle("Test Role");
        req.setDescription("Description long enough for validation.");
        req.setLocation("Remote");
        req.setApplicationDeadline(LocalDate.now().plusDays(10));

        assertThatThrownBy(() -> jobService.createJob(req, pending))
                .isInstanceOf(ForbiddenException.class);
    }

    @Test
    void createJob_invalidSalaryRange_throwsBadRequest() {
        User user = activeRecruiterUser(10L);
        Company company = Company.builder().id(1L).name("Apex").build();
        RecruiterProfile profile = RecruiterProfile.builder().id(5L).user(user).company(company).build();

        JobCreateRequest req = new JobCreateRequest();
        req.setTitle("Backend Engineer");
        req.setDescription("Valid description with enough length.");
        req.setLocation("Pune");
        req.setMinSalaryLpa(new BigDecimal("20"));
        req.setMaxSalaryLpa(new BigDecimal("10"));
        req.setApplicationDeadline(LocalDate.now().plusDays(5));

        when(recruiterProfileRepository.findByUserId(10L)).thenReturn(Optional.of(profile));

        assertThatThrownBy(() -> jobService.createJob(req, user))
                .isInstanceOf(BadRequestException.class);
    }

    @Test
    void updateJob_byDifferentRecruiter_throwsForbidden() {
        User owner = activeRecruiterUser(10L);
        User other = activeRecruiterUser(20L);
        Job job = Job.builder()
                .id(1L)
                .recruiter(RecruiterProfile.builder().id(5L).user(owner).build())
                .company(Company.builder().id(1L).name("Apex").build())
                .title("Title")
                .build();

        when(jobRepository.findById(1L)).thenReturn(Optional.of(job));

        JobUpdateRequest req = new JobUpdateRequest();
        req.setTitle("Hijacked");

        assertThatThrownBy(() -> jobService.updateJob(1L, req, other))
                .isInstanceOf(ForbiddenException.class);
    }

    @Test
    void deleteJobWithApplicants_softClosesInsteadOfDeleting() {
        User owner = activeRecruiterUser(10L);
        Job job = Job.builder()
                .id(1L)
                .recruiter(RecruiterProfile.builder().id(5L).user(owner).build())
                .company(Company.builder().id(1L).name("Apex").build())
                .status(JobStatus.ACTIVE)
                .build();

        when(jobRepository.findById(1L)).thenReturn(Optional.of(job));
        when(applicationRepository.countByJobId(1L)).thenReturn(3L);

        jobService.deleteJob(1L, owner);

        assertThat(job.getStatus()).isEqualTo(JobStatus.CLOSED);
        verify(jobRepository).save(job);
    }
}
