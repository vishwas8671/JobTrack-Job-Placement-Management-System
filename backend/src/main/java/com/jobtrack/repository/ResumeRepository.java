package com.jobtrack.repository;

import com.jobtrack.entity.Resume;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ResumeRepository extends JpaRepository<Resume, Long> {
    List<Resume> findByStudentProfileIdOrderByCreatedAtDesc(Long studentProfileId);
    Optional<Resume> findByIdAndStudentProfileId(Long id, Long studentProfileId);
}
