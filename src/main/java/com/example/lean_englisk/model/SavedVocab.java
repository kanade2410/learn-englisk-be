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
@Document("saved_vocab")
public class SavedVocab {

    @Id
    private String id;

    private String userId;
    private String resourceId;
    private String vocabId;
    private boolean favorite;
    private boolean highlighted;
}
