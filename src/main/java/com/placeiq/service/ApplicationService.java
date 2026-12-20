package com.placeiq.service;

import com.placeiq.dto.request.ApplicationCreateRequest;
import com.placeiq.dto.request.ApplicationStatusUpdateRequest;
import com.placeiq.dto.response.ApplicationResponse;
import com.placeiq.dto.response.PagedResponse;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface ApplicationService {

    ApplicationResponse applyToDrive(ApplicationCreateRequest request);

    ApplicationResponse updateStatus(Long applicationId, ApplicationStatusUpdateRequest request);

    ApplicationResponse getApplicationById(Long id);

    List<ApplicationResponse> getApplicationsByStudent(Long studentId);

    PagedResponse<ApplicationResponse> getApplicationsByDrive(Long driveId, Pageable pageable);
}
