package com.example.lean_englisk.controller;

import com.example.lean_englisk.dto.ApiResponse;
import com.example.lean_englisk.model.VocabProgress;
import com.example.lean_englisk.model.VocabWord;
import com.example.lean_englisk.service.VocabService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/vocab")
@RequiredArgsConstructor
public class VocabController {

    private final VocabService vocabService;

    @GetMapping("/ranges")
    public ResponseEntity<ApiResponse<List<Map<String, Object>>>> getRanges(Authentication auth) {
        String userId = (String) auth.getPrincipal();
        List<Map<String, Object>> ranges = vocabService.getRangesWithStats(userId);
        return ResponseEntity.ok(ApiResponse.success(ranges));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<VocabWord>>> getVocab(@RequestParam String range) {
        List<VocabWord> words = vocabService.getVocabByRange(range);
        return ResponseEntity.ok(ApiResponse.success(words));
    }

    @PostMapping("/progress")
    public ResponseEntity<ApiResponse<VocabProgress>> updateProgress(
            @RequestBody Map<String, Object> body,
            Authentication auth) {
        String userId = (String) auth.getPrincipal();
        String wordId = (String) body.get("wordId");
        boolean known = (Boolean) body.get("known");
        VocabProgress progress = vocabService.updateProgress(userId, wordId, known);
        return ResponseEntity.ok(ApiResponse.success(progress));
    }

    @GetMapping("/progress")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getProgress(
            @RequestParam String range,
            Authentication auth) {
        String userId = (String) auth.getPrincipal();
        Map<String, Object> progress = vocabService.getProgressByRange(userId, range);
        return ResponseEntity.ok(ApiResponse.success(progress));
    }
}
