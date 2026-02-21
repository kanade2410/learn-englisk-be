package com.example.lean_englisk.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document("lesson_progress")
public class LessonProgress {

    @Id
    private String id;

    private String userId;
    private String lessonId;
    private int stars;      // 0-3
    private int score;      // 0-100
    private Instant completedAt;
}
