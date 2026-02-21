package com.example.lean_englisk.repository;

import com.example.lean_englisk.model.VocabWord;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface VocabWordRepository extends MongoRepository<VocabWord, String> {
    List<VocabWord> findByScoreRange(String scoreRange);
    List<VocabWord> findByPartOfSpeech(String partOfSpeech);
    List<VocabWord> findByScoreRangeAndPartOfSpeech(String scoreRange, String partOfSpeech);
    long countByScoreRange(String scoreRange);
    Page<VocabWord> findByScoreRange(String scoreRange, Pageable pageable);
    Page<VocabWord> findByPartOfSpeech(String partOfSpeech, Pageable pageable);
    Page<VocabWord> findByScoreRangeAndPartOfSpeech(String scoreRange, String partOfSpeech, Pageable pageable);
}
