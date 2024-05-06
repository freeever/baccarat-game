package com.dit.baccarat.service.v3;

import com.dit.baccarat.config.GameConfigV3;
import com.dit.baccarat.dto.comm.v3.GameParameterV3;
import com.dit.baccarat.service.BaseBaccaratService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class BaccaratServiceV3 extends BaseBaccaratService<GameParameterV3> {

    private final GameConfigV3 gameConfig;
    private final BetCalculatorServiceV3 betCalculatorService;

    @Autowired
    public BaccaratServiceV3(GameConfigV3 gameConfig, BetCalculatorServiceV3 betCalculatorService) {
        this.gameConfig = gameConfig;
        this.betCalculatorService = betCalculatorService;
    }

    @Override
    protected BetCalculatorServiceV3 getBetCalculatorService() {
        return this.betCalculatorService;
    }

    @Override
    protected GameConfigV3 getGameConfig() {
        return this.gameConfig;
    }

    @Override
    protected void preProcessParameter(GameParameterV3 gameParameter) {
        super.preProcessParameter(gameParameter);

        if (gameParameter.getWinsToIncrease() <= 0) {
            gameParameter.setWinsToIncrease(gameConfig.getV3().getDefaultWinsToIncrease());
        }

        if (gameParameter.getLoosesToStopIncrease() <= 0) {
            gameParameter.setLoosesToStopIncrease(gameConfig.getV3().getDefaultLoosesToStopIncrease());
        }

        if (gameParameter.getWinLoosePairsTOBreak() <= 0) {
            gameParameter.setWinLoosePairsTOBreak(gameConfig.getV3().getDefaultWinLoosePairsToBreak());
        }

        if (gameParameter.getWinBalanceToBreak() <= 0) {
            gameParameter.setWinBalanceToBreak(gameConfig.getV3().getDefaultWinBalanceToBreak());
        }

        if (gameParameter.getLooseBalanceToBreak() >= 0) {
            gameParameter.setLooseBalanceToBreak(gameConfig.getV3().getDefaultLooseBalanceToBreak());
        }
    }
}
