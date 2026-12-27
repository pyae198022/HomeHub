package com.ojt.exception;

/**
 * Thrown when a registration email already belongs to an existing account.
 */
public class EmailAlreadyExistsException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public EmailAlreadyExistsException(String message) {
        super(message);
    }
}
