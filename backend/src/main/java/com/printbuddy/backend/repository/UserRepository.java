package com.printbuddy.backend.repository;

import com.printbuddy.backend.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

/**
 * Database access for User entities.
 * Spring Data JPA supplies the repository implementation at runtime.
 */
public interface UserRepository extends JpaRepository<User, Long>
{

    // Used during login to retrieve the account associated with an email.
    // Optional.empty() represents a user who was not found.
    Optional<User> findByEmail(String email);

    // Useful during registration to detect an existing account.
    // The database unique constraint also prevents concurrent duplicates.
    boolean existsByEmail(String email);
}