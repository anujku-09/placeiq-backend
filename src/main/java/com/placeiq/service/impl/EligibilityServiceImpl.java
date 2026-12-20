package com.placeiq.service.impl;

import com.placeiq.dto.response.PagedResponse;
import com.placeiq.dto.response.StudentResponse;
import com.placeiq.entity.PlacementDrive;
import com.placeiq.entity.Student;
import com.placeiq.exception.IneligibleStudentException;
import com.placeiq.exception.ResourceNotFoundException;
import com.placeiq.mapper.StudentMapper;
import com.placeiq.repository.PlacementDriveRepository;
import com.placeiq.repository.StudentRepository;
import com.placeiq.service.EligibilityService;
import com.placeiq.specification.StudentSpecification;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Evaluates drive eligibility both in SQL (via {@link StudentSpecification#eligibleForDrive})
 * for paginated listings and in-memory for actionable single-student validation errors.
 */
@Service
@RequiredArgsConstructor
public class EligibilityServiceImpl implements EligibilityService {

    private final PlacementDriveRepository driveRepository;
    private final StudentRepository studentRepository;
    private final StudentMapper studentMapper;

    @Override
    @Transactional(readOnly = true)
    public PagedResponse<StudentResponse> getEligibleStudentsForDrive(Long driveId, Pageable pageable) {
        PlacementDrive drive = driveRepository.findWithBranchesById(driveId)
                .orElseThrow(() -> new ResourceNotFoundException("Placement drive not found with id: " + driveId));

        Page<StudentResponse> page = studentRepository
                .findAll(StudentSpecification.eligibleForDrive(drive), pageable)
                .map(studentMapper::toResponse);

        return PagedResponse.from(page);
    }

    @Override
    public void assertEligibleToApply(Student student, PlacementDrive drive) {
        List<String> reasons = new ArrayList<>();

        if (student.getCgpa().compareTo(drive.getMinCgpa()) < 0) {
            reasons.add("CGPA " + student.getCgpa() + " is below minimum " + drive.getMinCgpa());
        }
        if (student.getActiveBacklogs() > drive.getMaxActiveBacklogs()) {
            reasons.add("Active backlogs " + student.getActiveBacklogs()
                    + " exceed maximum " + drive.getMaxActiveBacklogs());
        }
        if (!student.getGraduationYear().equals(drive.getGraduationYear())) {
            reasons.add("Graduation year " + student.getGraduationYear()
                    + " does not match required " + drive.getGraduationYear());
        }
        if (student.getTenthPercent().compareTo(drive.getMinTenthPercent()) < 0) {
            reasons.add("10th percentage " + student.getTenthPercent()
                    + " is below minimum " + drive.getMinTenthPercent());
        }
        if (student.getTwelfthPercent().compareTo(drive.getMinTwelfthPercent()) < 0) {
            reasons.add("12th percentage " + student.getTwelfthPercent()
                    + " is below minimum " + drive.getMinTwelfthPercent());
        }

        Set<String> allowedBranches = drive.getAllowedBranches().stream()
                .map(b -> b.trim().toUpperCase(Locale.ROOT))
                .collect(Collectors.toSet());
        String studentBranch = student.getBranch().trim().toUpperCase(Locale.ROOT);
        if (!allowedBranches.isEmpty() && !allowedBranches.contains(studentBranch)) {
            reasons.add("Branch " + studentBranch + " is not in allowed branches " + allowedBranches);
        }

        if (student.isPlaced() && !drive.getOfferTier().isStrictlyHigherThan(student.getHighestOfferTier())) {
            reasons.add("Student already holds a " + student.getHighestOfferTier()
                    + " offer and can only apply to strictly higher-tier drives than " + drive.getOfferTier());
        }

        if (!reasons.isEmpty()) {
            throw new IneligibleStudentException("Student is ineligible for drive " + drive.getId()
                    + ": " + String.join("; ", reasons));
        }
    }
}
