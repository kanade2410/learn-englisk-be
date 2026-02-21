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
@Document("vocab_progress")
public class VocabProgress {

    @Id
    private String id;

    private String userId;
    private String wordId;
    private boolean known;
    private Instant lastReviewed;
}
