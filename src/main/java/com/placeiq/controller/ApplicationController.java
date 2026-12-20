package com.placeiq.controller;

import com.placeiq.dto.request.ApplicationCreateRequest;
import com.placeiq.dto.request.ApplicationStatusUpdateRequest;
import com.placeiq.dto.response.ApplicationResponse;
import com.placeiq.dto.response.PagedResponse;
import com.placeiq.service.ApplicationService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/applications")
@RequiredArgsConstructor
@Tag(name = "Applications")
public class ApplicationController {

    private final ApplicationService applicationService;

    @PostMapping
    public ResponseEntity<ApplicationResponse> apply(@Valid @RequestBody ApplicationCreateRequest body) {
        return ResponseEntity.status(HttpStatus.CREATED).body(applicationService.applyToDrive(body));
    }

    @PatchMapping("/{id}/status")
    public ApplicationResponse changeStatus(
            @PathVariable Long id,
            @Valid @RequestBody ApplicationStatusUpdateRequest body
    ) {
        return applicationService.updateStatus(id, body);
    }

    @GetMapping("/{id}")
    public ApplicationResponse findOne(@PathVariable Long id) {
        return applicationService.getApplicationById(id);
    }

    @GetMapping("/student/{studentId}")
    public List<ApplicationResponse> listByStudent(@PathVariable Long studentId) {
        return applicationService.getApplicationsByStudent(studentId);
    }

    @GetMapping("/drive/{driveId}")
    public PagedResponse<ApplicationResponse> listByDrive(
            @PathVariable Long driveId,
            @PageableDefault(size = 20, sort = "createdAt") Pageable pageable
    ) {
        return applicationService.getApplicationsByDrive(driveId, pageable);
    }
}
