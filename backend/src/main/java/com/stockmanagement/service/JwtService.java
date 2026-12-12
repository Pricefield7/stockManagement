package com.stockmanagement.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Instant;
import java.util.Base64;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
public class JwtService {
    private static final long EXPIRY_SECONDS = 8 * 60 * 60;
    private static final String HEADER = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9";
    private static final Pattern SUBJECT = Pattern.compile("\\\"sub\\\":\\\"([a-z0-9._-]{3,50})\\\"");
    private static final Pattern EXPIRY = Pattern.compile("\\\"exp\\\":([0-9]+)");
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
            String claims = String.format("{\\\"sub\\\":\\\"%s\\\",\\\"iat\\\":%d,\\\"exp\\\":%d}",
                    username, now, now + EXPIRY_SECONDS);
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
            Matcher subject = SUBJECT.matcher(claims);
            Matcher expiry = EXPIRY.matcher(claims);
            if (!subject.find() || !expiry.find()) return null;
            if (Long.parseLong(expiry.group(1)) <= Instant.now().getEpochSecond()) return null;
            return subject.group(1);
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
