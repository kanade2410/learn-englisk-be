package com.example.lean_englisk.repository;

import com.example.lean_englisk.model.SavedVocab;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.Optional;

public interface SavedVocabRepository extends MongoRepository<SavedVocab, String> {
    Optional<SavedVocab> findByUserIdAndResourceIdAndVocabId(String userId, String resourceId, String vocabId);
}
