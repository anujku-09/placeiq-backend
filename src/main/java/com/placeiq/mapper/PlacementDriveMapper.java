package com.placeiq.mapper;

import com.placeiq.dto.request.PlacementDriveRequest;
import com.placeiq.dto.response.PlacementDriveResponse;
import com.placeiq.entity.PlacementDrive;
import com.placeiq.entity.enums.DriveStatus;
import org.springframework.stereotype.Component;

import java.util.Locale;
import java.util.Set;
import java.util.TreeSet;
import java.util.stream.Collectors;

/**
 * Translates between {@link PlacementDrive} entities and API DTOs while normalizing
 * allowed branch codes to uppercase.
 */
@Component
public class PlacementDriveMapper {

    public PlacementDrive toEntity(PlacementDriveRequest request) {
        return PlacementDrive.builder()
                .companyName(request.companyName().trim())
                .roleTitle(request.roleTitle().trim())
                .description(request.description() == null ? null : request.description().trim())
                .packageLpa(request.packageLpa())
                .offerTier(request.offerTier())
                .driveStatus(request.driveStatus() == null ? DriveStatus.UPCOMING : request.driveStatus())
                .driveDate(request.driveDate())
                .applicationDeadline(request.applicationDeadline())
                .minCgpa(request.minCgpa())
                .maxActiveBacklogs(request.maxActiveBacklogs())
                .graduationYear(request.graduationYear())
                .minTenthPercent(request.minTenthPercent())
                .minTwelfthPercent(request.minTwelfthPercent())
                .allowedBranches(normalizeBranches(request.allowedBranches()))
                .build();
    }

    public void updateEntity(PlacementDrive drive, PlacementDriveRequest request) {
        drive.setCompanyName(request.companyName().trim());
        drive.setRoleTitle(request.roleTitle().trim());
        drive.setDescription(request.description() == null ? null : request.description().trim());
        drive.setPackageLpa(request.packageLpa());
        drive.setOfferTier(request.offerTier());
        if (request.driveStatus() != null) {
            drive.setDriveStatus(request.driveStatus());
        }
        drive.setDriveDate(request.driveDate());
        drive.setApplicationDeadline(request.applicationDeadline());
        drive.setMinCgpa(request.minCgpa());
        drive.setMaxActiveBacklogs(request.maxActiveBacklogs());
        drive.setGraduationYear(request.graduationYear());
        drive.setMinTenthPercent(request.minTenthPercent());
        drive.setMinTwelfthPercent(request.minTwelfthPercent());
        drive.getAllowedBranches().clear();
        drive.getAllowedBranches().addAll(normalizeBranches(request.allowedBranches()));
    }

    public PlacementDriveResponse toResponse(PlacementDrive drive) {
        Set<String> sortedBranches = new TreeSet<>(drive.getAllowedBranches());
        return new PlacementDriveResponse(
                drive.getId(),
                drive.getCompanyName(),
                drive.getRoleTitle(),
                drive.getDescription(),
                drive.getPackageLpa(),
                drive.getOfferTier(),
                drive.getDriveStatus(),
                drive.getDriveDate(),
                drive.getApplicationDeadline(),
                drive.getMinCgpa(),
                drive.getMaxActiveBacklogs(),
                drive.getGraduationYear(),
                drive.getMinTenthPercent(),
                drive.getMinTwelfthPercent(),
                sortedBranches,
                drive.getCreatedAt(),
                drive.getUpdatedAt()
        );
    }

    private Set<String> normalizeBranches(Set<String> branches) {
        return branches.stream()
                .map(b -> b.trim().toUpperCase(Locale.ROOT))
                .collect(Collectors.toSet());
    }
}
