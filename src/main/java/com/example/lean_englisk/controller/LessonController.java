package com.example.lean_englisk.controller;

import com.example.lean_englisk.dto.ApiResponse;
import com.example.lean_englisk.dto.lesson.LessonCompleteRequest;
import com.example.lean_englisk.dto.lesson.LessonCompleteResponse;
import com.example.lean_englisk.model.Lesson;
import com.example.lean_englisk.model.Question;
import com.example.lean_englisk.service.LessonService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/lessons")
@RequiredArgsConstructor
public class LessonController {

    private final LessonService lessonService;

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<Lesson>> getLesson(@PathVariable String id) {
        Lesson lesson = lessonService.getLessonById(id);
        return ResponseEntity.ok(ApiResponse.success(lesson));
    }

    @GetMapping("/{id}/questions")
    public ResponseEntity<ApiResponse<List<Question>>> getQuestions(@PathVariable String id) {
        List<Question> questions = lessonService.getQuestions(id);
        return ResponseEntity.ok(ApiResponse.success(questions));
    }

    @PostMapping("/{id}/complete")
    public ResponseEntity<ApiResponse<LessonCompleteResponse>> complete(
            @PathVariable String id,
            @Valid @RequestBody LessonCompleteRequest request,
            Authentication auth) {
        String userId = (String) auth.getPrincipal();
        LessonCompleteResponse response = lessonService.completeLesson(userId, id, request);
        return ResponseEntity.ok(ApiResponse.success(response));
    }
}
