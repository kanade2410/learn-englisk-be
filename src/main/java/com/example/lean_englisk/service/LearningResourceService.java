package com.example.lean_englisk.service;

import com.example.lean_englisk.exception.ResourceNotFoundException;
import com.example.lean_englisk.model.LearningResource;
import com.example.lean_englisk.model.SavedVocab;
import com.example.lean_englisk.repository.LearningResourceRepository;
import com.example.lean_englisk.repository.SavedVocabRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class LearningResourceService {

    private final LearningResourceRepository resourceRepository;
    private final SavedVocabRepository savedVocabRepository;

    public List<LearningResource> getAllResources() {
        return resourceRepository.findAll();
    }

    public LearningResource getResourceById(String id) {
        return resourceRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Resource not found: " + id));
    }

    public SavedVocab saveVocab(String userId, String resourceId, String vocabId,
                                boolean favorite, boolean highlighted) {
        Optional<SavedVocab> existing = savedVocabRepository
                .findByUserIdAndResourceIdAndVocabId(userId, resourceId, vocabId);

        SavedVocab savedVocab;
        if (existing.isPresent()) {
            savedVocab = existing.get();
            savedVocab.setFavorite(favorite);
            savedVocab.setHighlighted(highlighted);
        } else {
            savedVocab = SavedVocab.builder()
                    .userId(userId)
                    .resourceId(resourceId)
                    .vocabId(vocabId)
                    .favorite(favorite)
                    .highlighted(highlighted)
                    .build();
        }

        return savedVocabRepository.save(savedVocab);
    }
}
