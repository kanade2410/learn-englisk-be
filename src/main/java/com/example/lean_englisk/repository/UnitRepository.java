package com.example.lean_englisk.repository;

import com.example.lean_englisk.model.Unit;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface UnitRepository extends MongoRepository<Unit, String> {
    List<Unit> findAllByOrderByLevelAsc();
}
