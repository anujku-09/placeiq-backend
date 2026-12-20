package com.placeiq.dto.request;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

/**
 * Payload for creating or updating a student record.
 */
public record StudentRequest(
        @NotBlank(message = "Roll number is required")
        @Size(max = 30, message = "Roll number must not exceed 30 characters")
        String rollNumber,

        @NotBlank(message = "Full name is required")
        @Size(max = 120, message = "Full name must not exceed 120 characters")
        String fullName,

        @NotBlank(message = "Email is required")
        @Email(message = "Email must be valid")
        @Size(max = 150, message = "Email must not exceed 150 characters")
        String email,

        @NotBlank(message = "Branch is required")
        @Size(max = 20, message = "Branch must not exceed 20 characters")
        String branch,

        @NotNull(message = "Graduation year is required")
        @Min(value = 2020, message = "Graduation year must be 2020 or later")
        @Max(value = 2035, message = "Graduation year must be 2035 or earlier")
        Integer graduationYear,

        @NotNull(message = "CGPA is required")
        @DecimalMin(value = "0.0", message = "CGPA must be at least 0.0")
        @DecimalMax(value = "10.0", message = "CGPA must not exceed 10.0")
        BigDecimal cgpa,

        @NotNull(message = "Active backlogs count is required")
        @Min(value = 0, message = "Active backlogs cannot be negative")
        Integer activeBacklogs,

        @NotNull(message = "10th percentage is required")
        @DecimalMin(value = "0.0", message = "10th percentage must be at least 0.0")
        @DecimalMax(value = "100.0", message = "10th percentage must not exceed 100.0")
        BigDecimal tenthPercent,

        @NotNull(message = "12th percentage is required")
        @DecimalMin(value = "0.0", message = "12th percentage must be at least 0.0")
        @DecimalMax(value = "100.0", message = "12th percentage must not exceed 100.0")
        BigDecimal twelfthPercent
) {
}
