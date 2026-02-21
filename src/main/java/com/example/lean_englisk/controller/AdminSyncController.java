package com.example.lean_englisk.controller;

import com.example.lean_englisk.dto.ApiResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;

@Slf4j
@RestController
@RequestMapping("/api/admin/sync")
public class AdminSyncController {

    private static final int MAX_STORED_JOBS = 50;
    private final Map<String, Map<String, Object>> syncJobs = new ConcurrentHashMap<>();

    @PostMapping("/drive")
    public ResponseEntity<ApiResponse<Map<String, Object>>> startSync() {
        // Evict old jobs if we exceed the limit
        if (syncJobs.size() >= MAX_STORED_JOBS) {
            syncJobs.keySet().stream()
                    .sorted()
                    .limit(syncJobs.size() - MAX_STORED_JOBS + 1)
                    .forEach(syncJobs::remove);
        }

        String jobId = "sync-" + System.currentTimeMillis();

        Map<String, Object> status = new ConcurrentHashMap<>();
        status.put("jobId", jobId);
        status.put("progress", 0);
        status.put("status", "running");
        syncJobs.put(jobId, status);

        // In production: replace with a real Google Drive API integration
        // For now, simulate completion asynchronously
        CompletableFuture.runAsync(() -> runSyncJob(status));

        return ResponseEntity.ok(ApiResponse.success(Map.of("jobId", jobId, "status", "started")));
    }

    private void runSyncJob(Map<String, Object> status) {
        try {
            for (int i = 10; i <= 100; i += 10) {
                Thread.sleep(500);
                status.put("progress", i);
            }
            status.put("status", "completed");
            status.put("details", Map.of(
                    "newWords", 42,
                    "updated", 15,
                    "skipped", 3,
                    "lastSyncTime", Instant.now().toString()
            ));
        } catch (InterruptedException e) {
            log.warn("Sync job interrupted", e);
            status.put("status", "failed");
            Thread.currentThread().interrupt();
        } catch (Exception e) {
            log.error("Sync job failed", e);
            status.put("status", "failed");
        }
    }

    @GetMapping("/status")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getStatus(
            @RequestParam(required = false) String jobId) {
        if (jobId != null && syncJobs.containsKey(jobId)) {
            return ResponseEntity.ok(ApiResponse.success(syncJobs.get(jobId)));
        }

        // Return latest job status
        if (!syncJobs.isEmpty()) {
            String latestKey = syncJobs.keySet().stream()
                    .max(String::compareTo)
                    .orElse(null);
            if (latestKey != null) {
                return ResponseEntity.ok(ApiResponse.success(syncJobs.get(latestKey)));
            }
        }

        return ResponseEntity.ok(ApiResponse.success(Map.of(
                "progress", 0,
                "status", "idle"
        )));
    }
}

