package com.example.lean_englisk.service;

import com.example.lean_englisk.model.VocabProgress;
import com.example.lean_englisk.model.VocabWord;
import com.example.lean_englisk.repository.VocabProgressRepository;
import com.example.lean_englisk.repository.VocabWordRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class VocabService {

    private final VocabWordRepository vocabWordRepository;
    private final VocabProgressRepository vocabProgressRepository;

    // Predefined score ranges
    private static final List<Map<String, Object>> SCORE_RANGES = List.of(
        Map.of("id", "100-300", "label", "100–300", "min", 100, "max", 300, "color", "#ef4444", "description", "Cơ bản"),
        Map.of("id", "300-500", "label", "300–500", "min", 300, "max", 500, "color", "#f97316", "description", "Sơ cấp"),
        Map.of("id", "500-700", "label", "500–700", "min", 500, "max", 700, "color", "#eab308", "description", "Trung cấp"),
        Map.of("id", "700-850", "label", "700–850", "min", 700, "max", 850, "color", "#22c55e", "description", "Cao cấp"),
        Map.of("id", "850-990", "label", "850–990", "min", 850, "max", 990, "color", "#3b82f6", "description", "Chuyên gia")
    );

    public List<VocabWord> getVocabByRange(String scoreRange) {
        return vocabWordRepository.findByScoreRange(scoreRange);
    }

    public List<Map<String, Object>> getRangesWithStats(String userId) {
        List<VocabProgress> userProgress = vocabProgressRepository.findByUserId(userId);
        Set<String> knownWordIds = userProgress.stream()
                .filter(VocabProgress::isKnown)
                .map(VocabProgress::getWordId)
                .collect(Collectors.toSet());

        return SCORE_RANGES.stream().map(range -> {
            String rangeId = (String) range.get("id");
            List<VocabWord> words = vocabWordRepository.findByScoreRange(rangeId);
            long known = words.stream().filter(w -> knownWordIds.contains(w.getId())).count();

            Map<String, Object> result = new HashMap<>(range);
            result.put("total", words.size());
            result.put("known", known);
            return result;
        }).collect(Collectors.toList());
    }

    public VocabProgress updateProgress(String userId, String wordId, boolean known) {
        Optional<VocabProgress> existing = vocabProgressRepository.findByUserIdAndWordId(userId, wordId);

        VocabProgress progress;
        if (existing.isPresent()) {
            progress = existing.get();
            progress.setKnown(known);
            progress.setLastReviewed(Instant.now());
        } else {
            progress = VocabProgress.builder()
                    .userId(userId)
                    .wordId(wordId)
                    .known(known)
                    .lastReviewed(Instant.now())
                    .build();
        }

        return vocabProgressRepository.save(progress);
    }

    public Map<String, Object> getProgressByRange(String userId, String scoreRange) {
        List<VocabWord> words = vocabWordRepository.findByScoreRange(scoreRange);
        Set<String> wordIds = words.stream().map(VocabWord::getId).collect(Collectors.toSet());

        List<VocabProgress> userProgress = vocabProgressRepository.findByUserId(userId);
        long known = userProgress.stream()
                .filter(p -> p.isKnown() && wordIds.contains(p.getWordId()))
                .count();

        return Map.of("known", known, "total", words.size());
    }
}
