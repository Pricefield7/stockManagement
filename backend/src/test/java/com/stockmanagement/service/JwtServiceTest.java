package com.stockmanagement.service;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class JwtServiceTest {
    @Test
    void createdTokenReturnsItsUsername() {
        JwtService jwtService = new JwtService("this-is-a-private-test-secret-with-32-characters");
        String token = jwtService.createToken("clerk1");
        assertEquals("clerk1", jwtService.extractUsername(token));
    }

    @Test
    void modifiedTokenIsRejected() {
        JwtService jwtService = new JwtService("this-is-a-private-test-secret-with-32-characters");
        String token = jwtService.createToken("clerk1");
        int signatureStart = token.lastIndexOf('.') + 1;
        char firstSignatureCharacter = token.charAt(signatureStart);
        String replacement = firstSignatureCharacter == 'A' ? "B" : "A";
        String tampered = token.substring(0, signatureStart) + replacement
                + token.substring(signatureStart + 1);
        assertNull(jwtService.extractUsername(tampered));
    }
}
