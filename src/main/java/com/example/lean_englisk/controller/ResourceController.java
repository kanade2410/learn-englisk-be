package com.example.lean_englisk.controller;

import com.example.lean_englisk.dto.ApiResponse;
import com.example.lean_englisk.model.LearningResource;
import com.example.lean_englisk.model.SavedVocab;
import com.example.lean_englisk.service.LearningResourceService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/resources")
@RequiredArgsConstructor
public class ResourceController {

    private final LearningResourceService resourceService;

    @GetMapping
    public ResponseEntity<ApiResponse<List<LearningResource>>> getAll() {
        List<LearningResource> resources = resourceService.getAllResources();
        return ResponseEntity.ok(ApiResponse.success(resources));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<LearningResource>> getById(@PathVariable String id) {
        LearningResource resource = resourceService.getResourceById(id);
        return ResponseEntity.ok(ApiResponse.success(resource));
    }

    @PostMapping("/{id}/vocab/save")
    public ResponseEntity<ApiResponse<SavedVocab>> saveVocab(
            @PathVariable String id,
            @RequestBody Map<String, Object> body,
            Authentication auth) {
        String userId = (String) auth.getPrincipal();
        String vocabId = (String) body.get("vocabId");
        boolean favorite = body.containsKey("favorite") && (Boolean) body.get("favorite");
        boolean highlighted = body.containsKey("highlighted") && (Boolean) body.get("highlighted");
        SavedVocab saved = resourceService.saveVocab(userId, id, vocabId, favorite, highlighted);
        return ResponseEntity.ok(ApiResponse.success(saved));
    }
}
