package com.placeiq.service;

import com.placeiq.dto.response.PagedResponse;
import com.placeiq.dto.response.StudentResponse;
import com.placeiq.entity.PlacementDrive;
import com.placeiq.entity.Student;
import com.placeiq.entity.enums.DriveStatus;
import com.placeiq.entity.enums.OfferTier;
import com.placeiq.exception.IneligibleStudentException;
import com.placeiq.exception.ResourceNotFoundException;
import com.placeiq.mapper.StudentMapper;
import com.placeiq.repository.PlacementDriveRepository;
import com.placeiq.repository.StudentRepository;
import com.placeiq.service.impl.EligibilityServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class EligibilityServiceImplTest {

    @Mock
    private PlacementDriveRepository driveRepository;

    @Mock
    private StudentRepository studentRepository;

    @Mock
    private StudentMapper studentMapper;

    @InjectMocks
    private EligibilityServiceImpl eligibilityService;

    private Student eligibleStudent;
    private PlacementDrive dreamDrive;

    @BeforeEach
    void setUp() {
        eligibleStudent = Student.builder()
                .id(1L)
                .rollNumber("22CSE001")
                .fullName("Aarav Sharma")
                .email("aarav@college.edu")
                .branch("CSE")
                .graduationYear(2026)
                .cgpa(new BigDecimal("8.50"))
                .activeBacklogs(0)
                .tenthPercent(new BigDecimal("90.00"))
                .twelfthPercent(new BigDecimal("88.00"))
                .placed(false)
                .build();

        dreamDrive = PlacementDrive.builder()
                .id(10L)
                .companyName("Amazon")
                .roleTitle("SDE-1")
                .packageLpa(new BigDecimal("24.00"))
                .offerTier(OfferTier.DREAM)
                .driveStatus(DriveStatus.OPEN)
                .driveDate(LocalDate.now().plusDays(15))
                .applicationDeadline(LocalDate.now().plusDays(7))
                .minCgpa(new BigDecimal("7.50"))
                .maxActiveBacklogs(0)
                .graduationYear(2026)
                .minTenthPercent(new BigDecimal("75.00"))
                .minTwelfthPercent(new BigDecimal("75.00"))
                .allowedBranches(Set.of("CSE", "IT"))
                .build();
    }

    @Test
    @SuppressWarnings("unchecked")
    void getEligibleStudentsForDriveReturnsPagedDtoResponse() {
        Pageable pageable = PageRequest.of(0, 10);
        Page<Student> studentPage = new PageImpl<>(List.of(eligibleStudent), pageable, 1);
        StudentResponse responseDto = new StudentResponse(
                1L, "22CSE001", "Aarav Sharma", "aarav@college.edu", "CSE", 2026,
                new BigDecimal("8.50"), 0, new BigDecimal("90.00"), new BigDecimal("88.00"),
                false, null, null, null, null
        );

        when(driveRepository.findWithBranchesById(10L)).thenReturn(Optional.of(dreamDrive));
        when(studentRepository.findAll(any(Specification.class), eq(pageable))).thenReturn(studentPage);
        when(studentMapper.toResponse(eligibleStudent)).thenReturn(responseDto);

        PagedResponse<StudentResponse> result = eligibilityService.getEligibleStudentsForDrive(10L, pageable);

        assertEquals(1, result.totalElements());
        assertEquals("22CSE001", result.content().get(0).rollNumber());
    }

    @Test
    void getEligibleStudentsForDriveThrowsWhenDriveMissing() {
        when(driveRepository.findWithBranchesById(99L)).thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> eligibilityService.getEligibleStudentsForDrive(99L, PageRequest.of(0, 10))
        );
    }

    @Test
    void assertEligibleToApplyPassesForQualifiedUnplacedStudent() {
        assertDoesNotThrow(() -> eligibilityService.assertEligibleToApply(eligibleStudent, dreamDrive));
    }

    @Test
    void assertEligibleToApplyRejectsStudentFailingAcademicCriteria() {
        eligibleStudent.setCgpa(new BigDecimal("6.80"));
        eligibleStudent.setActiveBacklogs(2);
        eligibleStudent.setBranch("ME");

        IneligibleStudentException ex = assertThrows(
                IneligibleStudentException.class,
                () -> eligibilityService.assertEligibleToApply(eligibleStudent, dreamDrive)
        );

        assertTrue(ex.getMessage().contains("CGPA"));
        assertTrue(ex.getMessage().contains("Active backlogs"));
        assertTrue(ex.getMessage().contains("Branch ME"));
    }

    @Test
    void assertEligibleToApplyBlocksSameTierOfferAndAllowsHigherTierUpgrade() {
        eligibleStudent.setPlaced(true);
        eligibleStudent.setHighestOfferTier(OfferTier.REGULAR);

        PlacementDrive regularDrive = PlacementDrive.builder()
                .id(11L)
                .companyName("Infosys")
                .roleTitle("Systems Engineer")
                .packageLpa(new BigDecimal("6.50"))
                .offerTier(OfferTier.REGULAR)
                .driveStatus(DriveStatus.OPEN)
                .minCgpa(new BigDecimal("6.00"))
                .maxActiveBacklogs(0)
                .graduationYear(2026)
                .minTenthPercent(new BigDecimal("60.00"))
                .minTwelfthPercent(new BigDecimal("60.00"))
                .allowedBranches(Set.of("CSE"))
                .build();

        IneligibleStudentException ex = assertThrows(
                IneligibleStudentException.class,
                () -> eligibilityService.assertEligibleToApply(eligibleStudent, regularDrive)
        );
        assertTrue(ex.getMessage().contains("already holds a REGULAR offer"));

        assertDoesNotThrow(() -> eligibilityService.assertEligibleToApply(eligibleStudent, dreamDrive));
    }
}
