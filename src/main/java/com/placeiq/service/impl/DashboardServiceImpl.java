package com.placeiq.service.impl;

import com.placeiq.dto.response.BranchStatsResponse;
import com.placeiq.dto.response.DashboardSummaryResponse;
import com.placeiq.dto.response.PlacementDriveResponse;
import com.placeiq.entity.enums.DriveStatus;
import com.placeiq.entity.enums.OfferTier;
import com.placeiq.mapper.PlacementDriveMapper;
import com.placeiq.repository.ApplicationRepository;
import com.placeiq.repository.OfferRepository;
import com.placeiq.repository.PlacementDriveRepository;
import com.placeiq.repository.StudentRepository;
import com.placeiq.service.DashboardService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * Computes campus placement analytics using SQL aggregate projections inside a
 * read-only transaction so dashboard calls stay fast as data grows.
 */
@Service
@RequiredArgsConstructor
public class DashboardServiceImpl implements DashboardService {

    private final StudentRepository studentRepository;
    private final PlacementDriveRepository driveRepository;
    private final ApplicationRepository applicationRepository;
    private final OfferRepository offerRepository;
    private final PlacementDriveMapper driveMapper;

    @Override
    @Transactional(readOnly = true)
    public DashboardSummaryResponse getSummary() {
        long totalStudents = studentRepository.count();
        long placedStudents = studentRepository.countByPlacedTrue();
        double placementPercentage = computePercentage(placedStudents, totalStudents);

        long totalDrives = driveRepository.count();
        long totalApplications = applicationRepository.count();
        long totalOffers = offerRepository.count();

        BigDecimal averagePackage = roundPackage(offerRepository.findAveragePackageLpa());
        BigDecimal highestPackage = offerRepository.findHighestPackageLpa();
        if (highestPackage == null) {
            highestPackage = BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        }

        Map<OfferTier, Long> distribution = new EnumMap<>(OfferTier.class);
        for (OfferTier tier : OfferTier.values()) {
            distribution.put(tier, 0L);
        }
        offerRepository.countAcceptedOffersByTier()
                .forEach(row -> distribution.put(row.getTier(), row.getOfferCount()));

        List<PlacementDriveResponse> upcomingActiveDrives = driveRepository
                .findTop5ByDriveStatusInAndDriveDateGreaterThanEqualOrderByDriveDateAsc(
                        List.of(DriveStatus.OPEN, DriveStatus.UPCOMING),
                        LocalDate.now()
                )
                .stream()
                .map(driveMapper::toResponse)
                .toList();

        return new DashboardSummaryResponse(
                totalStudents,
                placedStudents,
                placementPercentage,
                totalDrives,
                totalApplications,
                totalOffers,
                averagePackage,
                highestPackage.setScale(2, RoundingMode.HALF_UP),
                distribution,
                upcomingActiveDrives
        );
    }

    @Override
    @Transactional(readOnly = true)
    public List<BranchStatsResponse> getBranchStats() {
        return studentRepository.fetchBranchPlacementStats()
                .stream()
                .map(row -> new BranchStatsResponse(
                        row.getBranch(),
                        row.getTotalStudents(),
                        row.getPlacedStudents(),
                        computePercentage(row.getPlacedStudents(), row.getTotalStudents()),
                        roundPackage(row.getAveragePackageLpa()),
                        row.getHighestPackageLpa() == null
                                ? BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP)
                                : row.getHighestPackageLpa().setScale(2, RoundingMode.HALF_UP)
                ))
                .toList();
    }

    private double computePercentage(long numerator, long denominator) {
        if (denominator == 0) {
            return 0.0;
        }
        return BigDecimal.valueOf(numerator * 100.0 / denominator)
                .setScale(2, RoundingMode.HALF_UP)
                .doubleValue();
    }

    private BigDecimal roundPackage(Double value) {
        if (value == null) {
            return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        }
        return BigDecimal.valueOf(value).setScale(2, RoundingMode.HALF_UP);
    }
}
