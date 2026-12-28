package com.jobtrack;

import com.jobtrack.dto.interview.CreateInterviewRequest;
import com.jobtrack.dto.interview.InterviewDto;
import com.jobtrack.entity.*;
import com.jobtrack.entity.enums.*;
import com.jobtrack.exception.BadRequestException;
import com.jobtrack.mapper.InterviewMapper;
import com.jobtrack.repository.ApplicationRepository;
import com.jobtrack.repository.InterviewRepository;
import com.jobtrack.service.InterviewService;
import com.jobtrack.service.NotificationService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class InterviewServiceTest {

    @Mock private InterviewRepository interviewRepository;
    @Mock private ApplicationRepository applicationRepository;
    @Mock private NotificationService notificationService;
    @Spy private InterviewMapper interviewMapper = new InterviewMapper();

    @InjectMocks private InterviewService interviewService;

    private Application sampleApp() {
        User recruiterUser = User.builder().id(20L).fullName("Recruiter").email("r@c.com").role(Role.RECRUITER).build();
        User studentUser = User.builder().id(10L).fullName("Student").email("s@c.com").role(Role.STUDENT).build();
        Job job = Job.builder()
                .id(1L).title("Java Developer")
                .company(Company.builder().id(1L).name("Apex").build())
                .recruiter(RecruiterProfile.builder().id(2L).user(recruiterUser).build())
                .build();
        return Application.builder()
                .id(5L).job(job)
                .student(StudentProfile.builder().id(3L).user(studentUser).build())
                .status(ApplicationStatus.APPLIED)
                .build();
    }

    @Test
    void scheduleOnlineInterview_shortlistsCandidate() {
        Application app = sampleApp();
        when(applicationRepository.findById(5L)).thenReturn(Optional.of(app));
        when(interviewRepository.save(any(Interview.class))).thenAnswer(inv -> {
            Interview i = inv.getArgument(0);
            i.setId(77L);
            return i;
        });

        CreateInterviewRequest req = new CreateInterviewRequest();
        req.setApplicationId(5L);
        req.setTitle("Technical Interview");
        req.setScheduledAt(LocalDateTime.now().plusDays(2));
        req.setDurationMinutes(45);
        req.setMode(InterviewMode.ONLINE);
        req.setMeetingLink("https://meet.example.com/room-1");

        InterviewDto dto = interviewService.scheduleInterview(req, app.getJob().getRecruiter().getUser());

        assertThat(dto.getId()).isEqualTo(77L);
        assertThat(app.getStatus()).isEqualTo(ApplicationStatus.SHORTLISTED);
        verify(applicationRepository).save(app);
    }

    @Test
    void scheduleOnlineInterview_missingMeetingLink_throwsBadRequest() {
        Application app = sampleApp();
        when(applicationRepository.findById(5L)).thenReturn(Optional.of(app));

        CreateInterviewRequest req = new CreateInterviewRequest();
        req.setApplicationId(5L);
        req.setTitle("Technical Interview");
        req.setScheduledAt(LocalDateTime.now().plusDays(2));
        req.setMode(InterviewMode.ONLINE);

        assertThatThrownBy(() -> interviewService.scheduleInterview(req, app.getJob().getRecruiter().getUser()))
                .isInstanceOf(BadRequestException.class)
                .hasMessageContaining("Meeting link");
    }
}
