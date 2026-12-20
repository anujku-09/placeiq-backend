package com.placeiq.exception;

/**
 * Thrown when a request violates a uniqueness constraint such as roll number, email, or offer (HTTP 409).
 */
public class DuplicateResourceException extends RuntimeException {
    public DuplicateResourceException(String message) {
        super(message);
    }
}
