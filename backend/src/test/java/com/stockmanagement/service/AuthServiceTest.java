package com.stockmanagement.service;

import com.stockmanagement.dto.request.LoginRequest;
import com.stockmanagement.entity.Clerk;
import com.stockmanagement.repository.ClerkRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {
    @Mock ClerkRepository clerkRepository;
    @Mock PasswordEncoder passwordEncoder;
    @Mock JwtService jwtService;
    @InjectMocks AuthService authService;

    @Test
    void loginReturnsTokenForActiveClerkWithCorrectPassword() {
        Clerk clerk = new Clerk(); clerk.setId(1L); clerk.setName("Clerk One");
        clerk.setUsername("clerk1"); clerk.setPasswordHash("hash"); clerk.setActive(true);
        when(clerkRepository.findByUsernameIgnoreCase("clerk1")).thenReturn(Optional.of(clerk));
        when(passwordEncoder.matches("secret", "hash")).thenReturn(true);
        when(jwtService.createToken("clerk1")).thenReturn("token");
        when(jwtService.getExpiresInSeconds()).thenReturn(28800L);

        var response = authService.login(new LoginRequest("clerk1", "secret"));
        assertEquals("token", response.accessToken());
        assertEquals(1L, response.clerkId());
    }

    @Test
    void loginRejectsInactiveClerk() {
        Clerk clerk = new Clerk(); clerk.setUsername("clerk1"); clerk.setPasswordHash("hash"); clerk.setActive(false);
        when(clerkRepository.findByUsernameIgnoreCase("clerk1")).thenReturn(Optional.of(clerk));
        assertThrows(BadCredentialsException.class,
                () -> authService.login(new LoginRequest("clerk1", "secret")));
        verify(passwordEncoder, never()).matches(anyString(), anyString());
    }
}
