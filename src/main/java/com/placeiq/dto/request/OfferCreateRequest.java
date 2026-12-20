package com.placeiq.dto.request;

import com.placeiq.entity.enums.OfferTier;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Request body to record a formal placement offer.
 * Package and tier default to the drive's values when omitted.
 */
public record OfferCreateRequest(
        @NotNull(message = "Student ID is required")
        Long studentId,

        @NotNull(message = "Drive ID is required")
        Long driveId,

        @DecimalMin(value = "1.0", message = "Package (LPA) must be at least 1.0")
        BigDecimal packageLpa,

        OfferTier offerTier,

        LocalDate offerDate,

        Boolean accepted
) {
}
