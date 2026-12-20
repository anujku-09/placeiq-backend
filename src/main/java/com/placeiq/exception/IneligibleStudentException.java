package com.placeiq.exception;

/**
 * Thrown when a student fails a drive's academic eligibility criteria or offer-tier upgrade rule (HTTP 422).
 */
public class IneligibleStudentException extends RuntimeException {
    public IneligibleStudentException(String message) {
        super(message);
    }
}
