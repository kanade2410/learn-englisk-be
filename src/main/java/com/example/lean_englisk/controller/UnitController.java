package com.example.lean_englisk.controller;

import com.example.lean_englisk.dto.ApiResponse;
import com.example.lean_englisk.dto.lesson.UnitWithLessonsDto;
import com.example.lean_englisk.service.LessonService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/units")
@RequiredArgsConstructor
public class UnitController {

    private final LessonService lessonService;

    @GetMapping
    public ResponseEntity<ApiResponse<List<UnitWithLessonsDto>>> getAllUnits(Authentication auth) {
        String userId = (String) auth.getPrincipal();
        List<UnitWithLessonsDto> units = lessonService.getAllUnitsWithLessons(userId);
        return ResponseEntity.ok(ApiResponse.success(units));
    }
}
