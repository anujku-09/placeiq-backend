package com.placeiq.service;

import com.placeiq.dto.request.PlacementDriveRequest;
import com.placeiq.dto.response.PagedResponse;
import com.placeiq.dto.response.PlacementDriveResponse;
import com.placeiq.entity.enums.DriveStatus;
import org.springframework.data.domain.Pageable;

public interface PlacementDriveService {

    PlacementDriveResponse createDrive(PlacementDriveRequest request);

    PlacementDriveResponse getDriveById(Long id);

    PagedResponse<PlacementDriveResponse> getDrives(String companyName, DriveStatus status, Pageable pageable);

    PlacementDriveResponse updateDrive(Long id, PlacementDriveRequest request);

    void deleteDrive(Long id);
}
