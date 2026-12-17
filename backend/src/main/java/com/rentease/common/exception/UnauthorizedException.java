package com.rentease.common.exception;

/**
 * Raised when authentication fails or credentials are invalid.
 */
public class UnauthorizedException extends RuntimeException {

    public UnauthorizedException(String message) {
        super(message);
    }
}
