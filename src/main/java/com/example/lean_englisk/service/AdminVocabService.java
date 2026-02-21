package com.example.lean_englisk.service;

import com.example.lean_englisk.dto.PageMeta;
import com.example.lean_englisk.exception.ResourceNotFoundException;
import com.example.lean_englisk.model.VocabWord;
import com.example.lean_englisk.repository.VocabWordRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
@RequiredArgsConstructor
public class AdminVocabService {

    private final VocabWordRepository vocabWordRepository;

    /**
     * Paginated vocab listing with optional filters.
     */
    public Map<String, Object> getVocabPaginated(String part, String range, int page, int limit) {
        PageRequest pageable = PageRequest.of(page - 1, limit, Sort.by("word").ascending());

        Page<VocabWord> result;
        if (part != null && range != null) {
            result = vocabWordRepository.findByScoreRangeAndPartOfSpeech(range, part, pageable);
        } else if (part != null) {
            result = vocabWordRepository.findByPartOfSpeech(part, pageable);
        } else if (range != null) {
            result = vocabWordRepository.findByScoreRange(range, pageable);
        } else {
            result = vocabWordRepository.findAll(pageable);
        }

        PageMeta meta = PageMeta.builder()
                .page(page)
                .limit(limit)
                .total(result.getTotalElements())
                .build();

        Map<String, Object> response = new HashMap<>();
        response.put("data", result.getContent());
        response.put("meta", meta);
        return response;
    }

    /**
     * Update a vocab entry.
     */
    public VocabWord updateVocab(String id, VocabWord updated) {
        VocabWord existing = vocabWordRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Vocab not found: " + id));

        if (updated.getWord() != null) existing.setWord(updated.getWord());
        if (updated.getMeaning() != null) existing.setMeaning(updated.getMeaning());
        if (updated.getPhonetic() != null) existing.setPhonetic(updated.getPhonetic());
        if (updated.getPartOfSpeech() != null) existing.setPartOfSpeech(updated.getPartOfSpeech());
        if (updated.getExample() != null) existing.setExample(updated.getExample());
        if (updated.getExampleVi() != null) existing.setExampleVi(updated.getExampleVi());
        if (updated.getScoreRange() != null) existing.setScoreRange(updated.getScoreRange());

        return vocabWordRepository.save(existing);
    }

    /**
     * Delete a vocab entry.
     */
    public void deleteVocab(String id) {
        if (!vocabWordRepository.existsById(id)) {
            throw new ResourceNotFoundException("Vocab not found: " + id);
        }
        vocabWordRepository.deleteById(id);
    }

    /**
     * Bulk insert vocab from AI JSON.
     */
    public Map<String, Object> bulkInsert(List<VocabWord> items) {
        List<String> errors = new ArrayList<>();
        int inserted = 0;

        for (int i = 0; i < items.size(); i++) {
            VocabWord item = items.get(i);
            try {
                if (item.getWord() == null || item.getWord().isBlank()) {
                    errors.add("Item " + i + ": missing 'word'");
                    continue;
                }
                if (item.getMeaning() == null || item.getMeaning().isBlank()) {
                    errors.add("Item " + i + ": missing 'meaning'");
                    continue;
                }
                if (item.getPartOfSpeech() == null || item.getPartOfSpeech().isBlank()) {
                    errors.add("Item " + i + ": missing 'partOfSpeech'");
                    continue;
                }
                item.setId(null); // Ensure new document
                vocabWordRepository.save(item);
                inserted++;
            } catch (Exception e) {
                errors.add("Item " + i + ": " + e.getMessage());
            }
        }

        Map<String, Object> result = new HashMap<>();
        result.put("inserted", inserted);
        result.put("errors", errors);
        return result;
    }
}
