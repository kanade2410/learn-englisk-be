package com.example.lean_englisk.controller;

import com.example.lean_englisk.dto.ApiResponse;
import com.example.lean_englisk.service.UserProgressService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/user")
@RequiredArgsConstructor
public class UserProgressController {

    private final UserProgressService progressService;

    @GetMapping("/progress")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getProgress(Authentication auth) {
        String userId = (String) auth.getPrincipal();
        return ResponseEntity.ok(ApiResponse.success(progressService.getProgress(userId)));
    }

    @PostMapping("/progress/sync")
    public ResponseEntity<ApiResponse<Map<String, Object>>> syncProgress(Authentication auth) {
        String userId = (String) auth.getPrincipal();
        return ResponseEntity.ok(ApiResponse.success(progressService.getProgress(userId)));
    }

    @GetMapping("/predicted-score")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getPredictedScore(Authentication auth) {
        String userId = (String) auth.getPrincipal();
        return ResponseEntity.ok(ApiResponse.success(progressService.getPredictedScore(userId)));
    }

    @GetMapping("/stats")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getStats(Authentication auth) {
        String userId = (String) auth.getPrincipal();
        return ResponseEntity.ok(ApiResponse.success(progressService.getStats(userId)));
    }

    @GetMapping("/activity")
    public ResponseEntity<ApiResponse<List<Map<String, Object>>>> getActivity(
            @RequestParam int year,
            Authentication auth) {
        String userId = (String) auth.getPrincipal();
        return ResponseEntity.ok(ApiResponse.success(progressService.getActivity(userId, year)));
    }

    @GetMapping("/courses/in-progress")
    public ResponseEntity<ApiResponse<List<Map<String, Object>>>> getInProgressCourses(Authentication auth) {
        String userId = (String) auth.getPrincipal();
        return ResponseEntity.ok(ApiResponse.success(progressService.getInProgressCourses(userId)));
    }

    @GetMapping("/milestones")
    public ResponseEntity<ApiResponse<List<Map<String, Object>>>> getMilestones(
            @RequestParam(defaultValue = "5") int limit,
            Authentication auth) {
        String userId = (String) auth.getPrincipal();
        return ResponseEntity.ok(ApiResponse.success(progressService.getMilestones(userId, limit)));
    }
}
