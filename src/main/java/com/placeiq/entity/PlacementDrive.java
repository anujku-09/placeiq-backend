package com.placeiq.entity;

import com.placeiq.entity.enums.DriveStatus;
import com.placeiq.entity.enums.OfferTier;
import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Represents a recruiting company's campus drive along with its eligibility rules.
 * {@code allowedBranches} uses a lazy {@link ElementCollection} normalized into its own
 * join table so SQL filtering via JPA Specifications stays clean and indexable.
 */
@Entity
@Table(name = "placement_drives")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PlacementDrive extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "company_name", nullable = false, length = 120)
    private String companyName;

    @Column(name = "role_title", nullable = false, length = 120)
    private String roleTitle;

    @Column(length = 1000)
    private String description;

    @Column(name = "package_lpa", nullable = false, precision = 6, scale = 2)
    private BigDecimal packageLpa;

    @Enumerated(EnumType.STRING)
    @Column(name = "offer_tier", nullable = false, length = 20)
    private OfferTier offerTier;

    @Enumerated(EnumType.STRING)
    @Column(name = "drive_status", nullable = false, length = 20)
    @Builder.Default
    private DriveStatus driveStatus = DriveStatus.UPCOMING;

    @Column(name = "drive_date", nullable = false)
    private LocalDate driveDate;

    @Column(name = "application_deadline", nullable = false)
    private LocalDate applicationDeadline;

    @Column(name = "min_cgpa", nullable = false, precision = 4, scale = 2)
    private BigDecimal minCgpa;

    @Column(name = "max_active_backlogs", nullable = false)
    private Integer maxActiveBacklogs;

    @Column(name = "graduation_year", nullable = false)
    private Integer graduationYear;

    @Column(name = "min_tenth_percent", nullable = false, precision = 5, scale = 2)
    private BigDecimal minTenthPercent;

    @Column(name = "min_twelfth_percent", nullable = false, precision = 5, scale = 2)
    private BigDecimal minTwelfthPercent;

    @ElementCollection(fetch = FetchType.LAZY)
    @CollectionTable(name = "drive_allowed_branches", joinColumns = @JoinColumn(name = "drive_id"))
    @Column(name = "branch", nullable = false, length = 20)
    @Builder.Default
    private Set<String> allowedBranches = new HashSet<>();

    @OneToMany(mappedBy = "drive", fetch = FetchType.LAZY)
    @Builder.Default
    private List<Application> applications = new ArrayList<>();

    @OneToMany(mappedBy = "drive", fetch = FetchType.LAZY)
    @Builder.Default
    private List<Offer> offers = new ArrayList<>();
}
