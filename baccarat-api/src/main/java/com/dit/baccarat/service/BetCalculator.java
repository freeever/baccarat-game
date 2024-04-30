package com.dit.baccarat.service;

import com.dit.baccarat.dto.ResultEnum;
import com.dit.baccarat.dto.SingleBetResult;

import java.util.List;

public interface BetCalculator {

    void calculateResult(List<SingleBetResult> betResults);

    boolean isActualIndex(int currIndex, int specifiedIndex, List<SingleBetResult> betResults, ResultEnum betOn);

    void calculateByBetOn(List<SingleBetResult> betResults, ResultEnum betOn, int startIndex, int currentBalance);
}
