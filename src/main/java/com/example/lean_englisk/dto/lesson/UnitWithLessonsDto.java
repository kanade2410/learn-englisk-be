package com.example.lean_englisk.dto.lesson;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UnitWithLessonsDto {
    private String id;
    private String title;
    private String description;
    private int level;
    private String color;
    private List<LessonDto> lessons;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class LessonDto {
        private String id;
        private String title;
        private String type;
        private String status;    // locked, unlocked, completed
        private int stars;        // 0-3 (best attempt)
        private PositionDto position;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class PositionDto {
        private double x;
        private double y;
    }
}
