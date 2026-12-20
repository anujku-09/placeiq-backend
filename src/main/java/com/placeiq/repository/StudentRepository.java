package com.placeiq.repository;

import com.placeiq.entity.Student;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

/**
 * Extends {@link JpaSpecificationExecutor} so both student directory filters
 * and the dynamic drive eligibility engine compose SQL predicates safely.
 */
public interface StudentRepository extends JpaRepository<Student, Long>, JpaSpecificationExecutor<Student> {

    boolean existsByRollNumberIgnoreCase(String rollNumber);

    boolean existsByEmailIgnoreCase(String email);

    Optional<Student> findByRollNumberIgnoreCase(String rollNumber);

    long countByPlacedTrue();

    /**
     * Aggregates total students and placed students per branch in a single SQL query
     * for the placement analytics dashboard.
     */
    @Query("""
            SELECT s.branch AS branch,
                   COUNT(s) AS totalStudents,
                   SUM(CASE WHEN s.placed = true THEN 1L ELSE 0L END) AS placedStudents,
                   AVG(CASE WHEN s.placed = true THEN s.highestPackageLpa ELSE NULL END) AS averagePackageLpa,
                   MAX(CASE WHEN s.placed = true THEN s.highestPackageLpa ELSE NULL END) AS highestPackageLpa
            FROM Student s
            GROUP BY s.branch
            ORDER BY s.branch
            """)
    List<BranchPlacementProjection> fetchBranchPlacementStats();

    interface BranchPlacementProjection {
        String getBranch();
        Long getTotalStudents();
        Long getPlacedStudents();
        Double getAveragePackageLpa();
        java.math.BigDecimal getHighestPackageLpa();
    }
}
