package com.stockmanagement.controller;

import com.stockmanagement.dto.request.LoginRequest;
import com.stockmanagement.dto.response.AuthResponse;
import com.stockmanagement.dto.response.ClerkProfileResponse;
import com.stockmanagement.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private final AuthService authService;
    public AuthController(AuthService authService) { this.authService = authService; }

    @PostMapping("/login")
    public AuthResponse login(@Valid @RequestBody LoginRequest request) { return authService.login(request); }

    @GetMapping("/me")
    public ClerkProfileResponse me(Principal principal) { return authService.getProfile(principal.getName()); }
}
