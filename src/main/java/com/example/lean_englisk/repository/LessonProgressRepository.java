package com.example.lean_englisk.repository;

import com.example.lean_englisk.model.LessonProgress;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;
import java.util.Optional;

public interface LessonProgressRepository extends MongoRepository<LessonProgress, String> {
    List<LessonProgress> findByUserId(String userId);
    Optional<LessonProgress> findByUserIdAndLessonId(String userId, String lessonId);
    long countByUserId(String userId);
}
