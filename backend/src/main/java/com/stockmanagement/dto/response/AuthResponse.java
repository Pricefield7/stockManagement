package com.stockmanagement.dto.response;

public record AuthResponse(String accessToken, String tokenType, long expiresInSeconds,
                           Long clerkId, String name, String username) {}
