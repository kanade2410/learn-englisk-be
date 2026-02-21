package com.example.lean_englisk.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document("lessons")
public class Lesson {

    @Id
    private String id;

    private String unitId;
    private String title;       // "Say Hello"
    private String type;        // vocab, grammar, listening, quiz
    private int orderIndex;     // Order within the unit

    private Position position;  // Visual layout on path map

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Position {
        private double x;
        private double y;
    }
}
