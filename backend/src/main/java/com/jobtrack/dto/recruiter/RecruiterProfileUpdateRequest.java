package com.jobtrack.dto.recruiter;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class RecruiterProfileUpdateRequest {

    @Size(min = 2, max = 120)
    private String fullName;

    @Size(max = 25)
    private String phone;

    @Size(max = 120)
    private String designation;

    @Size(max = 120)
    private String department;

    @Email(message = "Work email must be valid")
    @Size(max = 160)
    private String workEmail;

    @Size(max = 255)
    private String linkedinUrl;

    // Company details
    @Size(max = 160)
    private String companyName;

    @Size(max = 100)
    private String companyIndustry;

    @Size(max = 255)
    private String companyWebsite;

    @Size(max = 160)
    private String companyHeadquarters;

    @Size(max = 2000)
    private String companyDescription;

    @Size(max = 500)
    private String companyLogoUrl;

    @Size(max = 50)
    private String companySize;
}
