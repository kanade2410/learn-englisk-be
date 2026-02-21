package com.example.lean_englisk.repository;

import com.example.lean_englisk.model.VocabProgress;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;
import java.util.Optional;

public interface VocabProgressRepository extends MongoRepository<VocabProgress, String> {
    Optional<VocabProgress> findByUserIdAndWordId(String userId, String wordId);
    List<VocabProgress> findByUserId(String userId);
    long countByUserIdAndKnownTrue(String userId);
    List<VocabProgress> findByUserIdAndKnownTrue(String userId);
}
