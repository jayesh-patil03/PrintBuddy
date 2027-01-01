package com.printbuddy.backend.dto;

/** Contains the access token and safe account information after login. */
public record LoginResponse(
        String accessToken,
        String tokenType,
        long expiresIn,
        UserResponse user
)
{
    // Do not log instances of this record: accessToken is a credential.
}