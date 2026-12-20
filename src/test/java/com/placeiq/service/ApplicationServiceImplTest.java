package com.placeiq.service;

import com.placeiq.dto.request.ApplicationCreateRequest;
import com.placeiq.dto.request.ApplicationStatusUpdateRequest;
import com.placeiq.dto.response.ApplicationResponse;
import com.placeiq.entity.Application;
import com.placeiq.entity.PlacementDrive;
import com.placeiq.entity.Student;
import com.placeiq.entity.enums.ApplicationStatus;
import com.placeiq.entity.enums.DriveStatus;
import com.placeiq.entity.enums.OfferTier;
import com.placeiq.exception.DuplicateApplicationException;
import com.placeiq.exception.IneligibleStudentException;
import com.placeiq.exception.InvalidStateTransitionException;
import com.placeiq.mapper.ApplicationMapper;
import com.placeiq.repository.ApplicationRepository;
import com.placeiq.repository.PlacementDriveRepository;
import com.placeiq.repository.StudentRepository;
import com.placeiq.service.impl.ApplicationServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ApplicationServiceImplTest {

    @Mock
    private ApplicationRepository applicationRepository;

    @Mock
    private StudentRepository studentRepository;

    @Mock
    private PlacementDriveRepository driveRepository;

    @Mock
    private EligibilityService eligibilityService;

    @Mock
    private ApplicationMapper applicationMapper;

    @InjectMocks
    private ApplicationServiceImpl applicationService;

    private Student student;
    private PlacementDrive openDrive;

    @BeforeEach
    void setUp() {
        student = Student.builder()
                .id(1L)
                .rollNumber("22CSE001")
                .fullName("Aarav Sharma")
                .branch("CSE")
                .graduationYear(2026)
                .cgpa(new BigDecimal("8.80"))
                .activeBacklogs(0)
                .tenthPercent(new BigDecimal("92.00"))
                .twelfthPercent(new BigDecimal("90.00"))
                .placed(false)
                .build();

        openDrive = PlacementDrive.builder()
                .id(2L)
                .companyName("Amazon")
                .roleTitle("SDE-1")
                .packageLpa(new BigDecimal("24.00"))
                .offerTier(OfferTier.DREAM)
                .driveStatus(DriveStatus.OPEN)
                .minCgpa(new BigDecimal("7.50"))
                .maxActiveBacklogs(0)
                .graduationYear(2026)
                .minTenthPercent(new BigDecimal("75.00"))
                .minTwelfthPercent(new BigDecimal("75.00"))
                .allowedBranches(Set.of("CSE", "IT"))
                .build();
    }

    @Test
    void applyToDrivePersistsAppliedApplicationWhenEligible() {
        ApplicationCreateRequest request = new ApplicationCreateRequest(1L, 2L, "Excited to apply");
        Application saved = Application.builder()
                .id(100L)
                .student(student)
                .drive(openDrive)
                .status(ApplicationStatus.APPLIED)
                .remarks("Excited to apply")
                .build();
        ApplicationResponse expected = new ApplicationResponse(
                100L, 1L, "22CSE001", "Aarav Sharma", "CSE",
                2L, "Amazon", "SDE-1", OfferTier.DREAM, new BigDecimal("24.00"),
                ApplicationStatus.APPLIED, "Excited to apply", null, null
        );

        when(studentRepository.findById(1L)).thenReturn(Optional.of(student));
        when(driveRepository.findWithBranchesById(2L)).thenReturn(Optional.of(openDrive));
        when(applicationRepository.existsByStudentIdAndDriveId(1L, 2L)).thenReturn(false);
        doNothing().when(eligibilityService).assertEligibleToApply(student, openDrive);
        when(applicationRepository.save(any(Application.class))).thenReturn(saved);
        when(applicationMapper.toResponse(saved)).thenReturn(expected);

        ApplicationResponse result = applicationService.applyToDrive(request);

        assertEquals(ApplicationStatus.APPLIED, result.status());
        assertEquals(100L, result.id());
        verify(applicationRepository).save(any(Application.class));
    }

    @Test
    void applyToDriveBlocksDuplicateApplication() {
        when(studentRepository.findById(1L)).thenReturn(Optional.of(student));
        when(driveRepository.findWithBranchesById(2L)).thenReturn(Optional.of(openDrive));
        when(applicationRepository.existsByStudentIdAndDriveId(1L, 2L)).thenReturn(true);

        assertThrows(
                DuplicateApplicationException.class,
                () -> applicationService.applyToDrive(new ApplicationCreateRequest(1L, 2L, null))
        );
        verify(applicationRepository, never()).save(any());
    }

    @Test
    void applyToDriveBlocksClosedDrive() {
        openDrive.setDriveStatus(DriveStatus.CLOSED);
        when(studentRepository.findById(1L)).thenReturn(Optional.of(student));
        when(driveRepository.findWithBranchesById(2L)).thenReturn(Optional.of(openDrive));

        assertThrows(
                InvalidStateTransitionException.class,
                () -> applicationService.applyToDrive(new ApplicationCreateRequest(1L, 2L, null))
        );
        verify(applicationRepository, never()).save(any());
    }

    @Test
    void applyToDriveBlocksIneligibleOrTierRestrictedStudent() {
        when(studentRepository.findById(1L)).thenReturn(Optional.of(student));
        when(driveRepository.findWithBranchesById(2L)).thenReturn(Optional.of(openDrive));
        when(applicationRepository.existsByStudentIdAndDriveId(1L, 2L)).thenReturn(false);
        doThrow(new IneligibleStudentException("Student already holds a DREAM offer"))
                .when(eligibilityService).assertEligibleToApply(student, openDrive);

        assertThrows(
                IneligibleStudentException.class,
                () -> applicationService.applyToDrive(new ApplicationCreateRequest(1L, 2L, null))
        );
        verify(applicationRepository, never()).save(any());
    }

    @Test
    void updateStatusAllowsValidTransitionFromAppliedToShortlisted() {
        Application application = Application.builder()
                .id(100L)
                .student(student)
                .drive(openDrive)
                .status(ApplicationStatus.APPLIED)
                .build();
        ApplicationResponse expected = new ApplicationResponse(
                100L, 1L, "22CSE001", "Aarav Sharma", "CSE",
                2L, "Amazon", "SDE-1", OfferTier.DREAM, new BigDecimal("24.00"),
                ApplicationStatus.SHORTLISTED, "Cleared OA", null, null
        );

        when(applicationRepository.findWithDetailsById(100L)).thenReturn(Optional.of(application));
        when(applicationRepository.save(application)).thenReturn(application);
        when(applicationMapper.toResponse(application)).thenReturn(expected);

        ApplicationResponse result = applicationService.updateStatus(
                100L, new ApplicationStatusUpdateRequest(ApplicationStatus.SHORTLISTED, "Cleared OA")
        );

        assertEquals(ApplicationStatus.SHORTLISTED, result.status());
    }

    @Test
    void updateStatusRejectsInvalidTransitionFromAppliedToSelected() {
        Application application = Application.builder()
                .id(100L)
                .student(student)
                .drive(openDrive)
                .status(ApplicationStatus.APPLIED)
                .build();
        when(applicationRepository.findWithDetailsById(100L)).thenReturn(Optional.of(application));

        assertThrows(
                InvalidStateTransitionException.class,
                () -> applicationService.updateStatus(
                        100L, new ApplicationStatusUpdateRequest(ApplicationStatus.SELECTED, "Skip rounds")
                )
        );
        verify(applicationRepository, never()).save(any());
    }
}
