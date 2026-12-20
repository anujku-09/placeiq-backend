package com.placeiq.specification;

import com.placeiq.entity.Student;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Composable JPA Specifications for filtering {@link Student} records at the database layer.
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
}
