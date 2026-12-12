package com.stockmanagement.service;

import com.stockmanagement.entity.Clerk;
import com.stockmanagement.repository.ClerkRepository;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class ClerkUserDetailsService implements UserDetailsService {
    private final ClerkRepository clerkRepository;
    public ClerkUserDetailsService(ClerkRepository clerkRepository) { this.clerkRepository = clerkRepository; }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        Clerk clerk = clerkRepository.findByUsernameIgnoreCase(username)
                .orElseThrow(() -> new UsernameNotFoundException("Invalid username or password."));
        return User.withUsername(clerk.getUsername()).password(clerk.getPasswordHash())
                .disabled(!clerk.isActive()).roles("CLERK").build();
    }
}
