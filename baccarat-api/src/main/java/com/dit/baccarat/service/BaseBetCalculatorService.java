package com.dit.baccarat.service;

import com.dit.baccarat.comm.ResultEnum;
import com.dit.baccarat.config.GameConfig;
import com.dit.baccarat.dto.comm.GameParameter;
import com.dit.baccarat.dto.comm.GameResult;
import com.dit.baccarat.dto.comm.SingleBetResult;
import com.dit.baccarat.dto.comm.SingleResultSummary;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

@Service
public abstract class BaseBetCalculatorService<K extends GameParameter> {
    
    protected final GameConfig gameConfig;

    @Autowired
    public BaseBetCalculatorService(GameConfig gameConfig) {
        this.gameConfig = gameConfig;
    }

    public List<SingleBetResult> calculateResult(List<SingleBetResult> betResults, K gameParameter,
                                                 GameResult gameResult) {
        return null;
    }

    protected double calcAmountByBetOn(ResultEnum result, ResultEnum betOn, double amount) {
        if (!result.equals(betOn)) {
            return -roundUp(amount, 2);
        } else if (ResultEnum.BANKER.equals(betOn)) {
            return roundUp(amount * 0.95, 2);
        }

        return roundUp(amount, 2);
    }

    protected SingleResultSummary setFirstBetResult(List<SingleBetResult> betResults, ResultEnum betOn,
                                                    double previousBreakBalance, double previousBalanceOfCurrRound) {
        SingleResultSummary firstResult = betResults.get(0).getSummaryByBetOn(betOn);
        firstResult.setAmount(gameConfig.getBetAmounts()[0]);
        firstResult.setCurrentBalance(previousBreakBalance
                + calcAmountByBetOn(betResults.get(0).getResult(), betOn, gameConfig.getBetAmounts()[0]));
        firstResult.setBalanceOfCurrentRound(previousBalanceOfCurrRound
                + calcAmountByBetOn(betResults.get(0).getResult(), betOn, gameConfig.getBetAmounts()[0]));

        return firstResult;
    }


    protected double roundUp(double value, int places) {
        if (places < 0) {
            throw new IllegalArgumentException();
        }

        BigDecimal bd = BigDecimal.valueOf(value);
        bd = bd.setScale(places, RoundingMode.HALF_UP);
        return bd.doubleValue();
    }

    /**
     * Given the target amount, find the same amount in gameConfig.getBetAmounts(),
     *      if offset == 0, return theAmount
     *      if its index is i, return gameConfig.getBetAmounts()[i + offset] if exists.
     *      if an amount
     *      if it goes beyond the last amount in gameConfig.getBetAmounts(), return the last amount gameConfig.getBetAmounts()[gameConfig.getBetAmounts().length - 1].
     * @param theAmount The amount that we do the search based on
     */
    protected double findNextAmountFromAmountList(double theAmount) {

        for (int i = 0; i < gameConfig.getBetAmounts().length - 1; i++) {
            if (gameConfig.getBetAmounts()[i] == theAmount) {
                return gameConfig.getBetAmounts()[i + 1];
            } else if (gameConfig.getBetAmounts()[i] > theAmount) {
                return gameConfig.getBetAmounts()[i];
            }
        }
        return gameConfig.getBetAmounts()[gameConfig.getBetAmounts().length - 1];  // Default to last if not found
    }

    /**
     * Given the target amount, find the same amount in gameConfig.getBetAmounts(),
     *      if its index is i, return gameConfig.getBetAmounts()[i - offset] if exists.
     *      if it goes beyond the first amount in gameConfig.getBetAmounts(), return the first amount gameConfig.getBetAmounts()[0].
     * @param theAmount The amount that we do the search based on
     * @param offset The forwards offset upon the index of theAmount in gameConfig.getBetAmounts(), which is used to find the target amount
     */
    protected double findPreviousAmountByOffset(double theAmount, int offset) {
        if (offset == 0) {
            return theAmount;
        }

        for (int i = 0; i < gameConfig.getBetAmounts().length; i++) {
            if (gameConfig.getBetAmounts()[i] == theAmount) {
                if (i - offset >= 0) {
                    return gameConfig.getBetAmounts()[i - offset];
                }
                break;
            }
        }
        return gameConfig.getBetAmounts()[0];  // Default to first if not found
    }

    /**
     * Check if the previous (offset - 1) bets' WINNER are the same
     */
    protected boolean isSameResultsByBackwardsOffset(List<SingleBetResult> betResults, int currentIndex, int offset) {
        if (currentIndex - offset < 0) {
            return false;
        }

        for (int i = currentIndex - 1; i >= currentIndex - offset + 1; i--) {
            if (!betResults.get(currentIndex).getResult().equals(betResults.get(i).getResult())) {
                return false;
            }
        }

        return true;
    }

    protected void processBroken(List<SingleBetResult> betResults, List<SingleBetResult> completedResults, int brokenIndex) {
        if (brokenIndex == betResults.size() - 1) {   // Broken on the last one
            completedResults.addAll(betResults);
            betResults.clear();
            return;
        }

        completedResults.addAll(betResults.subList(0, brokenIndex + 1));  // Add completed to the completedResults
        betResults.subList(0, brokenIndex + 1).clear();
    }

    protected void processStop(List<SingleBetResult> betResults, List<SingleBetResult> completedResults,
                               ResultEnum betOn, int stopIndex) {
        completedResults.addAll(betResults);
        completedResults.get(stopIndex).getSummaryByBetOn(betOn).setLast(true);
        betResults.clear();
    }
}
