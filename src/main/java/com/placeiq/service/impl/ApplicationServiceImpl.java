package com.placeiq.service.impl;

import com.placeiq.dto.request.ApplicationCreateRequest;
import com.placeiq.dto.request.ApplicationStatusUpdateRequest;
import com.placeiq.dto.response.ApplicationResponse;
import com.placeiq.dto.response.PagedResponse;
import com.placeiq.entity.Application;
import com.placeiq.entity.PlacementDrive;
import com.placeiq.entity.Student;
import com.placeiq.entity.enums.ApplicationStatus;
import com.placeiq.entity.enums.DriveStatus;
import com.placeiq.exception.DuplicateApplicationException;
import com.placeiq.exception.InvalidStateTransitionException;
import com.placeiq.exception.ResourceNotFoundException;
import com.placeiq.mapper.ApplicationMapper;
import com.placeiq.repository.ApplicationRepository;
import com.placeiq.repository.PlacementDriveRepository;
import com.placeiq.repository.StudentRepository;
import com.placeiq.service.ApplicationService;
import com.placeiq.service.EligibilityService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Coordinates transactional application submission and lifecycle transitions.
 * Marking mutations {@link Transactional} guarantees that checks and writes execute
 * inside a single atomic unit of work.
 */
@Service
@RequiredArgsConstructor
public class ApplicationServiceImpl implements ApplicationService {

    private final ApplicationRepository applicationRepository;
    private final StudentRepository studentRepository;
    private final PlacementDriveRepository driveRepository;
    private final EligibilityService eligibilityService;
    private final ApplicationMapper applicationMapper;

    @Override
    @Transactional
    public ApplicationResponse applyToDrive(ApplicationCreateRequest request) {
        Student student = studentRepository.findById(request.studentId())
                .orElseThrow(() -> new ResourceNotFoundException("Student not found with id: " + request.studentId()));

        PlacementDrive drive = driveRepository.findWithBranchesById(request.driveId())
                .orElseThrow(() -> new ResourceNotFoundException("Placement drive not found with id: " + request.driveId()));

        if (drive.getDriveStatus() != DriveStatus.OPEN) {
            throw new InvalidStateTransitionException(
                    "Drive " + drive.getId() + " is not open for applications (status: " + drive.getDriveStatus() + ")"
            );
        }

        if (applicationRepository.existsByStudentIdAndDriveId(student.getId(), drive.getId())) {
            throw new DuplicateApplicationException(
                    "Student " + student.getId() + " has already applied to drive " + drive.getId()
            );
        }

        // Re-verify both academic criteria and the offer-tier upgrade rule before persisting.
        eligibilityService.assertEligibleToApply(student, drive);

        Application application = Application.builder()
                .student(student)
                .drive(drive)
                .status(ApplicationStatus.APPLIED)
                .remarks(request.remarks() == null ? null : request.remarks().trim())
                .build();

        return applicationMapper.toResponse(applicationRepository.save(application));
    }

    @Override
    @Transactional
    public ApplicationResponse updateStatus(Long applicationId, ApplicationStatusUpdateRequest request) {
        Application application = applicationRepository.findWithDetailsById(applicationId)
                .orElseThrow(() -> new ResourceNotFoundException("Application not found with id: " + applicationId));

        ApplicationStatus current = application.getStatus();
        ApplicationStatus target = request.status();

        if (!current.canTransitionTo(target)) {
            throw new InvalidStateTransitionException(
                    "Invalid status transition from " + current + " to " + target
                            + ". Allowed next statuses: " + current.allowedNextStatuses()
            );
        }

        application.setStatus(target);
        if (request.remarks() != null) {
            application.setRemarks(request.remarks().trim());
        }

        return applicationMapper.toResponse(applicationRepository.save(application));
    }

    @Override
    @Transactional(readOnly = true)
    public ApplicationResponse getApplicationById(Long id) {
        Application application = applicationRepository.findWithDetailsById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Application not found with id: " + id));
        return applicationMapper.toResponse(application);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ApplicationResponse> getApplicationsByStudent(Long studentId) {
        if (!studentRepository.existsById(studentId)) {
            throw new ResourceNotFoundException("Student not found with id: " + studentId);
        }
        return applicationRepository.findByStudentIdOrderByCreatedAtDesc(studentId)
                .stream()
                .map(applicationMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public PagedResponse<ApplicationResponse> getApplicationsByDrive(Long driveId, Pageable pageable) {
        if (!driveRepository.existsById(driveId)) {
            throw new ResourceNotFoundException("Placement drive not found with id: " + driveId);
        }
        Page<ApplicationResponse> page = applicationRepository.findByDriveId(driveId, pageable)
                .map(applicationMapper::toResponse);
        return PagedResponse.from(page);
    }
}
