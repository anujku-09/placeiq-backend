package com.placeiq.dto.response;

import java.math.BigDecimal;

/**
 * Branch-level placement metrics for the analytics dashboard.
 */
public record BranchStatsResponse(
        String branch,
        long totalStudents,
        long placedStudents,
        double placementPercentage,
        BigDecimal averagePackageLpa,
        BigDecimal highestPackageLpa
) {
}
