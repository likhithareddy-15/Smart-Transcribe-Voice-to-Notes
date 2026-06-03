package com.smarttranscribe.controller;

import com.smarttranscribe.dto.ApiResponse;
import com.smarttranscribe.dto.DashboardStats;
import com.smarttranscribe.entity.ActivityLog;
import com.smarttranscribe.service.DashboardService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/dashboard")
@RequiredArgsConstructor
public class DashboardController {

    private final DashboardService dashboardService;

    @GetMapping("/stats")
    public ResponseEntity<ApiResponse<DashboardStats>> getStats(
            @AuthenticationPrincipal UserDetails userDetails) {
        DashboardStats stats = dashboardService.getStats(userDetails.getUsername());
        return ResponseEntity.ok(ApiResponse.success(stats));
    }

    @GetMapping("/activity")
    public ResponseEntity<ApiResponse<List<ActivityLog>>> getRecentActivity(
            @AuthenticationPrincipal UserDetails userDetails) {
        List<ActivityLog> activity = dashboardService.getRecentActivity(userDetails.getUsername());
        return ResponseEntity.ok(ApiResponse.success(activity));
    }
}
