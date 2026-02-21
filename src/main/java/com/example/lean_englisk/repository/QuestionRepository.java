package com.example.lean_englisk.repository;

import com.example.lean_englisk.model.Question;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface QuestionRepository extends MongoRepository<Question, String> {
    List<Question> findByLessonId(String lessonId);
}
