package com.placeiq.specification;

import com.placeiq.entity.PlacementDrive;
import com.placeiq.entity.enums.DriveStatus;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Composable JPA Specifications for filtering {@link PlacementDrive} listings.
 */
public final class PlacementDriveSpecification {

    private PlacementDriveSpecification() {
    }

    public static Specification<PlacementDrive> withFilters(String companyName, DriveStatus driveStatus) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (companyName != null && !companyName.isBlank()) {
                String pattern = "%" + companyName.trim().toLowerCase(Locale.ROOT) + "%";
                predicates.add(cb.like(cb.lower(root.get("companyName")), pattern));
            }
            if (driveStatus != null) {
                predicates.add(cb.equal(root.get("driveStatus"), driveStatus));
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }
}
