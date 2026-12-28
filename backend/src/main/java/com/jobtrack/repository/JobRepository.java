package com.jobtrack.repository;

import com.jobtrack.entity.Job;
import com.jobtrack.entity.enums.JobStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

public interface JobRepository extends JpaRepository<Job, Long>, JpaSpecificationExecutor<Job> {
    Page<Job> findByRecruiterId(Long recruiterId, Pageable pageable);
    long countByRecruiterId(Long recruiterId);
    long countByRecruiterIdAndStatus(Long recruiterId, JobStatus status);
    long countByStatus(JobStatus status);
    long countByStatusAndApplicationDeadlineGreaterThanEqual(JobStatus status, LocalDate date);
    List<Job> findTop5ByOrderByCreatedAtDesc();

    @Query("SELECT j.company.name, COUNT(j) FROM Job j GROUP BY j.company.name ORDER BY COUNT(j) DESC")
    List<Object[]> countJobsByCompany();

    @Query("SELECT j.status, COUNT(j) FROM Job j GROUP BY j.status")
    List<Object[]> countJobsByStatus();

    @Query("SELECT COUNT(j) FROM Job j WHERE j.recruiter.user.id = :userId")
    long countByRecruiterUserId(@Param("userId") Long userId);
}
