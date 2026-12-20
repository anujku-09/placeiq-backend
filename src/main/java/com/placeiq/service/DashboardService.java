package com.placeiq.service;

import com.placeiq.dto.response.BranchStatsResponse;
import com.placeiq.dto.response.DashboardSummaryResponse;

import java.util.List;

public interface DashboardService {

    DashboardSummaryResponse getSummary();

    List<BranchStatsResponse> getBranchStats();
}
