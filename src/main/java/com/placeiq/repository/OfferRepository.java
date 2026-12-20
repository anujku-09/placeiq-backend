package com.placeiq.repository;

import com.placeiq.entity.Offer;
import com.placeiq.entity.enums.OfferTier;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public interface OfferRepository extends JpaRepository<Offer, Long> {

    boolean existsByStudentIdAndDriveId(Long studentId, Long driveId);

    @EntityGraph(attributePaths = {"student", "drive", "application"})
    Optional<Offer> findWithDetailsById(Long id);

    @EntityGraph(attributePaths = {"student", "drive"})
    List<Offer> findByStudentIdOrderByOfferDateDesc(Long studentId);

    @EntityGraph(attributePaths = {"student", "drive"})
    List<Offer> findAllByOrderByOfferDateDesc();

    @Query("SELECT AVG(o.packageLpa) FROM Offer o WHERE o.accepted = true")
    Double findAveragePackageLpa();

    @Query("SELECT MAX(o.packageLpa) FROM Offer o WHERE o.accepted = true")
    BigDecimal findHighestPackageLpa();

    @Query("""
            SELECT o.offerTier AS tier, COUNT(o) AS offerCount
            FROM Offer o
            WHERE o.accepted = true
            GROUP BY o.offerTier
            """)
    List<TierCountProjection> countAcceptedOffersByTier();

    interface TierCountProjection {
        OfferTier getTier();
        Long getOfferCount();
    }
}
