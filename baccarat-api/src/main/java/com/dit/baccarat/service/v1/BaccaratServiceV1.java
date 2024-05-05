package com.dit.baccarat.service.v1;

import com.dit.baccarat.config.GameConfig;
import com.dit.baccarat.dto.comm.GameParameter;
import com.dit.baccarat.service.BaseBaccaratService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class BaccaratServiceV1 extends BaseBaccaratService<GameParameter> {

    private final GameConfig gameConfig;
    private final BetCalculatorServiceV1 betCalculatorService;

    @Autowired
    public BaccaratServiceV1(GameConfig gameConfig, BetCalculatorServiceV1 betCalculatorService) {
        this.gameConfig = gameConfig;
        this.betCalculatorService = betCalculatorService;
    }

    @Override
    protected BetCalculatorServiceV1 getBetCalculatorService() {
        return this.betCalculatorService;
    }

    @Override
    protected GameConfig getGameConfig() {
        return this.gameConfig;
    }
}
