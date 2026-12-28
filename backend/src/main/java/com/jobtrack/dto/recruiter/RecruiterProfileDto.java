package com.jobtrack.dto.recruiter;

import com.jobtrack.entity.enums.AccountStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RecruiterProfileDto {
    private Long id;
    private Long userId;
    private String fullName;
    private String email;
    private String phone;
    private AccountStatus accountStatus;
    private String designation;
    private String department;
    private String workEmail;
    private String linkedinUrl;
    private CompanyDto company;
    private LocalDateTime updatedAt;
}
