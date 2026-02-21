package com.example.lean_englisk.repository;

import com.example.lean_englisk.model.FlashcardProgress;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.Optional;

public interface FlashcardProgressRepository extends MongoRepository<FlashcardProgress, String> {
    Optional<FlashcardProgress> findByUserIdAndCardId(String userId, String cardId);
    long countByUserIdAndMasteredTrue(String userId);
}
