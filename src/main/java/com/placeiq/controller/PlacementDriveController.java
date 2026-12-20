package com.placeiq.controller;

import com.placeiq.dto.request.PlacementDriveRequest;
import com.placeiq.dto.response.PagedResponse;
import com.placeiq.dto.response.PlacementDriveResponse;
import com.placeiq.dto.response.StudentResponse;
import com.placeiq.entity.enums.DriveStatus;
import com.placeiq.service.EligibilityService;
import com.placeiq.service.PlacementDriveService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/drives")
@RequiredArgsConstructor
@Tag(name = "Placement Drives")
public class PlacementDriveController {

    private final PlacementDriveService driveService;
    private final EligibilityService eligibilityService;

    @PostMapping
    public ResponseEntity<PlacementDriveResponse> create(@Valid @RequestBody PlacementDriveRequest body) {
        return ResponseEntity.status(HttpStatus.CREATED).body(driveService.createDrive(body));
    }

    @GetMapping("/{id}")
    public PlacementDriveResponse findOne(@PathVariable Long id) {
        return driveService.getDriveById(id);
    }

    @GetMapping
    public PagedResponse<PlacementDriveResponse> list(
            @RequestParam(required = false) String companyName,
            @RequestParam(required = false) DriveStatus status,
            @PageableDefault(size = 20, sort = "driveDate") Pageable pageable
    ) {
        return driveService.getDrives(companyName, status, pageable);
    }

    @PutMapping("/{id}")
    public PlacementDriveResponse update(@PathVariable Long id, @Valid @RequestBody PlacementDriveRequest body) {
        return driveService.updateDrive(id, body);
    }

    @GetMapping("/{driveId}/eligible-students")
    public PagedResponse<StudentResponse> listEligibleStudents(
            @PathVariable Long driveId,
            @PageableDefault(size = 20, sort = "cgpa") Pageable pageable
    ) {
        return eligibilityService.getEligibleStudentsForDrive(driveId, pageable);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> remove(@PathVariable Long id) {
        driveService.deleteDrive(id);
        return ResponseEntity.noContent().build();
    }
}
