package com.placeiq.service;

import com.placeiq.dto.response.PagedResponse;
import com.placeiq.dto.response.StudentResponse;
import com.placeiq.entity.PlacementDrive;
import com.placeiq.entity.Student;
import org.springframework.data.domain.Pageable;

public interface EligibilityService {

    PagedResponse<StudentResponse> getEligibleStudentsForDrive(Long driveId, Pageable pageable);

    /**
     * Validates both academic eligibility criteria and the campus offer-tier upgrade rule.
     * Throws {@link com.placeiq.exception.IneligibleStudentException} if any check fails.
     */
    void assertEligibleToApply(Student student, PlacementDrive drive);
}
