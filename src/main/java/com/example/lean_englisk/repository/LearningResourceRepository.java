package com.example.lean_englisk.repository;

import com.example.lean_englisk.model.LearningResource;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface LearningResourceRepository extends MongoRepository<LearningResource, String> {
}
