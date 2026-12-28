package com.jobtrack.dto.job;

import com.jobtrack.entity.enums.JobStatus;
import jakarta.validation.constraints.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Set;

@Data
public class JobUpdateRequest {

    @Size(min = 3, max = 160)
    private String title;

    @Size(min = 20, max = 8000)
    private String description;

    @Size(max = 120)
    private String location;

    @Size(max = 50)
    private String employmentType;

    @Size(max = 50)
    private String workMode;

    @Size(max = 80)
    private String salaryCtc;

    @DecimalMin(value = "0.0")
    private BigDecimal minSalaryLpa;

    @DecimalMin(value = "0.0")
    private BigDecimal maxSalaryLpa;

    @Size(max = 2000)
    private String eligibilityCriteria;

    @DecimalMin(value = "0.0")
    @DecimalMax(value = "10.0")
    private BigDecimal minCgpa;

    @Min(1)
    @Max(1000)
    private Integer openings;

    private LocalDate applicationDeadline;

    private JobStatus status;

    private Set<@NotBlank @Size(max = 80) String> requiredSkills;
}
