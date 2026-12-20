package com.placeiq.specification;

import com.placeiq.entity.PlacementDrive;
import com.placeiq.entity.Student;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Composable JPA Specifications for filtering {@link Student} records at the database layer.
 * Translating drive criteria into SQL predicates lets H2/PostgreSQL apply pagination and
 * sorting efficiently instead of loading all students into application memory.
 */
public final class StudentSpecification {

    private StudentSpecification() {
    }

    public static Specification<Student> withFilters(String branch, Integer graduationYear) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (branch != null && !branch.isBlank()) {
                predicates.add(cb.equal(cb.upper(root.get("branch")), branch.trim().toUpperCase(Locale.ROOT)));
            }
            if (graduationYear != null) {
                predicates.add(cb.equal(root.get("graduationYear"), graduationYear));
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }

    /**
     * Dynamically matches students who satisfy all academic eligibility thresholds
     * configured on the given {@link PlacementDrive}.
     */
    public static Specification<Student> eligibleForDrive(PlacementDrive drive) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (drive.getMinCgpa() != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("cgpa"), drive.getMinCgpa()));
            }
            if (drive.getMaxActiveBacklogs() != null) {
                predicates.add(cb.lessThanOrEqualTo(root.get("activeBacklogs"), drive.getMaxActiveBacklogs()));
            }
            if (drive.getGraduationYear() != null) {
                predicates.add(cb.equal(root.get("graduationYear"), drive.getGraduationYear()));
            }
            if (drive.getMinTenthPercent() != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("tenthPercent"), drive.getMinTenthPercent()));
            }
            if (drive.getMinTwelfthPercent() != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("twelfthPercent"), drive.getMinTwelfthPercent()));
            }
            if (drive.getAllowedBranches() != null && !drive.getAllowedBranches().isEmpty()) {
                Set<String> normalizedBranches = drive.getAllowedBranches().stream()
                        .map(b -> b.trim().toUpperCase(Locale.ROOT))
                        .collect(Collectors.toSet());
                predicates.add(cb.upper(root.get("branch")).in(normalizedBranches));
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }
}
