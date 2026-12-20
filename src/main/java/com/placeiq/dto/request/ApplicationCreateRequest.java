package com.placeiq.dto.request;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * Request body to submit a student's application for a placement drive.
 */
public record ApplicationCreateRequest(
        @NotNull(message = "Student ID is required")
        Long studentId,

        @NotNull(message = "Drive ID is required")
        Long driveId,

        @Size(max = 500, message = "Remarks must not exceed 500 characters")
        String remarks
) {
}
