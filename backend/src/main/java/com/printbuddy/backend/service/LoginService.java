package com.printbuddy.backend.service;

import com.printbuddy.backend.dto.LoginRequest;
import com.printbuddy.backend.dto.LoginResponse;
import com.printbuddy.backend.dto.UserResponse;
import com.printbuddy.backend.entity.User;
import com.printbuddy.backend.repository.UserRepository;
import com.printbuddy.backend.security.JwtService;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.util.Locale;

/** Verifies login credentials and returns a signed access token. */
@Service
public class LoginService {

    private final AuthenticationManager authenticationManager;
    private final UserRepository userRepository;
    private final JwtService jwtService;

    public LoginService(AuthenticationManager authenticationManager,
                        UserRepository userRepository,
                        JwtService jwtService) {
        this.authenticationManager = authenticationManager;
        this.userRepository = userRepository;
        this.jwtService = jwtService;
    }

    @Transactional(readOnly = true)
    public LoginResponse login(LoginRequest request) {

        String email = request.getEmail().strip().toLowerCase(Locale.ROOT);

        // BCrypt's input limit is measured in UTF-8 bytes.
        if (request.getPassword().getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new BadCredentialsException("Invalid email or password");
        }

        // Authenticate using CustomUserDetailsService and our existing encoder.
        // Invalid credentials throw an AuthenticationException; no JWT is issued.
        Authentication authentication = authenticationManager.authenticate(
                UsernamePasswordAuthenticationToken.unauthenticated(
                        email, request.getPassword()));

        // Retrieve account details for the signed subject and safe response.
        User user = userRepository.findByEmail(authentication.getName())
                .orElseThrow(() -> new BadCredentialsException("Account unavailable"));

        String accessToken = jwtService.generateToken(user);

        return new LoginResponse(
                accessToken,
                "Bearer",
                jwtService.getExpirationSeconds(),
                UserResponse.from(user));
    }

    /** Retrieve the account identified by a previously verified JWT subject. */
    @Transactional(readOnly = true)
    public UserResponse getCurrentUser(String subject) {

        Long userId;

        try {
            userId = Long.valueOf(subject);
        } catch (NumberFormatException ex) {
            throw new BadCredentialsException("Invalid token subject");
        }

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new BadCredentialsException("Account unavailable"));

        return UserResponse.from(user);
    }
}