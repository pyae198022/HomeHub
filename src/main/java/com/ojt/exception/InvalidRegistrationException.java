package com.ojt.exception;

/**
 * Thrown when registration data violates an authentication rule.
 */
public class InvalidRegistrationException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public InvalidRegistrationException(String message) {
        super(message);
    }
}
