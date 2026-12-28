package com.jobtrack.dto.student;

import jakarta.validation.constraints.*;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Set;

@Data
public class StudentProfileUpdateRequest {

    @Size(min = 2, max = 120)
    private String fullName;

    @Size(max = 25)
    private String phone;

    @Size(max = 50)
    private String rollNumber;

    @Size(max = 160)
    private String college;

    @Size(max = 100)
    private String degree;

    @Size(max = 100)
    private String branch;

    @Min(value = 2000, message = "Graduation year must be valid")
    @Max(value = 2040, message = "Graduation year must be valid")
    private Integer graduationYear;

    @DecimalMin(value = "0.0", message = "CGPA cannot be negative")
    @DecimalMax(value = "10.0", message = "CGPA cannot exceed 10.0")
    private BigDecimal cgpa;

    @Size(max = 150)
    private String location;

    @Size(max = 2000)
    private String bio;

    @Size(max = 255)
    private String linkedinUrl;

    @Size(max = 255)
    private String githubUrl;

    @Size(max = 255)
    private String portfolioUrl;

    private Set<@NotBlank @Size(max = 80) String> skills;
}
