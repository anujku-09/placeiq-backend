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
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * Represents a graduating student eligible to participate in campus placement drives.
 * One-to-many collections use {@link FetchType#LAZY} to avoid unnecessary joins when
 * querying student lists or running eligibility specifications.
 */
@Entity
@Table(
        name = "students",
        uniqueConstraints = {
                @UniqueConstraint(name = "uk_student_roll_number", columnNames = "roll_number"),
                @UniqueConstraint(name = "uk_student_email", columnNames = "email")
        }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Student extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "roll_number", nullable = false, length = 30)
    private String rollNumber;

    @Column(name = "full_name", nullable = false, length = 120)
    private String fullName;

    @Column(nullable = false, length = 150)
    private String email;

    @Column(nullable = false, length = 20)
    private String branch;

    @Column(name = "graduation_year", nullable = false)
    private Integer graduationYear;

    @Column(nullable = false, precision = 4, scale = 2)
    private BigDecimal cgpa;

    @Column(name = "active_backlogs", nullable = false)
    @Builder.Default
    private Integer activeBacklogs = 0;

    @Column(name = "tenth_percent", nullable = false, precision = 5, scale = 2)
    private BigDecimal tenthPercent;

    @Column(name = "twelfth_percent", nullable = false, precision = 5, scale = 2)
    private BigDecimal twelfthPercent;

    @Column(nullable = false)
    @Builder.Default
    private boolean placed = false;

    @Enumerated(EnumType.STRING)
    @Column(name = "highest_offer_tier", length = 20)
    private OfferTier highestOfferTier;

    @Column(name = "highest_package_lpa", precision = 6, scale = 2)
    private BigDecimal highestPackageLpa;

    @OneToMany(mappedBy = "student", fetch = FetchType.LAZY)
    @Builder.Default
    private List<Application> applications = new ArrayList<>();

    @OneToMany(mappedBy = "student", fetch = FetchType.LAZY)
    @Builder.Default
    private List<Offer> offers = new ArrayList<>();
}
