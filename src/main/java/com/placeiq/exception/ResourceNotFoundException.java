package com.placeiq.exception;

/**
 * Thrown when a requested domain resource cannot be found (maps to HTTP 404).
 */
public class ResourceNotFoundException extends RuntimeException {
    public ResourceNotFoundException(String message) {
        super(message);
    }
}
