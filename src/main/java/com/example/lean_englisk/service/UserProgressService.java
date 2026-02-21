package com.example.lean_englisk.service;

import com.example.lean_englisk.model.ActivityLog;
import com.example.lean_englisk.model.LessonProgress;
import com.example.lean_englisk.model.VocabProgress;
import com.example.lean_englisk.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class UserProgressService {

    private final LessonProgressRepository lessonProgressRepository;
    private final VocabProgressRepository vocabProgressRepository;
    private final ActivityLogRepository activityLogRepository;

    /**
     * Get full progress state for sync.
     */
    public Map<String, Object> getProgress(String userId) {
        List<LessonProgress> lessonProgresses = lessonProgressRepository.findByUserId(userId);
        Map<String, Map<String, Object>> completedLessons = new HashMap<>();

        int totalXp = 0;
        int totalPoints = 0;
        for (LessonProgress lp : lessonProgresses) {
            completedLessons.put(lp.getLessonId(), Map.of(
                    "stars", lp.getStars(),
                    "score", lp.getScore()
            ));
            totalXp += lp.getStars() * 10;
            totalPoints += lp.getStars() * 5;
        }

        return Map.of(
                "xp", totalXp,
                "hearts", 5, // Default full hearts
                "points", totalPoints,
                "completedLessons", completedLessons
        );
    }

    /**
     * Predicted TOEIC score based on accuracy and vocab mastery.
     */
    public Map<String, Object> getPredictedScore(String userId) {
        List<LessonProgress> lessons = lessonProgressRepository.findByUserId(userId);
        long knownVocab = vocabProgressRepository.countByUserIdAndKnownTrue(userId);

        // Simple prediction algorithm
        double avgScore = lessons.isEmpty() ? 0 :
                lessons.stream().mapToInt(LessonProgress::getScore).average().orElse(0);

        int predicted = (int) Math.min(990, Math.max(10, (avgScore * 5) + (knownVocab * 2)));

        String tier;
        if (predicted >= 850) tier = "Expert";
        else if (predicted >= 700) tier = "Advanced";
        else if (predicted >= 500) tier = "Intermediate";
        else tier = "Beginner";

        return Map.of("score", predicted, "tier", tier);
    }

    /**
     * Summary stats.
     */
    public Map<String, Object> getStats(String userId) {
        List<LessonProgress> lessons = lessonProgressRepository.findByUserId(userId);
        double accuracy = lessons.isEmpty() ? 0 :
                lessons.stream().mapToInt(LessonProgress::getScore).average().orElse(0);

        // Streak: count consecutive days with activity from today backwards
        List<ActivityLog> activities = activityLogRepository
                .findByUserIdAndDateBetween(userId, LocalDate.now().minusYears(1), LocalDate.now());
        Set<LocalDate> activeDates = activities.stream()
                .map(ActivityLog::getDate).collect(Collectors.toSet());

        int streak = 0;
        LocalDate day = LocalDate.now();
        while (activeDates.contains(day)) {
            streak++;
            day = day.minusDays(1);
        }

        return Map.of(
                "lessonsCompleted", lessons.size(),
                "accuracy", Math.round(accuracy * 10.0) / 10.0,
                "streakDays", streak,
                "totalHours", Math.round(lessons.size() * 0.25 * 10.0) / 10.0 // Estimate ~15 min per lesson
        );
    }

    /**
     * Activity heatmap data for a year.
     */
    public List<Map<String, Object>> getActivity(String userId, int year) {
        LocalDate start = LocalDate.of(year, 1, 1);
        LocalDate end = LocalDate.of(year, 12, 31);

        List<ActivityLog> logs = activityLogRepository.findByUserIdAndDateBetween(userId, start, end);

        return logs.stream().map(log -> {
            int level = Math.min(4, log.getActivityCount()); // 0-4 levels
            Map<String, Object> entry = new HashMap<>();
            entry.put("date", log.getDate().toString());
            entry.put("level", level);
            return entry;
        }).collect(Collectors.toList());
    }

    /**
     * In-progress courses (mock data based on lessons progress).
     */
    public List<Map<String, Object>> getInProgressCourses(String userId) {
        // This would ideally pull from a courses collection
        // For now, return progress on units as courses
        List<LessonProgress> progresses = lessonProgressRepository.findByUserId(userId);
        if (progresses.isEmpty()) {
            return List.of();
        }

        // Group by first part of lessonId to infer unit
        return List.of(
                Map.of("id", "toeic-vocab", "title", "TOEIC Vocabulary", "emoji", "📚",
                        "progress", 45, "total", 500, "done", 225, "color", "#3b82f6"),
                Map.of("id", "grammar-basics", "title", "Grammar Basics", "emoji", "📝",
                        "progress", 30, "total", 20, "done", 6, "color", "#22c55e")
        );
    }

    /**
     * Recent milestones.
     */
    public List<Map<String, Object>> getMilestones(String userId, int limit) {
        List<LessonProgress> recent = lessonProgressRepository.findByUserId(userId);
        recent.sort((a, b) -> b.getCompletedAt().compareTo(a.getCompletedAt()));

        return recent.stream().limit(limit).map(lp -> {
            Map<String, Object> milestone = new HashMap<>();
            milestone.put("emoji", lp.getStars() == 3 ? "🌟" : "✅");
            milestone.put("text", "Completed lesson with " + lp.getStars() + " stars");
            milestone.put("time", lp.getCompletedAt().toString());
            milestone.put("xp", lp.getStars() * 10);
            return milestone;
        }).collect(Collectors.toList());
    }
}
