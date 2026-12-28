package com.jobtrack.mapper;

import com.jobtrack.dto.admin.AdminUserDto;
import com.jobtrack.dto.auth.UserSummaryDto;
import com.jobtrack.entity.User;
import org.springframework.stereotype.Component;

@Component
public class UserMapper {

    public UserSummaryDto toSummaryDto(User user) {
        return UserSummaryDto.builder()
                .id(user.getId())
                .fullName(user.getFullName())
                .email(user.getEmail())
                .role(user.getRole())
                .status(user.getStatus())
                .phone(user.getPhone())
                .build();
    }

    public AdminUserDto toAdminUserDto(User user) {
        String org = null;
        if (user.getStudentProfile() != null) {
            org = user.getStudentProfile().getCollege();
        } else if (user.getRecruiterProfile() != null && user.getRecruiterProfile().getCompany() != null) {
            org = user.getRecruiterProfile().getCompany().getName();
        }
        return AdminUserDto.builder()
                .id(user.getId())
                .fullName(user.getFullName())
                .email(user.getEmail())
                .phone(user.getPhone())
                .role(user.getRole())
                .status(user.getStatus())
                .organizationOrCollege(org)
                .createdAt(user.getCreatedAt())
                .updatedAt(user.getUpdatedAt())
                .build();
    }
}
