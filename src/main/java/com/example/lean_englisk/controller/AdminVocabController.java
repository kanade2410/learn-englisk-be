package com.example.lean_englisk.controller;

import com.example.lean_englisk.dto.ApiResponse;
import com.example.lean_englisk.dto.PageMeta;
import com.example.lean_englisk.model.VocabWord;
import com.example.lean_englisk.service.AdminVocabService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Size;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin/vocab")
@RequiredArgsConstructor
@Validated
public class AdminVocabController {

    private final AdminVocabService adminVocabService;

    @GetMapping
    public ResponseEntity<ApiResponse<Object>> getVocab(
            @RequestParam(required = false) String part,
            @RequestParam(required = false) String range,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int limit) {
        Map<String, Object> result = adminVocabService.getVocabPaginated(part, range, page, limit);
        @SuppressWarnings("unchecked")
        List<VocabWord> data = (List<VocabWord>) result.get("data");
        PageMeta meta = (PageMeta) result.get("meta");
        return ResponseEntity.ok(ApiResponse.success(data, meta));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<VocabWord>> updateVocab(
            @PathVariable String id,
            @Valid @RequestBody VocabWord vocabWord) {
        VocabWord updated = adminVocabService.updateVocab(id, vocabWord);
        return ResponseEntity.ok(ApiResponse.success(updated));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteVocab(@PathVariable String id) {
        adminVocabService.deleteVocab(id);
        return ResponseEntity.ok(ApiResponse.success(null));
    }

    @PostMapping("/bulk")
    public ResponseEntity<ApiResponse<Map<String, Object>>> bulkInsert(
            @RequestBody @Size(max = 500, message = "Bulk insert limited to 500 items")
            List<@Valid VocabWord> items) {
        Map<String, Object> result = adminVocabService.bulkInsert(items);
        return ResponseEntity.ok(ApiResponse.success(result));
    }
}
