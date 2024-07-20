package com.dit.baccarat.service;

import com.dit.baccarat.dto.comm.GameResult;
import com.dit.baccarat.entity.GameResultEntity;
import com.dit.baccarat.repo.GameResultRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Service;

import java.util.List;

@Slf4j
@RequiredArgsConstructor
@Service
public class GameResultService {

    private final GameResultRepository gameResultRepository;
    private final MongoTemplate mongoTemplate;

    public GameResult findMaxPlayerBalanceLost(String algorithm) {
        Query query = new Query()
                .addCriteria(Criteria.where("gameParameter.algorithm").is(algorithm))
                .with(Sort.by(Sort.Direction.ASC, "playerBalance")).limit(1);
        log.info("MongoDB Query: " + query.toString());
        GameResultEntity entity = mongoTemplate.findOne(query, GameResultEntity.class);

        if (entity != null) {
            GameResult result = new GameResult();
            result.setBetResults(entity.getBetResults());
            result.setGameParameter(entity.getGameParameter());
            return result;
        }

        return null;
    }

    public List<GameResultEntity> getAllGameResults() {
        return gameResultRepository.findAll();
    }

    public GameResultEntity saveGameResult(GameResultEntity gameResult) {
        return gameResultRepository.save(gameResult);
    }
}
