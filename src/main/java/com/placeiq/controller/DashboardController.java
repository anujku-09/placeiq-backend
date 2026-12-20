package com.placeiq.controller;

import com.placeiq.dto.response.BranchStatsResponse;
import com.placeiq.dto.response.DashboardSummaryResponse;
import com.placeiq.service.DashboardService;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/dashboard")
@RequiredArgsConstructor
@Tag(name = "Dashboard Analytics")
public class DashboardController {

    private final DashboardService dashboardService;

    @GetMapping("/summary")
    public DashboardSummaryResponse summary() {
        return dashboardService.getSummary();
    }

    @GetMapping("/branch-stats")
    public List<BranchStatsResponse> branchStats() {
        return dashboardService.getBranchStats();
    }
}
