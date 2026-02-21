package com.example.lean_englisk.service;

import com.example.lean_englisk.model.Flashcard;
import com.example.lean_englisk.model.FlashcardProgress;
import com.example.lean_englisk.repository.FlashcardProgressRepository;
import com.example.lean_englisk.repository.FlashcardRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class FlashcardService {

    private final FlashcardRepository flashcardRepository;
    private final FlashcardProgressRepository progressRepository;

    public List<Flashcard> getFlashcards(String lessonId) {
        if (lessonId != null && !lessonId.isEmpty()) {
            return flashcardRepository.findByLessonId(lessonId);
        }
        return flashcardRepository.findAll();
    }

    public FlashcardProgress updateProgress(String userId, String cardId, boolean mastered) {
        Optional<FlashcardProgress> existing = progressRepository.findByUserIdAndCardId(userId, cardId);

        FlashcardProgress progress;
        if (existing.isPresent()) {
            progress = existing.get();
            progress.setMastered(mastered);
            progress.setLastReviewed(Instant.now());
        } else {
            progress = FlashcardProgress.builder()
                    .userId(userId)
                    .cardId(cardId)
                    .mastered(mastered)
                    .lastReviewed(Instant.now())
                    .build();
        }

        return progressRepository.save(progress);
    }
}
