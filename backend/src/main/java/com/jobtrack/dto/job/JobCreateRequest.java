package com.jobtrack.dto.job;

import jakarta.validation.constraints.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Set;

@Data
public class JobCreateRequest {

    @NotBlank(message = "Job title is required")
    @Size(min = 3, max = 160)
    private String title;

    @NotBlank(message = "Job description is required")
    @Size(min = 20, max = 8000, message = "Description must be between 20 and 8000 characters")
    private String description;

    @NotBlank(message = "Location is required")
    @Size(max = 120)
    private String location;

    @Size(max = 50)
    private String employmentType = "FULL_TIME";

    @Size(max = 50)
    private String workMode = "HYBRID";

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

    @Min(value = 1, message = "At least 1 opening is required")
    @Max(value = 1000)
    private Integer openings = 1;

    @NotNull(message = "Application deadline is required")
    @FutureOrPresent(message = "Application deadline must be today or in the future")
    private LocalDate applicationDeadline;

    private Set<@NotBlank @Size(max = 80) String> requiredSkills;
}
