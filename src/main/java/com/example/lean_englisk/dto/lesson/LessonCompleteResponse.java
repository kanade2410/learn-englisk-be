package com.example.lean_englisk.dto.lesson;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LessonCompleteResponse {
    private int stars;
    private int score;
    private int xpEarned;
    private int pointsEarned;
}
