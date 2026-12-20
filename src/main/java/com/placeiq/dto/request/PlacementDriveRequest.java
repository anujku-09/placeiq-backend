package com.placeiq.dto.request;

import com.placeiq.entity.enums.DriveStatus;
import com.placeiq.entity.enums.OfferTier;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Set;

/**
 * Payload for creating or updating a campus placement drive and its eligibility criteria.
 */
public record PlacementDriveRequest(
        @NotBlank(message = "Company name is required")
        @Size(max = 120, message = "Company name must not exceed 120 characters")
        String companyName,

        @NotBlank(message = "Role title is required")
        @Size(max = 120, message = "Role title must not exceed 120 characters")
        String roleTitle,

        @Size(max = 1000, message = "Description must not exceed 1000 characters")
        String description,

        @NotNull(message = "Package (LPA) is required")
        @DecimalMin(value = "1.0", message = "Package (LPA) must be at least 1.0")
        BigDecimal packageLpa,

        @NotNull(message = "Offer tier is required")
        OfferTier offerTier,

        DriveStatus driveStatus,

        @NotNull(message = "Drive date is required")
        LocalDate driveDate,

        @NotNull(message = "Application deadline is required")
        LocalDate applicationDeadline,

        @NotNull(message = "Minimum CGPA is required")
        @DecimalMin(value = "0.0", message = "Minimum CGPA must be at least 0.0")
        @DecimalMax(value = "10.0", message = "Minimum CGPA must not exceed 10.0")
        BigDecimal minCgpa,

        @NotNull(message = "Maximum active backlogs is required")
        @Min(value = 0, message = "Maximum active backlogs cannot be negative")
        Integer maxActiveBacklogs,

        @NotNull(message = "Graduation year is required")
        @Min(value = 2020, message = "Graduation year must be 2020 or later")
        @Max(value = 2035, message = "Graduation year must be 2035 or earlier")
        Integer graduationYear,

        @NotNull(message = "Minimum 10th percentage is required")
        @DecimalMin(value = "0.0", message = "Minimum 10th percentage must be at least 0.0")
        @DecimalMax(value = "100.0", message = "Minimum 10th percentage must not exceed 100.0")
        BigDecimal minTenthPercent,

        @NotNull(message = "Minimum 12th percentage is required")
        @DecimalMin(value = "0.0", message = "Minimum 12th percentage must be at least 0.0")
        @DecimalMax(value = "100.0", message = "Minimum 12th percentage must not exceed 100.0")
        BigDecimal minTwelfthPercent,

        @NotEmpty(message = "At least one allowed branch is required")
        Set<@NotBlank(message = "Branch name cannot be blank") String> allowedBranches
) {
}
