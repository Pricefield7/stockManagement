package com.stockmanagement.config;

import com.stockmanagement.entity.Clerk;
import com.stockmanagement.repository.ClerkRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.env.Environment;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.Locale;

@Component
public class InitialClerkBootstrap implements CommandLineRunner {
    private final ClerkRepository clerkRepository;
    private final PasswordEncoder passwordEncoder;
    private final Environment environment;

    public InitialClerkBootstrap(ClerkRepository clerkRepository, PasswordEncoder passwordEncoder, Environment environment) {
        this.clerkRepository = clerkRepository;
        this.passwordEncoder = passwordEncoder;
        this.environment = environment;
    }

    @Override
    public void run(String... args) {
        String name = environment.getProperty("CLERK_INITIAL_NAME");
        String username = environment.getProperty("CLERK_INITIAL_USERNAME");
        String password = environment.getProperty("CLERK_INITIAL_PASSWORD");
        if (name == null || name.isBlank() || username == null || username.isBlank()
                || password == null || password.length() < 12) {
            return;
        }

        String normalizedUsername = username.trim().toLowerCase(Locale.ROOT);
        if (!normalizedUsername.matches("[a-z0-9._-]{3,50}")) {
            throw new IllegalStateException("Initial clerk username must be 3-50 lowercase letters, digits, dots, underscores or hyphens.");
        }
        if (clerkRepository.existsByUsernameIgnoreCase(normalizedUsername)) return;

        Clerk clerk = new Clerk();
        clerk.setName(name.trim());
        clerk.setUsername(normalizedUsername);
        clerk.setPasswordHash(passwordEncoder.encode(password));
        clerk.setActive(true);
        clerkRepository.save(clerk);
    }
}
