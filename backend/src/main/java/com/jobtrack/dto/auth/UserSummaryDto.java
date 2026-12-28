package com.jobtrack.dto.auth;

import com.jobtrack.entity.enums.AccountStatus;
import com.jobtrack.entity.enums.Role;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserSummaryDto {
    private Long id;
    private String fullName;
    private String email;
    private Role role;
    private AccountStatus status;
    private String phone;
}
