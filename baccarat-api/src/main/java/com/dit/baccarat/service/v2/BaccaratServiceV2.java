package com.dit.baccarat.service.v2;

import com.dit.baccarat.config.GameConfig;
import com.dit.baccarat.dto.comm.GameParameter;
import com.dit.baccarat.service.BaseBaccaratService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class BaccaratServiceV2 extends BaseBaccaratService<GameParameter> {

    private final GameConfig gameConfig;
    private final BetCalculatorServiceV2 betCalculatorService;

    @Autowired
    public BaccaratServiceV2(GameConfig gameConfig, BetCalculatorServiceV2 betCalculatorService) {
        this.gameConfig = gameConfig;
        this.betCalculatorService = betCalculatorService;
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
