package com.jobtrack.entity;

import com.jobtrack.entity.enums.JobStatus;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "jobs", indexes = {
        @Index(name = "idx_jobs_status_deadline", columnList = "status, application_deadline"),
        @Index(name = "idx_jobs_recruiter", columnList = "recruiter_id"),
        @Index(name = "idx_jobs_company", columnList = "company_id"),
        @Index(name = "idx_jobs_location", columnList = "location")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Job extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "recruiter_id", nullable = false)
    private RecruiterProfile recruiter;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "company_id", nullable = false)
    private Company company;

    @Column(nullable = false, length = 160)
    private String title;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String description;

    @Column(length = 120)
    private String location;

    @Column(name = "employment_type", length = 50)
    @Builder.Default
    private String employmentType = "FULL_TIME";

    @Column(name = "work_mode", length = 50)
    @Builder.Default
    private String workMode = "HYBRID";

    @Column(name = "salary_ctc", length = 80)
    private String salaryCtc;

    @Column(name = "min_salary_lpa", precision = 8, scale = 2)
    private BigDecimal minSalaryLpa;

    @Column(name = "max_salary_lpa", precision = 8, scale = 2)
    private BigDecimal maxSalaryLpa;

    @Column(name = "eligibility_criteria", columnDefinition = "TEXT")
    private String eligibilityCriteria;

    @Column(name = "min_cgpa", precision = 4, scale = 2)
    private BigDecimal minCgpa;

    @Column(name = "openings")
    @Builder.Default
    private Integer openings = 1;

    @Column(name = "application_deadline", nullable = false)
    private LocalDate applicationDeadline;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    @Builder.Default
    private JobStatus status = JobStatus.ACTIVE;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "job_skills", joinColumns = @JoinColumn(name = "job_id"))
    @Column(name = "skill", length = 80)
    @Builder.Default
    private Set<String> requiredSkills = new HashSet<>();
}
