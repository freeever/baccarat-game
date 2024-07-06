package com.dit.baccarat.service.v6;

import com.dit.baccarat.config.GameConfig;
import com.dit.baccarat.config.GameConfigV6;
import com.dit.baccarat.dto.comm.v6.GameParameterV6;
import com.dit.baccarat.service.BaseBaccaratService;
import com.dit.baccarat.service.BaseBetCalculatorService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class BaccaratServiceV6 extends BaseBaccaratService<GameParameterV6> {

    private final GameConfigV6 gameConfig;
    private final BetCalculatorServiceV6 betCalculatorService;

    @Autowired
    public BaccaratServiceV6(GameConfigV6 gameConfig, BetCalculatorServiceV6 betCalculatorService) {
        this.gameConfig = gameConfig;
        this.betCalculatorService = betCalculatorService;
    }

    @Override
    protected BaseBetCalculatorService getBetCalculatorService() {
        return this.betCalculatorService;
    }

    @Override
    protected GameConfig getGameConfig() {
        return this.gameConfig;
    }

    @Override
    protected void preProcessParameter(GameParameterV6 gameParameter) {
        super.preProcessParameter(gameParameter);

        if (gameParameter.getInitBetAmount() <= 0) {
            gameParameter.setInitBetAmount(this.gameConfig.getV6().getDefaultInitBetAmount());
        }

        if (gameParameter.getIncrementalAmount() <= 0) {
            gameParameter.setIncrementalAmount(this.gameConfig.getV6().getDefaultIncrementalAmount());
        }

        if (gameParameter.getLastShoeOffset() <= 0) {
            gameParameter.setLastShoeOffset(this.gameConfig.getV6().getDefaultLastShoeOffset());
        }

        if (gameParameter.getMaxConsecutiveLostBets() <= 0) {
            gameParameter.setMaxConsecutiveLostBets(this.gameConfig.getV6().getDefaultMaxConsecutiveLostBets());
        }
    }
}
