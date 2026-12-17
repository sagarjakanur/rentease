package com.rentease.common.exception;

/**
 * Raised when a request violates a uniqueness or state conflict constraint.
 */
public class ConflictException extends RuntimeException {

    public ConflictException(String message) {
        super(message);
    }
}
