package com.stockmanagement.service;

import com.stockmanagement.dto.request.LoginRequest;
import com.stockmanagement.dto.response.AuthResponse;
import com.stockmanagement.entity.Clerk;
import com.stockmanagement.exception.ResourceNotFoundException;
import com.stockmanagement.repository.ClerkRepository;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;

@Service
public class AuthService {
    private final ClerkRepository clerkRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthService(ClerkRepository clerkRepository, PasswordEncoder passwordEncoder, JwtService jwtService) {
        this.clerkRepository = clerkRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest request) {
        Clerk clerk = clerkRepository.findByUsernameIgnoreCase(request.username().trim())
                .orElseThrow(() -> new BadCredentialsException("Invalid username or password."));
        if (!clerk.isActive() || !passwordEncoder.matches(request.password(), clerk.getPasswordHash())) {
            throw new BadCredentialsException("Invalid username or password.");
        }
        String normalizedUsername = clerk.getUsername().trim().toLowerCase(Locale.ROOT);
        return new AuthResponse(jwtService.createToken(normalizedUsername), "Bearer",
                jwtService.getExpiresInSeconds(), clerk.getId(), clerk.getName(), clerk.getUsername());
    }

    @Transactional(readOnly = true)
    public com.stockmanagement.dto.response.ClerkProfileResponse getProfile(String username) {
        Clerk clerk = clerkRepository.findByUsernameIgnoreCase(username)
                .orElseThrow(() -> new ResourceNotFoundException("Clerk account not found."));
        return new com.stockmanagement.dto.response.ClerkProfileResponse(
                clerk.getId(), clerk.getName(), clerk.getUsername(), clerk.isActive());
    }
}
