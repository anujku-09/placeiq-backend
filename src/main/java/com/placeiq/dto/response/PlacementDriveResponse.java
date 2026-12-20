package com.placeiq.dto.response;

import com.placeiq.entity.enums.DriveStatus;
import com.placeiq.entity.enums.OfferTier;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.Set;

/**
 * API representation of a campus placement drive and its eligibility thresholds.
 */
public record PlacementDriveResponse(
        Long id,
        String companyName,
        String roleTitle,
        String description,
        BigDecimal packageLpa,
        OfferTier offerTier,
        DriveStatus driveStatus,
        LocalDate driveDate,
        LocalDate applicationDeadline,
        BigDecimal minCgpa,
        Integer maxActiveBacklogs,
        Integer graduationYear,
        BigDecimal minTenthPercent,
        BigDecimal minTwelfthPercent,
        Set<String> allowedBranches,
        Instant createdAt,
        Instant updatedAt
) {
}
