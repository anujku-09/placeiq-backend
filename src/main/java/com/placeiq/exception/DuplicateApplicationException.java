package com.placeiq.exception;

/**
 * Thrown when a student attempts to apply more than once to the same placement drive (HTTP 409).
 */
public class DuplicateApplicationException extends RuntimeException {
    public DuplicateApplicationException(String message) {
        super(message);
    }
}
