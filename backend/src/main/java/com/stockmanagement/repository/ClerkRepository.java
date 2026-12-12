package com.stockmanagement.repository;

import com.stockmanagement.entity.Clerk;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ClerkRepository extends JpaRepository<Clerk, Long> {
    Optional<Clerk> findByUsernameIgnoreCase(String username);
    boolean existsByUsernameIgnoreCase(String username);
}
