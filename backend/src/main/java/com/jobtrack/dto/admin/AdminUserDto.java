package com.jobtrack.dto.admin;

import com.jobtrack.entity.enums.AccountStatus;
import com.jobtrack.entity.enums.Role;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AdminUserDto {
    private Long id;
    private String fullName;
    private String email;
    private String phone;
    private Role role;
    private AccountStatus status;
    private String organizationOrCollege;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
