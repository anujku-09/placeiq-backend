package com.placeiq.dto.response;

import com.placeiq.entity.enums.OfferTier;

import java.math.BigDecimal;
import java.time.Instant;

/**
 * API representation of a student without exposing JPA entities or lazy collections.
 */
public record StudentResponse(
        Long id,
        String rollNumber,
        String fullName,
        String email,
        String branch,
        Integer graduationYear,
        BigDecimal cgpa,
        Integer activeBacklogs,
        BigDecimal tenthPercent,
        BigDecimal twelfthPercent,
        boolean placed,
        OfferTier highestOfferTier,
        BigDecimal highestPackageLpa,
        Instant createdAt,
        Instant updatedAt
) {
}
