package com.printbuddy.backend.controller;

import com.printbuddy.backend.dto.LoginRequest;
import com.printbuddy.backend.dto.LoginResponse;
import com.printbuddy.backend.dto.UserResponse;
import com.printbuddy.backend.service.LoginService;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/** Adds login and account lookup without changing our registration controller. */
@RestController
@RequestMapping("/api/auth")
public class LoginController {

    private final LoginService loginService;

    public LoginController(LoginService loginService) {
        this.loginService = loginService;
    }

    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(
            @Valid @RequestBody LoginRequest request) {
        return ResponseEntity.ok(loginService.login(request));
    }

    @GetMapping("/me")
    public ResponseEntity<UserResponse> me(@AuthenticationPrincipal Jwt jwt) {

        // Spring supplies the already verified JWT from the SecurityContext.
        // The client does not provide a separate user ID.
        return ResponseEntity.ok(loginService.getCurrentUser(jwt.getSubject()));
    }

    // Applies to controller/service credential errors. Invalid bearer tokens
    // are rejected earlier by the Spring Security filter chain.
    @ExceptionHandler(BadCredentialsException.class)
    public ResponseEntity<Map<String, Object>> handleBadCredentials(
            BadCredentialsException ex) {

        // Same response for an unknown email or an incorrect password.
        Map<String, Object> body = Map.of(
                "status", 401,
                "message", "Invalid credentials or account unavailable",
                "errors", Map.of());

        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(body);
    }
}