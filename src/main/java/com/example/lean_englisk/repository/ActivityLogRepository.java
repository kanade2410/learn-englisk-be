package com.example.lean_englisk.repository;

import com.example.lean_englisk.model.ActivityLog;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface ActivityLogRepository extends MongoRepository<ActivityLog, String> {
    List<ActivityLog> findByUserIdAndDateBetween(String userId, LocalDate start, LocalDate end);
    Optional<ActivityLog> findByUserIdAndDate(String userId, LocalDate date);
}
