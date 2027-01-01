package com.printbuddy.backend.service;

import com.printbuddy.backend.dto.RegisterRequest;
import com.printbuddy.backend.dto.UserResponse;
import com.printbuddy.backend.entity.User;
import com.printbuddy.backend.enums.Role;
import com.printbuddy.backend.exception.DuplicateEmailException;
import com.printbuddy.backend.exception.InvalidRegistrationException;
import com.printbuddy.backend.repository.UserRepository;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.util.Locale;

/**
 * Contains the business rules for customer registration.
 */
@Service
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    // Constructor injection makes dependencies explicit and easy to mock in tests.
    public UserService(UserRepository userRepository,
                       PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public UserResponse register(RegisterRequest request) {

        // PrintBuddy treats email addresses case-insensitively.
        String email = request.getEmail().strip().toLowerCase(Locale.ROOT);
        String name = request.getName().strip();

        // Normalization can change the length of an email.
        if (email.length() > 255) {
            throw new InvalidRegistrationException("Email must not exceed 255 characters");
        }

        // BCrypt has a 72-byte password limit. Characters and bytes can differ.
        // Never strip or modify the password itself.
        if (request.getPassword().getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new InvalidRegistrationException("Password must not exceed 72 UTF-8 bytes");
        }

        // Friendly early check. The UNIQUE database constraint is still required
        // to protect against two simultaneous registration requests.
        if (userRepository.existsByEmail(email)) {
            throw new DuplicateEmailException("Email is already registered");
        }

        // Store a one-way password hash instead of the original password.
        String passwordHash = passwordEncoder.encode(request.getPassword());

        // Server chooses the role. Public registration cannot create a shopkeeper.
        User user = new User(name, email, passwordHash, Role.CUSTOMER);

        // Flush sends pending changes to the database inside this transaction.
        // A constraint violation propagates to the exception handler.
        User savedUser = userRepository.saveAndFlush(user);

        // Never send the entity itself because it contains passwordHash.
        return UserResponse.from(savedUser);
    }
}