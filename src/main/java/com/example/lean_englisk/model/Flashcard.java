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
@Document("flashcards")
public class Flashcard {

    @Id
    private String id;

    private String word;      // "Apple"
    private String meaning;   // "Quả táo"
    private String image;     // Image URL
    private String example;   // "I eat an apple every day."
    private String lessonId;  // Associated lesson (optional)
}
