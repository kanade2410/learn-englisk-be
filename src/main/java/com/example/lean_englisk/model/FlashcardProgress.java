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
@Document("flashcard_progress")
public class FlashcardProgress {

    @Id
    private String id;

    private String userId;
    private String cardId;
    private boolean mastered;
    private Instant lastReviewed;
}
