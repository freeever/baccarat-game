package com.dit.baccarat.dto;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@RequiredArgsConstructor
public class GameResult {

    private List<Card> playerHand;
    private List<Card> bankerHand;
    private int playerScore;
    private int bankerScore;
    private ResultEnum result;
    private boolean isWin;
}
