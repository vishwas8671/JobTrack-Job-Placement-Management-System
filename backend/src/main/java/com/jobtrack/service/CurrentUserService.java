package com.jobtrack.service;

import com.jobtrack.entity.User;
import com.jobtrack.exception.ResourceNotFoundException;
import com.jobtrack.exception.UnauthorizedException;
import com.jobtrack.repository.UserRepository;
import com.jobtrack.security.CustomUserDetails;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class CurrentUserService {

    private final UserRepository userRepository;

    public Optional<CustomUserDetails> getCurrentUserDetailsOptional() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated() || !(auth.getPrincipal() instanceof CustomUserDetails details)) {
            return Optional.empty();
        }
        return Optional.of(details);
    }

    public CustomUserDetails getCurrentUserDetails() {
        return getCurrentUserDetailsOptional()
                .orElseThrow(() -> new UnauthorizedException("Authentication required."));
    }

    public User getCurrentUser() {
        Long userId = getCurrentUserDetails().getId();
        return userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User account not found."));
    }
}
