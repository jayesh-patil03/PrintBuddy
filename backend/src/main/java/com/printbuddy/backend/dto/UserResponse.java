package com.printbuddy.backend.dto;

import com.printbuddy.backend.entity.User;
import com.printbuddy.backend.enums.Role;

import java.time.LocalDateTime;

/**
 * A response DTO containing only information safe to send to the customer.
 * A record automatically supplies a constructor and field accessors.
 */
public record UserResponse(
        Long id,
        String name,
        String email,
        Role role,
        LocalDateTime createdAt
) {
    // Convert the saved entity into a response without its password hash.
    public static UserResponse from(User user) {
        return new UserResponse(
                user.getId(),
                user.getName(),
                user.getEmail(),
                user.getRole(),
                user.getCreatedAt()
        );
    }
}