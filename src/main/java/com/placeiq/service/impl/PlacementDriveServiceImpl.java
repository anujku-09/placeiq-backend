package com.placeiq.service.impl;

import com.placeiq.dto.request.PlacementDriveRequest;
import com.placeiq.dto.response.PagedResponse;
import com.placeiq.dto.response.PlacementDriveResponse;
import com.placeiq.entity.PlacementDrive;
import com.placeiq.entity.enums.DriveStatus;
import com.placeiq.exception.ResourceNotFoundException;
import com.placeiq.mapper.PlacementDriveMapper;
import com.placeiq.repository.PlacementDriveRepository;
import com.placeiq.service.PlacementDriveService;
import com.placeiq.specification.PlacementDriveSpecification;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Manages placement drive CRUD operations and validates cross-field date rules.
 */
@Service
@RequiredArgsConstructor
public class PlacementDriveServiceImpl implements PlacementDriveService {

    private final PlacementDriveRepository driveRepository;
    private final PlacementDriveMapper driveMapper;

    @Override
    @Transactional
    public PlacementDriveResponse createDrive(PlacementDriveRequest request) {
        validateDates(request);
        PlacementDrive saved = driveRepository.save(driveMapper.toEntity(request));
        return driveMapper.toResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public PlacementDriveResponse getDriveById(Long id) {
        return driveMapper.toResponse(findDriveWithBranches(id));
    }

    @Override
    @Transactional(readOnly = true)
    public PagedResponse<PlacementDriveResponse> getDrives(String companyName, DriveStatus status, Pageable pageable) {
        Page<PlacementDriveResponse> page = driveRepository
                .findAll(PlacementDriveSpecification.withFilters(companyName, status), pageable)
                .map(driveMapper::toResponse);
        return PagedResponse.from(page);
    }

    @Override
    @Transactional
    public PlacementDriveResponse updateDrive(Long id, PlacementDriveRequest request) {
        validateDates(request);
        PlacementDrive drive = findDriveWithBranches(id);
        driveMapper.updateEntity(drive, request);
        return driveMapper.toResponse(driveRepository.save(drive));
    }

    @Override
    @Transactional
    public void deleteDrive(Long id) {
        PlacementDrive drive = driveRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Placement drive not found with id: " + id));
        driveRepository.delete(drive);
    }

    private PlacementDrive findDriveWithBranches(Long id) {
        return driveRepository.findWithBranchesById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Placement drive not found with id: " + id));
    }

    private void validateDates(PlacementDriveRequest request) {
        if (request.applicationDeadline().isAfter(request.driveDate())) {
            throw new IllegalArgumentException("Application deadline cannot be after the drive date");
        }
    }
}
