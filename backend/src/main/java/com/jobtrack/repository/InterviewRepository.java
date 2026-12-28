package com.jobtrack.repository;

import com.jobtrack.entity.Interview;
import com.jobtrack.entity.enums.InterviewStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface InterviewRepository extends JpaRepository<Interview, Long> {

    @Query("SELECT i FROM Interview i WHERE i.application.student.user.id = :userId ORDER BY i.scheduledAt ASC")
    Page<Interview> findByStudentUserId(@Param("userId") Long userId, Pageable pageable);

    @Query("SELECT i FROM Interview i WHERE i.application.job.recruiter.user.id = :userId ORDER BY i.scheduledAt ASC")
    Page<Interview> findByRecruiterUserId(@Param("userId") Long userId, Pageable pageable);

    @Query("SELECT COUNT(i) FROM Interview i WHERE i.application.student.id = :studentId AND i.status IN ('SCHEDULED','RESCHEDULED') AND i.scheduledAt >= :now")
    long countUpcomingForStudent(@Param("studentId") Long studentId, @Param("now") LocalDateTime now);

    @Query("SELECT COUNT(i) FROM Interview i WHERE i.application.job.recruiter.id = :recruiterId AND i.status IN ('SCHEDULED','RESCHEDULED') AND i.scheduledAt >= :now")
    long countUpcomingForRecruiter(@Param("recruiterId") Long recruiterId, @Param("now") LocalDateTime now);

    @Query("SELECT i FROM Interview i WHERE i.status IN :statuses AND i.reminderSent = false AND i.scheduledAt BETWEEN :from AND :to")
    List<Interview> findPendingReminders(@Param("statuses") List<InterviewStatus> statuses,
                                         @Param("from") LocalDateTime from,
                                         @Param("to") LocalDateTime to);
}
