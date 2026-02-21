package com.example.lean_englisk.service;

import com.example.lean_englisk.dto.lesson.LessonCompleteRequest;
import com.example.lean_englisk.dto.lesson.LessonCompleteResponse;
import com.example.lean_englisk.dto.lesson.UnitWithLessonsDto;
import com.example.lean_englisk.exception.ResourceNotFoundException;
import com.example.lean_englisk.model.Lesson;
import com.example.lean_englisk.model.LessonProgress;
import com.example.lean_englisk.model.Question;
import com.example.lean_englisk.model.Unit;
import com.example.lean_englisk.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class LessonService {

    private final UnitRepository unitRepository;
    private final LessonRepository lessonRepository;
    private final QuestionRepository questionRepository;
    private final LessonProgressRepository progressRepository;

    /**
     * Get all units with lessons, computing status (locked/unlocked/completed) per user.
     */
    public List<UnitWithLessonsDto> getAllUnitsWithLessons(String userId) {
        List<Unit> units = unitRepository.findAllByOrderByLevelAsc();
        List<LessonProgress> allProgress = progressRepository.findByUserId(userId);

        // Map lessonId → best progress
        Map<String, LessonProgress> progressMap = allProgress.stream()
                .collect(Collectors.toMap(LessonProgress::getLessonId, p -> p, (a, b) -> a.getStars() >= b.getStars() ? a : b));

        return units.stream().map(unit -> {
            List<Lesson> lessons = lessonRepository.findByUnitIdOrderByOrderIndexAsc(unit.getId());
            List<UnitWithLessonsDto.LessonDto> lessonDtos = new ArrayList<>();

            for (int i = 0; i < lessons.size(); i++) {
                Lesson lesson = lessons.get(i);
                LessonProgress progress = progressMap.get(lesson.getId());

                String status;
                int stars = 0;

                if (progress != null) {
                    status = "completed";
                    stars = progress.getStars();
                } else if (i == 0) {
                    // First lesson in unit is always unlocked
                    status = "unlocked";
                } else {
                    // Unlocked if previous lesson is completed
                    Lesson prevLesson = lessons.get(i - 1);
                    status = progressMap.containsKey(prevLesson.getId()) ? "unlocked" : "locked";
                }

                UnitWithLessonsDto.PositionDto posDto = null;
                if (lesson.getPosition() != null) {
                    posDto = UnitWithLessonsDto.PositionDto.builder()
                            .x(lesson.getPosition().getX())
                            .y(lesson.getPosition().getY())
                            .build();
                }

                lessonDtos.add(UnitWithLessonsDto.LessonDto.builder()
                        .id(lesson.getId())
                        .title(lesson.getTitle())
                        .type(lesson.getType())
                        .status(status)
                        .stars(stars)
                        .position(posDto)
                        .build());
            }

            return UnitWithLessonsDto.builder()
                    .id(unit.getId())
                    .title(unit.getTitle())
                    .description(unit.getDescription())
                    .level(unit.getLevel())
                    .color(unit.getColor())
                    .lessons(lessonDtos)
                    .build();
        }).collect(Collectors.toList());
    }

    /**
     * Get a single lesson detail.
     */
    public Lesson getLessonById(String lessonId) {
        return lessonRepository.findById(lessonId)
                .orElseThrow(() -> new ResourceNotFoundException("Lesson not found: " + lessonId));
    }

    /**
     * Get questions for a lesson's quiz.
     */
    public List<Question> getQuestions(String lessonId) {
        // Verify lesson exists
        getLessonById(lessonId);
        return questionRepository.findByLessonId(lessonId);
    }

    /**
     * Complete a lesson — save progress and calculate rewards.
     */
    public LessonCompleteResponse completeLesson(String userId, String lessonId, LessonCompleteRequest request) {
        // Verify lesson exists
        getLessonById(lessonId);

        int stars = request.getStars();
        int score = request.getScore();
        int xpEarned = stars * 10;
        int pointsEarned = stars * 5;

        // Upsert progress — keep best result
        Optional<LessonProgress> existing = progressRepository.findByUserIdAndLessonId(userId, lessonId);
        if (existing.isPresent()) {
            LessonProgress progress = existing.get();
            if (stars > progress.getStars()) {
                progress.setStars(stars);
                progress.setScore(score);
                progress.setCompletedAt(Instant.now());
                progressRepository.save(progress);
            }
        } else {
            progressRepository.save(LessonProgress.builder()
                    .userId(userId)
                    .lessonId(lessonId)
                    .stars(stars)
                    .score(score)
                    .completedAt(Instant.now())
                    .build());
        }

        return LessonCompleteResponse.builder()
                .stars(stars)
                .score(score)
                .xpEarned(xpEarned)
                .pointsEarned(pointsEarned)
                .build();
    }
}
