package com.jobtrack.dto.recruiter;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CompanyDto {
    private Long id;
    private String name;
    private String industry;
    private String website;
    private String headquarters;
    private String description;
    private String logoUrl;
    private String companySize;
}
