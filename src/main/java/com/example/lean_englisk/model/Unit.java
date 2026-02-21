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
@Document("units")
public class Unit {

    @Id
    private String id;

    private String title;       // "Unit 1: Hello & Greetings"
    private String description; // "Learn how to say hello..."
    private int level;          // 1, 2, 3, ...
    private String color;       // Theme color class
}
