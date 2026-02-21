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
@Document("learning_resources")
public class LearningResource {

    @Id
    private String id;

    private String title;
    private String pdfUrl;              // URL to PDF file
    private List<Track> playlist;       // Audio tracks
    private List<StudyVocab> vocabList; // Vocabulary from this resource

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Track {
        private String id;
        private String title;    // "Introduction to AI"
        private String artist;   // "Learn English Pod"
        private String src;      // Audio URL (MP3)
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class StudyVocab {
        private String id;
        private String word;
        private String meaning;
        private String phonetic;
        private String partOfSpeech;  // "verb", "adj", "noun"
        private String example;
    }
}
