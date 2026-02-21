package com.example.lean_englisk.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document("questions")
public class Question {

    @Id
    private String id;

    private String lessonId;
    private String type;          // SELECT_IMAGE, SELECT_WORD, ARRANGE_SENTENCE
    private String question;      // Prompt text (Vietnamese)
    private List<String> options; // Choices
    private Object correctAnswer; // String for SELECT, List<String> for ARRANGE
    private String image;         // Image URL (for SELECT_IMAGE)
    private String audio;         // Audio URL (for listening)
}
