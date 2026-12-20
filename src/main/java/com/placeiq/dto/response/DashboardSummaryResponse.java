package com.placeiq.dto.response;

import com.placeiq.entity.enums.OfferTier;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * Executive placement dashboard snapshot returned by {@code GET /api/dashboard/summary}.
 */
public record DashboardSummaryResponse(
        long totalStudents,
        long placedStudents,
        double placementPercentage,
        long totalDrives,
        long totalApplications,
        long totalOffers,
        BigDecimal averagePackageLpa,
        BigDecimal highestPackageLpa,
        Map<OfferTier, Long> offerDistributionByTier,
        List<PlacementDriveResponse> upcomingActiveDrives
) {
}
