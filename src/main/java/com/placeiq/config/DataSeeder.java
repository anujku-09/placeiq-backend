package com.placeiq.config;

import com.placeiq.entity.Application;
import com.placeiq.entity.Offer;
import com.placeiq.entity.PlacementDrive;
import com.placeiq.entity.Student;
import com.placeiq.entity.enums.ApplicationStatus;
import com.placeiq.entity.enums.DriveStatus;
import com.placeiq.entity.enums.OfferTier;
import com.placeiq.repository.ApplicationRepository;
import com.placeiq.repository.OfferRepository;
import com.placeiq.repository.PlacementDriveRepository;
import com.placeiq.repository.StudentRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Set;

/**
 * Seeds realistic sample data on startup so Swagger UI, eligibility queries,
 * application workflows, and dashboard analytics return meaningful results immediately.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class DataSeeder implements CommandLineRunner {

    private final StudentRepository studentRepository;
    private final PlacementDriveRepository driveRepository;
    private final ApplicationRepository applicationRepository;
    private final OfferRepository offerRepository;

    @Override
    @Transactional
    public void run(String... args) {
        if (studentRepository.count() > 0 || driveRepository.count() > 0) {
            return;
        }

        List<Student> students = studentRepository.saveAll(List.of(
                student("22CSE001", "Aarav Sharma", "aarav.sharma@college.edu", "CSE", 2026, "9.12", 0, "94.50", "92.00"),
                student("22CSE002", "Priya Verma", "priya.verma@college.edu", "CSE", 2026, "8.65", 0, "91.00", "89.40"),
                student("22CSE003", "Rohan Kulkarni", "rohan.k@college.edu", "CSE", 2026, "7.45", 1, "82.00", "79.50"),
                student("22CSE004", "Ananya Iyer", "ananya.iyer@college.edu", "CSE", 2026, "8.90", 0, "95.20", "93.80"),
                student("22IT001", "Kabir Mehta", "kabir.mehta@college.edu", "IT", 2026, "8.30", 0, "88.00", "86.50"),
                student("22IT002", "Sneha Nair", "sneha.nair@college.edu", "IT", 2026, "7.85", 0, "84.50", "81.00"),
                student("22IT003", "Vikram Joshi", "vikram.joshi@college.edu", "IT", 2026, "6.70", 2, "74.00", "72.50"),
                student("22ECE001", "Meera Reddy", "meera.reddy@college.edu", "ECE", 2026, "8.55", 0, "90.00", "88.20"),
                student("22ECE002", "Arjun Patel", "arjun.patel@college.edu", "ECE", 2026, "7.60", 0, "83.00", "80.00"),
                student("22ECE003", "Divya Menon", "divya.menon@college.edu", "ECE", 2026, "8.10", 0, "86.50", "85.00"),
                student("22ME001", "Siddharth Rao", "siddharth.rao@college.edu", "ME", 2026, "7.95", 0, "85.00", "82.40"),
                student("22ME002", "Neha Gupta", "neha.gupta@college.edu", "ME", 2026, "7.10", 0, "78.00", "76.50")
        ));

        LocalDate today = LocalDate.now();
        List<PlacementDrive> drives = driveRepository.saveAll(List.of(
                drive("Infosys", "Systems Engineer", "Core enterprise software engineering role.",
                        "6.50", OfferTier.REGULAR, DriveStatus.OPEN, today.plusDays(10), today.plusDays(5),
                        "6.50", 0, 2026, "65.00", "65.00", Set.of("CSE", "IT", "ECE", "ME")),
                drive("TCS", "Digital Engineer", "Full-stack and cloud modernization track.",
                        "7.50", OfferTier.REGULAR, DriveStatus.OPEN, today.plusDays(14), today.plusDays(7),
                        "7.00", 0, 2026, "70.00", "70.00", Set.of("CSE", "IT", "ECE", "ME")),
                drive("Amazon", "SDE-1", "Distributed systems and backend services development.",
                        "24.00", OfferTier.DREAM, DriveStatus.OPEN, today.plusDays(20), today.plusDays(10),
                        "7.50", 0, 2026, "75.00", "75.00", Set.of("CSE", "IT", "ECE")),
                drive("Google", "Software Engineer", "Large-scale infrastructure and product engineering.",
                        "42.00", OfferTier.SUPER_DREAM, DriveStatus.UPCOMING, today.plusDays(30), today.plusDays(18),
                        "8.20", 0, 2026, "80.00", "80.00", Set.of("CSE", "IT")),
                drive("Deloitte", "Technology Analyst", "Data engineering and consulting delivery role.",
                        "9.00", OfferTier.REGULAR, DriveStatus.CLOSED, today.minusDays(15), today.minusDays(22),
                        "7.00", 0, 2026, "70.00", "70.00", Set.of("CSE", "IT", "ECE"))
        ));

        Student aarav = students.get(0);
        Student priya = students.get(1);
        Student ananya = students.get(3);
        Student kabir = students.get(4);
        Student sneha = students.get(5);
        Student meera = students.get(7);
        Student siddharth = students.get(10);

        PlacementDrive infosys = drives.get(0);
        PlacementDrive tcs = drives.get(1);
        PlacementDrive amazon = drives.get(2);
        PlacementDrive deloitte = drives.get(4);

        Application appAaravAmazon = saveApplication(aarav, amazon, ApplicationStatus.SELECTED, "Cleared all 3 technical rounds");
        Application appPriyaDeloitte = saveApplication(priya, deloitte, ApplicationStatus.SELECTED, "Strong system design fundamentals");
        saveApplication(ananya, amazon, ApplicationStatus.INTERVIEWING, "Bar raiser round scheduled");
        Application appKabirDeloitte = saveApplication(kabir, deloitte, ApplicationStatus.SELECTED, "Selected for data engineering pod");
        saveApplication(sneha, infosys, ApplicationStatus.SHORTLISTED, "Passed online assessment");
        saveApplication(meera, tcs, ApplicationStatus.APPLIED, "Submitted profile");
        Application appSidInfosys = saveApplication(siddharth, infosys, ApplicationStatus.SELECTED, "Offer issued for FY26 batch");

        recordOffer(aarav, amazon, appAaravAmazon, "24.00", OfferTier.DREAM, today.minusDays(3));
        recordOffer(priya, deloitte, appPriyaDeloitte, "9.00", OfferTier.REGULAR, today.minusDays(10));
        recordOffer(kabir, deloitte, appKabirDeloitte, "9.00", OfferTier.REGULAR, today.minusDays(9));
        recordOffer(siddharth, infosys, appSidInfosys, "6.50", OfferTier.REGULAR, today.minusDays(2));

        log.info("PlaceIQ seed complete: {} students, {} drives, {} applications, {} offers",
                students.size(), drives.size(), applicationRepository.count(), offerRepository.count());
    }

    private Student student(
            String roll, String name, String email, String branch, int gradYear,
            String cgpa, int backlogs, String tenth, String twelfth
    ) {
        return Student.builder()
                .rollNumber(roll)
                .fullName(name)
                .email(email)
                .branch(branch)
                .graduationYear(gradYear)
                .cgpa(new BigDecimal(cgpa))
                .activeBacklogs(backlogs)
                .tenthPercent(new BigDecimal(tenth))
                .twelfthPercent(new BigDecimal(twelfth))
                .build();
    }

    private PlacementDrive drive(
            String company, String role, String description, String pkg, OfferTier tier,
            DriveStatus status, LocalDate driveDate, LocalDate deadline,
            String minCgpa, int maxBacklogs, int gradYear, String minTenth, String minTwelfth,
            Set<String> branches
    ) {
        return PlacementDrive.builder()
                .companyName(company)
                .roleTitle(role)
                .description(description)
                .packageLpa(new BigDecimal(pkg))
                .offerTier(tier)
                .driveStatus(status)
                .driveDate(driveDate)
                .applicationDeadline(deadline)
                .minCgpa(new BigDecimal(minCgpa))
                .maxActiveBacklogs(maxBacklogs)
                .graduationYear(gradYear)
                .minTenthPercent(new BigDecimal(minTenth))
                .minTwelfthPercent(new BigDecimal(minTwelfth))
                .allowedBranches(branches)
                .build();
    }

    private Application saveApplication(Student student, PlacementDrive drive, ApplicationStatus status, String remarks) {
        return applicationRepository.save(Application.builder()
                .student(student)
                .drive(drive)
                .status(status)
                .remarks(remarks)
                .build());
    }

    private void recordOffer(Student student, PlacementDrive drive, Application app, String pkg, OfferTier tier, LocalDate date) {
        BigDecimal packageLpa = new BigDecimal(pkg);
        offerRepository.save(Offer.builder()
                .student(student)
                .drive(drive)
                .application(app)
                .packageLpa(packageLpa)
                .offerTier(tier)
                .offerDate(date)
                .accepted(true)
                .build());

        student.setPlaced(true);
        if (tier.isStrictlyHigherThan(student.getHighestOfferTier())) {
            student.setHighestOfferTier(tier);
        }
        if (student.getHighestPackageLpa() == null || packageLpa.compareTo(student.getHighestPackageLpa()) > 0) {
            student.setHighestPackageLpa(packageLpa);
        }
        studentRepository.save(student);
    }
}
