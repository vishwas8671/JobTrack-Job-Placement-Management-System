package com.jobtrack.service;

import com.jobtrack.config.AppProperties;
import com.jobtrack.dto.auth.AuthResponse;
import com.jobtrack.dto.auth.LoginRequest;
import com.jobtrack.dto.auth.RegisterRequest;
import com.jobtrack.dto.auth.UserSummaryDto;
import com.jobtrack.entity.Company;
import com.jobtrack.entity.RecruiterProfile;
import com.jobtrack.entity.StudentProfile;
import com.jobtrack.entity.User;
import com.jobtrack.entity.enums.AccountStatus;
import com.jobtrack.entity.enums.NotificationType;
import com.jobtrack.entity.enums.Role;
import com.jobtrack.exception.BadRequestException;
import com.jobtrack.exception.DuplicateResourceException;
import com.jobtrack.exception.ForbiddenException;
import com.jobtrack.mapper.UserMapper;
import com.jobtrack.repository.CompanyRepository;
import com.jobtrack.repository.RecruiterProfileRepository;
import com.jobtrack.repository.StudentProfileRepository;
import com.jobtrack.repository.UserRepository;
import com.jobtrack.security.CustomUserDetails;
import com.jobtrack.security.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final StudentProfileRepository studentProfileRepository;
    private final RecruiterProfileRepository recruiterProfileRepository;
    private final CompanyRepository companyRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final UserMapper userMapper;
    private final AppProperties appProperties;
    private final NotificationService notificationService;

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        String normalizedEmail = request.getEmail().trim().toLowerCase();
        if (userRepository.existsByEmailIgnoreCase(normalizedEmail)) {
            throw new DuplicateResourceException("An account with this email already exists.");
        }

        AccountStatus initialStatus = determineInitialStatus(request);

        User user = User.builder()
                .fullName(request.getFullName().trim())
                .email(normalizedEmail)
                .passwordHash(passwordEncoder.encode(request.getPassword()))
                .role(request.getRole())
                .status(initialStatus)
                .phone(request.getPhone())
                .build();
        User savedUser = userRepository.save(user);

        if (savedUser.getRole() == Role.STUDENT) {
            StudentProfile studentProfile = StudentProfile.builder()
                    .user(savedUser)
                    .build();
            studentProfileRepository.save(studentProfile);
        } else if (savedUser.getRole() == Role.RECRUITER) {
            Company company = null;
            if (request.getCompanyName() != null && !request.getCompanyName().isBlank()) {
                String compName = request.getCompanyName().trim();
                company = companyRepository.findByNameIgnoreCase(compName)
                        .orElseGet(() -> companyRepository.save(Company.builder().name(compName).build()));
            }
            RecruiterProfile recruiterProfile = RecruiterProfile.builder()
                    .user(savedUser)
                    .company(company)
                    .designation(request.getDesignation())
                    .workEmail(normalizedEmail)
                    .build();
            recruiterProfileRepository.save(recruiterProfile);

            if (initialStatus == AccountStatus.PENDING_APPROVAL) {
                notifyAdminsOfPendingRecruiter(savedUser);
            }
        }

        notificationService.create(
                savedUser,
                NotificationType.SYSTEM,
                "Welcome to JobTrack!",
                initialStatus == AccountStatus.PENDING_APPROVAL
                        ? "Your recruiter account has been created and is awaiting administrator approval. You can complete your company profile in the meantime."
                        : "Your JobTrack account is active. Complete your profile to get started.",
                "USER",
                savedUser.getId(),
                true
        );

        CustomUserDetails details = new CustomUserDetails(savedUser);
        String token = jwtService.generateToken(details);
        return AuthResponse.builder()
                .accessToken(token)
                .expiresInMs(jwtService.getExpirationMs())
                .user(userMapper.toSummaryDto(savedUser))
                .build();
    }

    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest request) {
        String normalizedEmail = request.getEmail().trim().toLowerCase();
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(normalizedEmail, request.getPassword())
        );

        CustomUserDetails details = (CustomUserDetails) authentication.getPrincipal();
        if (details.getStatus() == AccountStatus.DEACTIVATED) {
            throw new DisabledException("Your account has been deactivated. Please contact the administrator.");
        }
        if (details.getStatus() == AccountStatus.REJECTED) {
            throw new ForbiddenException("Your recruiter account request was rejected.");
        }

        User user = userRepository.findById(details.getId())
                .orElseThrow(() -> new BadRequestException("Account not found."));
        String token = jwtService.generateToken(details);

        return AuthResponse.builder()
                .accessToken(token)
                .expiresInMs(jwtService.getExpirationMs())
                .user(userMapper.toSummaryDto(user))
                .build();
    }

    @Transactional(readOnly = true)
    public UserSummaryDto getCurrentUserSummary(User user) {
        return userMapper.toSummaryDto(user);
    }

    private AccountStatus determineInitialStatus(RegisterRequest request) {
        if (request.getRole() == Role.ADMIN) {
            boolean allowPublic = appProperties.getSecurity().isAllowAdminRegistration();
            String configuredCode = appProperties.getSecurity().getAdminRegistrationCode();
            boolean validCode = configuredCode != null && !configuredCode.isBlank()
                    && configuredCode.equals(request.getAdminRegistrationCode());
            if (!allowPublic && !validCode) {
                throw new ForbiddenException("Admin registration requires a valid administrator invite code.");
            }
            return AccountStatus.ACTIVE;
        }
        if (request.getRole() == Role.RECRUITER && appProperties.getSecurity().isRequireRecruiterApproval()) {
            return AccountStatus.PENDING_APPROVAL;
        }
        return AccountStatus.ACTIVE;
    }

    private void notifyAdminsOfPendingRecruiter(User recruiter) {
        List<User> admins = userRepository.findByRole(Role.ADMIN);
        for (User admin : admins) {
            notificationService.create(
                    admin,
                    NotificationType.ACCOUNT_STATUS_CHANGED,
                    "New Recruiter Pending Approval",
                    recruiter.getFullName() + " (" + recruiter.getEmail() + ") registered as a recruiter and is awaiting approval.",
                    "USER",
                    recruiter.getId(),
                    false
            );
        }
    }
}
