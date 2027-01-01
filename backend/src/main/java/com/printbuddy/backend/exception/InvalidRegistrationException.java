package com.printbuddy.backend.exception;

/**
 * Raised for a registration rule that is not covered by basic DTO validation.
 */
public class InvalidRegistrationException extends RuntimeException {

    public InvalidRegistrationException(String message) {
        super(message);
    }
}
