package com.dit.baccarat.dto;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Builder
public class GameParameter {
    private int numberOfShoes;
    private int winsToIncrease;
    private int lostsToStopIncrease;
    private int winLostPairsTOBreak;

    private double winBalanceToBreak;
    private double looseBalanceToBreak;
}
