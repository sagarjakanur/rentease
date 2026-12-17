package com.rentease.common.exception;

/**
 * Raised when a requested entity does not exist or is not accessible in the current tenant.
 */
public class ResourceNotFoundException extends RuntimeException {

    public ResourceNotFoundException(String message) {
        super(message);
    }
}
