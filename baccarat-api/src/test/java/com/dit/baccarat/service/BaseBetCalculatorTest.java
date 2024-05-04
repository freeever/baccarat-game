package com.dit.baccarat.service;

import com.dit.baccarat.dto.GameParameter;

import static com.dit.baccarat.service.TestConstants.SHOES_PER_DAY;

public class BaseBetCalculatorTest {

    protected GameParameter getGameParameter() {
        return GameParameter.builder()
                .numberOfShoes(SHOES_PER_DAY)
                .winsToIncrease(3)
                .lostsToStopIncrease(3)
                .winBalanceToBreak(50)
                .looseBalanceToBreak(-100)
                .winLostPairsTOBreak(10)
                .build();
    }
}
