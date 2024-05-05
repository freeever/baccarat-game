package com.dit.baccarat.service.v3;

import com.dit.baccarat.config.GameConfig;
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
    protected GameConfig getGameConfig() {
        return this.gameConfig;
    }

    @Override
    protected void preProcessParameter(GameParameterV3 gameParameter3) {
        super.preProcessParameter(gameParameter3);

        if (gameParameter3.getWinsToIncrease() <= 0) {
            gameParameter3.setWinsToIncrease(gameConfig.getV3().getDefaultWinsToIncrease());
        }

        if (gameParameter3.getLoosesToStopIncrease() <= 0) {
            gameParameter3.setLoosesToStopIncrease(gameConfig.getV3().getDefaultLoosesToStopIncrease());
        }

        if (gameParameter3.getWinLoosePairsTOBreak() <= 0) {
            gameParameter3.setWinLoosePairsTOBreak(gameConfig.getV3().getDefaultWinLoosePairsToBreak());
        }

        if (gameParameter3.getWinBalanceToBreak() <= 0) {
            gameParameter3.setWinBalanceToBreak(gameConfig.getV3().getDefaultWinBalanceToBreak());
        }

        if (gameParameter3.getLooseBalanceToBreak() <= 0) {
            gameParameter3.setLooseBalanceToBreak(gameConfig.getV3().getDefaultLooseBalanceToBreak());
        }
    }
}
