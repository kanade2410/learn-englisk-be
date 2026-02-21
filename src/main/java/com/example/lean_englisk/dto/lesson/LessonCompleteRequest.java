package com.example.lean_englisk.dto.lesson;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class LessonCompleteRequest {
    @Min(0) @Max(3)
    private int stars;

    @Min(0) @Max(100)
    private int score;
}
