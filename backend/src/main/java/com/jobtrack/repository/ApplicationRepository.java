package com.jobtrack.repository;

import com.jobtrack.entity.Application;
import com.jobtrack.entity.enums.ApplicationStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface ApplicationRepository extends JpaRepository<Application, Long>, JpaSpecificationExecutor<Application> {
    boolean existsByJobIdAndStudentId(Long jobId, Long studentId);
    Optional<Application> findByJobIdAndStudentId(Long jobId, Long studentId);
    Page<Application> findByStudentId(Long studentId, Pageable pageable);
    Page<Application> findByJobId(Long jobId, Pageable pageable);
    long countByJobId(Long jobId);
    long countByStudentId(Long studentId);
    long countByStudentIdAndStatus(Long studentId, ApplicationStatus status);
    long countByStatus(ApplicationStatus status);

    @Query("SELECT COUNT(a) FROM Application a WHERE a.job.recruiter.id = :recruiterId")
    long countByRecruiterId(@Param("recruiterId") Long recruiterId);

    @Query("SELECT COUNT(a) FROM Application a WHERE a.job.recruiter.id = :recruiterId AND a.status = :status")
    long countByRecruiterIdAndStatus(@Param("recruiterId") Long recruiterId, @Param("status") ApplicationStatus status);

    @Query("SELECT a.status, COUNT(a) FROM Application a GROUP BY a.status")
    List<Object[]> countApplicationsByStatus();

    @Query("SELECT a.status, COUNT(a) FROM Application a WHERE a.student.id = :studentId GROUP BY a.status")
    List<Object[]> countApplicationsByStatusForStudent(@Param("studentId") Long studentId);

    @Query("SELECT a.status, COUNT(a) FROM Application a WHERE a.job.recruiter.id = :recruiterId GROUP BY a.status")
    List<Object[]> countApplicationsByStatusForRecruiter(@Param("recruiterId") Long recruiterId);

    @Query("SELECT CASE WHEN COUNT(a) > 0 THEN true ELSE false END FROM Application a WHERE a.resume.id = :resumeId AND a.job.recruiter.user.id = :recruiterUserId")
    boolean existsByResumeIdAndRecruiterUserId(@Param("resumeId") Long resumeId, @Param("recruiterUserId") Long recruiterUserId);

    @Query("SELECT CASE WHEN COUNT(a) > 0 THEN true ELSE false END FROM Application a WHERE a.student.id = :studentId AND a.job.recruiter.user.id = :recruiterUserId")
    boolean existsByStudentIdAndRecruiterUserId(@Param("studentId") Long studentId, @Param("recruiterUserId") Long recruiterUserId);

    @Query("SELECT a.job.id FROM Application a WHERE a.student.id = :studentId")
    List<Long> findAppliedJobIdsByStudentId(@Param("studentId") Long studentId);

    List<Application> findByResumeId(Long resumeId);
}
