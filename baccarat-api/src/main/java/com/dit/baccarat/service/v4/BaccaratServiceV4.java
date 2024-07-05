package com.dit.baccarat.service.v4;

import com.dit.baccarat.config.GameConfigV4;
import com.dit.baccarat.dto.comm.v4.GameParameterV4;
import com.dit.baccarat.service.BaseBaccaratService;
import com.dit.baccarat.service.BaseBetCalculatorService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class BaccaratServiceV4 extends BaseBaccaratService<GameParameterV4> {

    private final GameConfigV4 gameConfig;
    private final BetCalculatorServiceV4 betCalculatorService;

    @Autowired
    public BaccaratServiceV4(GameConfigV4 gameConfig, BetCalculatorServiceV4 betCalculatorService) {
        this.gameConfig = gameConfig;
        this.betCalculatorService = betCalculatorService;
    }

    @Override
    protected BaseBetCalculatorService getBetCalculatorService() {
        return this.betCalculatorService;
    }

    @Override
    protected GameConfigV4 getGameConfig() {
        return this.gameConfig;
    }

    @Override
    protected void preProcessParameter(GameParameterV4 gameParameter) {
        super.preProcessParameter(gameParameter);

        if (gameParameter.getLoosesToStopIncrease() <= 0) {
            gameParameter.setLoosesToStopIncrease(gameConfig.getV4().getDefaultLoosesToStopIncrease());
        }

        if (gameParameter.getNumLostAmountForNextAmount() <= 0) {
            gameParameter.setNumLostAmountForNextAmount(gameConfig.getV4().getDefaultNumLostAmountsForNextAmount());
        }

        if (gameParameter.getBetAmountToBreak() <= 0) {
            gameParameter.setBetAmountToBreak(gameConfig.getV4().getDefaultBetAmountToBreak());
        }

        if (gameParameter.getAmountWhenNotEnoughLooseToCancel() <= 0) {
            gameParameter.setAmountWhenNotEnoughLooseToCancel(gameConfig.getV4().getDefaultNextAmountWhenNotEnoughLooseToCancel());
        }

        if (gameParameter.getProfitToStopCurrentShoe() < 0) {
            gameParameter.setProfitToStopCurrentShoe(gameConfig.getV4().getDefaultProfitToStopCurrentShoe());
        }
    }
}
