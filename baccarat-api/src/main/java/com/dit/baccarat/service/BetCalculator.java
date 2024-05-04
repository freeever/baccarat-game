package com.dit.baccarat.service;

import com.dit.baccarat.dto.GameParameter;
import com.dit.baccarat.dto.ResultEnum;
import com.dit.baccarat.dto.SingleBetResult;

import java.util.List;
import java.util.Optional;

public interface BetCalculator {

    double[] BET_AMOUNTS = { 10, 12, 14, 16, 18, 21, 24, 28, 33, 38, 44, 51, 59, 69, 80, 93 };
//    int[] BET_AMOUNTS = { 93, 80, 69, 59, 51, 44, 38, 33, 28, 24, 21, 18, 16, 14, 12, 10 };

//    int[] BET_AMOUNTS = { 10, 12, 14, 16, 20, 23, 26, 29, 40, 43, 46, 49, 80, 84, 88, 93 };

//    int[] BET_AMOUNTS = { 10, 12, 14, 16, 18, 20, 22, 24, 26, 28, 30, 32, 34, 36, 38, 40, 42, 44, 46, 48 };

//    int[] BET_AMOUNTS = { 20, 24, 28, 32, 36, 42, 48, 56, 66, 76, 88, 102, 118, 138, 160, 186 };

    List<SingleBetResult> calculateResult(List<SingleBetResult> betResults, GameParameter gameParameter);

    void calculateByBetOn(List<SingleBetResult> betResults, List<SingleBetResult> completedResults,
                          GameParameter gameParameter, ResultEnum betOn, double previousBreakBalance,
                          Optional<Integer> optionalStartIndex);

    boolean isActualIndex(int currIndex, int specifiedIndex, List<SingleBetResult> betResults, ResultEnum betOn);

}
