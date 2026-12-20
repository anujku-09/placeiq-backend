package com.placeiq.entity;

import com.placeiq.entity.enums.OfferTier;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Records a formal job offer extended to a student for a specific drive.
 * Storing {@code packageLpa} and {@code offerTier} on the offer itself preserves
 * historical accuracy even if the parent drive's terms are later edited.
 */
@Entity
@Table(
        name = "offers",
        uniqueConstraints = @UniqueConstraint(
                name = "uk_offer_student_drive",
                columnNames = {"student_id", "drive_id"}
        )
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Offer extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "student_id", nullable = false)
    private Student student;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "drive_id", nullable = false)
    private PlacementDrive drive;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "application_id", unique = true)
    private Application application;

    @Column(name = "package_lpa", nullable = false, precision = 6, scale = 2)
    private BigDecimal packageLpa;

    @Enumerated(EnumType.STRING)
    @Column(name = "offer_tier", nullable = false, length = 20)
    private OfferTier offerTier;

    @Column(name = "offer_date", nullable = false)
    private LocalDate offerDate;

    @Column(nullable = false)
    @Builder.Default
    private boolean accepted = true;
}
