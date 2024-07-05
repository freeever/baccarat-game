package com.dit.baccarat.service.v5;

import com.dit.baccarat.config.GameConfig;
import com.dit.baccarat.dto.comm.GameParameter;
import com.dit.baccarat.dto.comm.GameResult;
import com.dit.baccarat.dto.comm.SingleBetResult;
import com.dit.baccarat.service.BaseBaccaratService;
import com.dit.baccarat.service.v2.BetCalculatorServiceV2;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Slf4j
@Service
public class BaccaratServiceV5 extends BaseBaccaratService<GameParameter> {

    private final GameConfig gameConfig;
    private final BetCalculatorServiceV2 betCalculatorService;

    @Autowired
    public BaccaratServiceV5(GameConfig gameConfig, BetCalculatorServiceV2 betCalculatorService) {
        this.gameConfig = gameConfig;
        this.betCalculatorService = betCalculatorService;
    }

    @Override
    public List<GameResult> play(GameParameter gameParameter) {
        preProcessParameter(gameParameter);

        List<SingleBetResult> evenBetResults = new ArrayList<>();
        List<SingleBetResult> oddBetResults = new ArrayList<>();
        for (int i = 0; i < gameParameter.getNumberOfShoes(); i++) {
            if (i % 2 == 0) {
                evenBetResults.addAll(dealCards(i + 1));
            } else {
                oddBetResults.addAll(dealCards(i + 1));
            }
        }

        List<GameResult> gameResults = new ArrayList<>();

        GameResult gameResult = new GameResult();
        List<SingleBetResult> completedResults = getBetCalculatorService().calculateResult(evenBetResults, gameParameter, gameResult);
        gameResult.setBetResults(completedResults);
        gameResults.add(gameResult);

        gameResult = new GameResult();
        completedResults = getBetCalculatorService().calculateResult(oddBetResults, gameParameter, gameResult);
        gameResult.setBetResults(completedResults);
        gameResults.add(gameResult);

        return gameResults;
    }

    @Override
    protected BetCalculatorServiceV2 getBetCalculatorService() {
        return this.betCalculatorService;
    }

    @Override
    protected GameConfig getGameConfig() {
        return this.gameConfig;
    }
}
