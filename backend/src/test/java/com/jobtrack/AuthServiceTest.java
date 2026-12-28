package com.jobtrack;

import com.jobtrack.config.AppProperties;
import com.jobtrack.dto.auth.AuthResponse;
import com.jobtrack.dto.auth.LoginRequest;
import com.jobtrack.dto.auth.RegisterRequest;
import com.jobtrack.entity.Company;
import com.jobtrack.entity.RecruiterProfile;
import com.jobtrack.entity.StudentProfile;
import com.jobtrack.entity.User;
import com.jobtrack.entity.enums.AccountStatus;
import com.jobtrack.entity.enums.Role;
import com.jobtrack.exception.DuplicateResourceException;
import com.jobtrack.exception.ForbiddenException;
import com.jobtrack.mapper.UserMapper;
import com.jobtrack.repository.CompanyRepository;
import com.jobtrack.repository.RecruiterProfileRepository;
import com.jobtrack.repository.StudentProfileRepository;
import com.jobtrack.repository.UserRepository;
import com.jobtrack.security.CustomUserDetails;
import com.jobtrack.security.JwtService;
import com.jobtrack.service.AuthService;
import com.jobtrack.service.NotificationService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock private UserRepository userRepository;
    @Mock private StudentProfileRepository studentProfileRepository;
    @Mock private RecruiterProfileRepository recruiterProfileRepository;
    @Mock private CompanyRepository companyRepository;
    @Mock private PasswordEncoder passwordEncoder;
    @Mock private AuthenticationManager authenticationManager;
    @Mock private JwtService jwtService;
    @Mock private NotificationService notificationService;
    @Spy private UserMapper userMapper = new UserMapper();
    @Spy private AppProperties appProperties = new AppProperties();

    @InjectMocks private AuthService authService;

    @BeforeEach
    void setup() {
        appProperties.getSecurity().setAllowAdminRegistration(false);
        appProperties.getSecurity().setAdminRegistrationCode("SECRET-CODE");
        appProperties.getSecurity().setRequireRecruiterApproval(true);
    }

    @Test
    void registerStudent_success() {
        RegisterRequest req = new RegisterRequest();
        req.setFullName("Aarav Patel");
        req.setEmail("aarav@example.com");
        req.setPassword("Password@123");
        req.setRole(Role.STUDENT);

        when(userRepository.existsByEmailIgnoreCase("aarav@example.com")).thenReturn(false);
        when(passwordEncoder.encode("Password@123")).thenReturn("hashed");
        when(userRepository.save(any(User.class))).thenAnswer(inv -> {
            User u = inv.getArgument(0);
            u.setId(1L);
            return u;
        });
        when(jwtService.generateToken(any())).thenReturn("jwt-token");
        when(jwtService.getExpirationMs()).thenReturn(3600000L);

        AuthResponse res = authService.register(req);

        assertThat(res.getAccessToken()).isEqualTo("jwt-token");
        assertThat(res.getUser().getRole()).isEqualTo(Role.STUDENT);
        assertThat(res.getUser().getStatus()).isEqualTo(AccountStatus.ACTIVE);
        verify(studentProfileRepository).save(any(StudentProfile.class));
    }

    @Test
    void registerRecruiter_startsPendingApproval() {
        RegisterRequest req = new RegisterRequest();
        req.setFullName("Rohan Verma");
        req.setEmail("rohan@corp.com");
        req.setPassword("Password@123");
        req.setRole(Role.RECRUITER);
        req.setCompanyName("Acme Corp");

        when(userRepository.existsByEmailIgnoreCase("rohan@corp.com")).thenReturn(false);
        when(passwordEncoder.encode("Password@123")).thenReturn("hashed");
        when(userRepository.save(any(User.class))).thenAnswer(inv -> {
            User u = inv.getArgument(0);
            u.setId(2L);
            return u;
        });
        when(companyRepository.findByNameIgnoreCase("Acme Corp")).thenReturn(Optional.empty());
        when(companyRepository.save(any(Company.class))).thenAnswer(inv -> {
            Company c = inv.getArgument(0);
            c.setId(10L);
            return c;
        });
        when(userRepository.findByRole(Role.ADMIN)).thenReturn(List.of());
        when(jwtService.generateToken(any())).thenReturn("jwt-rec");

        AuthResponse res = authService.register(req);

        assertThat(res.getUser().getStatus()).isEqualTo(AccountStatus.PENDING_APPROVAL);
        verify(recruiterProfileRepository).save(any(RecruiterProfile.class));
    }

    @Test
    void registerDuplicateEmail_throwsConflict() {
        RegisterRequest req = new RegisterRequest();
        req.setEmail("dup@example.com");
        req.setRole(Role.STUDENT);
        when(userRepository.existsByEmailIgnoreCase("dup@example.com")).thenReturn(true);

        assertThatThrownBy(() -> authService.register(req))
                .isInstanceOf(DuplicateResourceException.class);
    }

    @Test
    void registerAdminWithoutInviteCode_throwsForbidden() {
        RegisterRequest req = new RegisterRequest();
        req.setEmail("badadmin@example.com");
        req.setRole(Role.ADMIN);
        req.setAdminRegistrationCode("WRONG");
        when(userRepository.existsByEmailIgnoreCase("badadmin@example.com")).thenReturn(false);

        assertThatThrownBy(() -> authService.register(req))
                .isInstanceOf(ForbiddenException.class);
    }

    @Test
    void loginDeactivatedAccount_throwsDisabled() {
        LoginRequest req = new LoginRequest();
        req.setEmail("inactive@example.com");
        req.setPassword("Password@123");

        User deactivated = User.builder()
                .id(9L)
                .fullName("Inactive")
                .email("inactive@example.com")
                .passwordHash("hash")
                .role(Role.STUDENT)
                .status(AccountStatus.DEACTIVATED)
                .build();
        CustomUserDetails details = new CustomUserDetails(deactivated);
        Authentication auth = new UsernamePasswordAuthenticationToken(details, null, details.getAuthorities());
        when(authenticationManager.authenticate(any())).thenReturn(auth);

        assertThatThrownBy(() -> authService.login(req))
                .isInstanceOf(DisabledException.class);
    }
}
