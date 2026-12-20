package com.placeiq.dto.response;

import com.placeiq.entity.enums.OfferTier;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

/**
 * API representation of a formal placement offer.
 */
public record OfferResponse(
        Long id,
        Long studentId,
        String studentRollNumber,
        String studentName,
        String studentBranch,
        Long driveId,
        String companyName,
        String roleTitle,
        Long applicationId,
        BigDecimal packageLpa,
        OfferTier offerTier,
        LocalDate offerDate,
        boolean accepted,
        Instant createdAt
) {
}
