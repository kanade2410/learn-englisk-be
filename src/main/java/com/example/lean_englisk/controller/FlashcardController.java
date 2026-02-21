package com.example.lean_englisk.controller;

import com.example.lean_englisk.dto.ApiResponse;
import com.example.lean_englisk.model.Flashcard;
import com.example.lean_englisk.model.FlashcardProgress;
import com.example.lean_englisk.service.FlashcardService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/flashcards")
@RequiredArgsConstructor
public class FlashcardController {

    private final FlashcardService flashcardService;

    @GetMapping
    public ResponseEntity<ApiResponse<List<Flashcard>>> getFlashcards(
            @RequestParam(required = false) String lessonId) {
        List<Flashcard> cards = flashcardService.getFlashcards(lessonId);
        return ResponseEntity.ok(ApiResponse.success(cards));
    }

    @PostMapping("/progress")
    public ResponseEntity<ApiResponse<FlashcardProgress>> updateProgress(
            @RequestBody Map<String, Object> body,
            Authentication auth) {
        String userId = (String) auth.getPrincipal();
        String cardId = (String) body.get("cardId");
        boolean mastered = (Boolean) body.get("mastered");
        FlashcardProgress progress = flashcardService.updateProgress(userId, cardId, mastered);
        return ResponseEntity.ok(ApiResponse.success(progress));
    }
}
