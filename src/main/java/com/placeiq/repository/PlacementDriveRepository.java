package com.placeiq.repository;

import com.placeiq.entity.PlacementDrive;
import com.placeiq.entity.enums.DriveStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * Uses {@link EntityGraph} to load {@code allowedBranches} in the same query when
 * open-in-view is disabled, preventing {@code LazyInitializationException} and N+1 queries.
 */
public interface PlacementDriveRepository extends JpaRepository<PlacementDrive, Long>, JpaSpecificationExecutor<PlacementDrive> {

    @EntityGraph(attributePaths = "allowedBranches")
    Optional<PlacementDrive> findWithBranchesById(Long id);

    @Override
    @EntityGraph(attributePaths = "allowedBranches")
    Page<PlacementDrive> findAll(Specification<PlacementDrive> spec, Pageable pageable);

    @EntityGraph(attributePaths = "allowedBranches")
    List<PlacementDrive> findTop5ByDriveStatusInAndDriveDateGreaterThanEqualOrderByDriveDateAsc(
            List<DriveStatus> statuses,
            LocalDate fromDate
    );
}
