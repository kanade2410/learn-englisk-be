package com.example.lean_englisk.controller;

import com.example.lean_englisk.dto.ApiResponse;
import com.example.lean_englisk.service.AdminStatsService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin/stats")
@RequiredArgsConstructor
public class AdminStatsController {

    private final AdminStatsService statsService;

    @GetMapping("/users")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getUserStats() {
        return ResponseEntity.ok(ApiResponse.success(statsService.getUserStats()));
    }

    @GetMapping("/growth")
    public ResponseEntity<ApiResponse<List<Map<String, Object>>>> getGrowth() {
        return ResponseEntity.ok(ApiResponse.success(statsService.getGrowthData()));
    }

    @GetMapping("/scores")
    public ResponseEntity<ApiResponse<List<Map<String, Object>>>> getScores() {
        return ResponseEntity.ok(ApiResponse.success(statsService.getScoreDistribution()));
    }

    @GetMapping("/activity")
    public ResponseEntity<ApiResponse<List<Map<String, Object>>>> getActivity() {
        return ResponseEntity.ok(ApiResponse.success(statsService.getActivityTrends()));
    }
}
