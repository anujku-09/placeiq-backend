package com.placeiq.dto.request;

import com.placeiq.entity.enums.ApplicationStatus;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * Request body to advance an application along the allowed hiring lifecycle.
 */
public record ApplicationStatusUpdateRequest(
        @NotNull(message = "Target status is required")
        ApplicationStatus status,

        @Size(max = 500, message = "Remarks must not exceed 500 characters")
        String remarks
) {
}
