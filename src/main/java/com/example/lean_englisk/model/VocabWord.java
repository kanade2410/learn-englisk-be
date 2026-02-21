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
@Document("vocab_words")
public class VocabWord {

    @Id
    private String id;

    private String word;           // "company"
    private String meaning;        // "công ty"
    private String phonetic;       // "/ˈkʌmpəni/"
    private String partOfSpeech;   // "noun", "verb", "adj", "adv"
    private String example;        // "She works for a large company."
    private String exampleVi;      // "Cô ấy làm việc cho một công ty lớn."
    private String scoreRange;     // "100-300", "300-500", "500-700", "700-850", "850-990"
}
