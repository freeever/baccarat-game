package com.dit.baccarat.repo;

import com.dit.baccarat.entity.GameResultEntity;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface GameResultRepository extends MongoRepository<GameResultEntity, String> {
    // Custom query methods can be added here if needed
}
