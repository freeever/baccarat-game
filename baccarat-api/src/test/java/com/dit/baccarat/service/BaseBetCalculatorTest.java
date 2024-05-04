package com.dit.baccarat.service;

import com.dit.baccarat.dto.comm.v3.GameParameterV3;

import static com.dit.baccarat.service.TestConstants.SHOES_PER_DAY;

public class BaseBetCalculatorTest {

    protected GameParameterV3 getGameParameter() {
        return GameParameterV3.builder()
                .numberOfShoes(SHOES_PER_DAY)
                .winsToIncrease(3)
                .loosesToStopIncrease(3)
                .winBalanceToBreak(50)
                .looseBalanceToBreak(-100)
                .winLoosePairsTOBreak(10)
                .build();
    }
}
