package com.printbuddy.backend.exception;

/**
 * Raised when registration uses an email belonging to an existing account.
 */
public class DuplicateEmailException extends RuntimeException {

    public DuplicateEmailException(String message) {
        super(message);
    }
}
