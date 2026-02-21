package com.example.lean_englisk.repository;

import com.example.lean_englisk.model.Lesson;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface LessonRepository extends MongoRepository<Lesson, String> {
    List<Lesson> findByUnitIdOrderByOrderIndexAsc(String unitId);
}
