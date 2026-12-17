package com.society360.exception;

/**
 * Thrown when authentication fails (invalid credentials or invalid/expired/reused token),
 * mapped cleanly to HTTP 401 Unauthorized.
 */
public class InvalidCredentialsException extends RuntimeException {
    public InvalidCredentialsException(String message) {
        super(message);
    }
}
