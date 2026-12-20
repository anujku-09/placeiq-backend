package com.placeiq.dto.response;

import com.placeiq.entity.enums.ApplicationStatus;
import com.placeiq.entity.enums.OfferTier;

import java.math.BigDecimal;
import java.time.Instant;

/**
 * Flattened application view containing key student and drive metadata.
 */
public record ApplicationResponse(
        Long id,
        Long studentId,
        String studentRollNumber,
        String studentName,
        String studentBranch,
        Long driveId,
        String companyName,
        String roleTitle,
        OfferTier offerTier,
        BigDecimal packageLpa,
        ApplicationStatus status,
        String remarks,
        Instant createdAt,
        Instant updatedAt
) {
}
