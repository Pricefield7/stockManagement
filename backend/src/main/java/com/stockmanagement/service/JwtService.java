package com.stockmanagement.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Instant;
import java.util.Base64;

@Service
public class JwtService {
    private static final long EXPIRY_SECONDS = 8 * 60 * 60;
    private static final String HEADER = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9";
    private final byte[] secret;

    public JwtService(@Value("${app.jwt.secret}") String secret) {
        this.secret = secret.getBytes(StandardCharsets.UTF_8);
        if (this.secret.length < 32) {
            throw new IllegalStateException("JWT_SECRET must contain at least 32 characters.");
        }
    }

    public String createToken(String username) {
        if (username == null || !username.matches("[a-z0-9._-]{3,50}")) {
            throw new IllegalArgumentException("Username format is invalid for token creation.");
        }
        try {
            long now = Instant.now().getEpochSecond();
            String quote = String.valueOf((char) 34);
            String claims = "{" + quote + "sub" + quote + ":" + quote + username + quote
                    + "," + quote + "iat" + quote + ":" + now
                    + "," + quote + "exp" + quote + ":" + (now + EXPIRY_SECONDS) + "}";
            String payload = Base64.getUrlEncoder().withoutPadding()
                    .encodeToString(claims.getBytes(StandardCharsets.UTF_8));
            String unsigned = HEADER + "." + payload;
            return unsigned + "." + Base64.getUrlEncoder().withoutPadding().encodeToString(sign(unsigned));
        } catch (Exception exception) {
            throw new IllegalStateException("Could not create authentication token.", exception);
        }
    }

    public String extractUsername(String token) {
        try {
            String[] parts = token.split("\\.", -1);
            if (parts.length != 3 || !HEADER.equals(parts[0])) return null;
            String unsigned = parts[0] + "." + parts[1];
            byte[] supplied = Base64.getUrlDecoder().decode(parts[2]);
            if (!MessageDigest.isEqual(sign(unsigned), supplied)) return null;

            String claims = new String(Base64.getUrlDecoder().decode(parts[1]), StandardCharsets.UTF_8);
            String quote = String.valueOf((char) 34);
            String subjectPrefix = quote + "sub" + quote + ":" + quote;
            String expiryPrefix = quote + "exp" + quote + ":";
            int subjectStart = claims.indexOf(subjectPrefix);
            int expiryStart = claims.indexOf(expiryPrefix);
            if (subjectStart < 0 || expiryStart < 0) return null;

            int valueStart = subjectStart + subjectPrefix.length();
            int valueEnd = claims.indexOf(quote, valueStart);
            if (valueEnd < 0) return null;
            String username = claims.substring(valueStart, valueEnd);
            if (!username.matches("[a-z0-9._-]{3,50}")) return null;

            int expiryValueStart = expiryStart + expiryPrefix.length();
            int expiryValueEnd = claims.indexOf(',', expiryValueStart);
            if (expiryValueEnd < 0) expiryValueEnd = claims.indexOf('}', expiryValueStart);
            if (expiryValueEnd < 0) return null;
            long expiresAt = Long.parseLong(claims.substring(expiryValueStart, expiryValueEnd));
            return expiresAt > Instant.now().getEpochSecond() ? username : null;
        } catch (Exception exception) {
            return null;
        }
    }

    public long getExpiresInSeconds() { return EXPIRY_SECONDS; }

    private byte[] sign(String value) throws Exception {
        Mac mac = Mac.getInstance("HmacSHA256");
        mac.init(new SecretKeySpec(secret, "HmacSHA256"));
        return mac.doFinal(value.getBytes(StandardCharsets.UTF_8));
    }
}
