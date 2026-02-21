package com.example.lean_englisk.repository;

import com.example.lean_englisk.model.Flashcard;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface FlashcardRepository extends MongoRepository<Flashcard, String> {
    List<Flashcard> findByLessonId(String lessonId);
}
