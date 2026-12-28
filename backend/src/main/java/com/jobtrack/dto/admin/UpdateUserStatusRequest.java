package com.jobtrack.dto.admin;

import com.jobtrack.entity.enums.AccountStatus;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class UpdateUserStatusRequest {
    @NotNull(message = "Account status is required")
    private AccountStatus status;
}
