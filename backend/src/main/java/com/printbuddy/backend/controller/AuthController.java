package com.printbuddy.backend.controller;

import com.printbuddy.backend.dto.RegisterRequest;
import com.printbuddy.backend.dto.UserResponse;
import com.printbuddy.backend.service.UserService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Exposes account-related HTTP endpoints.
 * Login and JWT authentication will be added in the next milestone.
 */
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final UserService userService;

    public AuthController(UserService userService) {
        this.userService = userService;
    }

    // @RequestBody converts JSON to a Java object.
    // @Valid checks its fields before our service is called.
    @PostMapping("/register")
    public ResponseEntity<UserResponse> register(
            @Valid @RequestBody RegisterRequest request) {

        UserResponse response = userService.register(request);

        // 201 Created indicates that a new account was created.
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
}