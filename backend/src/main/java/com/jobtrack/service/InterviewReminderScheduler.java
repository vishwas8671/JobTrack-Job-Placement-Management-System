package com.jobtrack.service;

import com.jobtrack.config.AppProperties;
import com.jobtrack.entity.Interview;
import com.jobtrack.entity.enums.InterviewStatus;
import com.jobtrack.entity.enums.NotificationType;
import com.jobtrack.repository.InterviewRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class InterviewReminderScheduler {

    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("MMM dd, yyyy 'at' hh:mm a");

    private final AppProperties appProperties;
    private final InterviewRepository interviewRepository;
    private final NotificationService notificationService;

    @Scheduled(cron = "${app.reminders.cron:0 */15 * * * *}")
    @Transactional
    public void sendUpcomingInterviewReminders() {
        if (!appProperties.getReminders().isEnabled()) {
            return;
        }
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime in24Hours = now.plusHours(24);
        List<Interview> upcoming = interviewRepository.findPendingReminders(
                List.of(InterviewStatus.SCHEDULED, InterviewStatus.RESCHEDULED),
                now,
                in24Hours
        );

        for (Interview interview : upcoming) {
            String message = "Reminder: Your interview \"" + interview.getTitle() + "\" for "
                    + interview.getApplication().getJob().getTitle() + " at "
                    + interview.getApplication().getJob().getCompany().getName()
                    + " is scheduled for " + interview.getScheduledAt().format(FMT) + ".";
            notificationService.create(
                    interview.getApplication().getStudent().getUser(),
                    NotificationType.INTERVIEW_REMINDER,
                    "Upcoming Interview Reminder",
                    message,
                    "INTERVIEW",
                    interview.getId(),
                    true
            );
            notificationService.create(
                    interview.getApplication().getJob().getRecruiter().getUser(),
                    NotificationType.INTERVIEW_REMINDER,
                    "Upcoming Interview Reminder",
                    "Reminder: Interview with " + interview.getApplication().getStudent().getUser().getFullName()
                            + " for \"" + interview.getApplication().getJob().getTitle() + "\" is at "
                            + interview.getScheduledAt().format(FMT) + ".",
                    "INTERVIEW",
                    interview.getId(),
                    false
            );
            interview.setReminderSent(true);
            interviewRepository.save(interview);
        }
        if (!upcoming.isEmpty()) {
            log.info("Dispatched {} upcoming interview reminder(s).", upcoming.size());
        }
    }
}
