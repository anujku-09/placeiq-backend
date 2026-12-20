package com.placeiq.exception;

/**
 * Thrown when an application or drive attempts an illegal lifecycle transition (HTTP 400).
 */
public class InvalidStateTransitionException extends RuntimeException {
    public InvalidStateTransitionException(String message) {
        super(message);
    }
}
