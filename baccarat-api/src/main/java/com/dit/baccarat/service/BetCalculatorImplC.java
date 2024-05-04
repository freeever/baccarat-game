package com.dit.baccarat.service;

import com.dit.baccarat.comm.BreakReasonEnum;
import com.dit.baccarat.dto.GameParameter;
import com.dit.baccarat.dto.ResultEnum;
import com.dit.baccarat.dto.SingleBetResult;
import com.dit.baccarat.dto.SingleResultSummary;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Implementation B
 *   - Basic amount change:
 *     - WON - Same Amount until {n} in a row; then increase by 1 place in BET_AMOUNTS until LOST
 *     - LOST - Increase by 1 place in BET_AMOUNTS until {n} in a row; then stop changing until WON
 *   - Start from first in BET_AMOUNTS for each shoe
 *   - Break when
 *     - Reach the last amount in BET_AMOUNTS, or
 *     - Both WON and LOST reach {n} times, or
 *     - Profit reaches {n}
 *   - Restart upon every break
 */
@Slf4j
@Profile("impl_c")
@Service
public class BetCalculatorImplC extends BaseBetCalculator implements BetCalculator {
    
    @Override
    public List<SingleBetResult> calculateResult(List<SingleBetResult> oriResults, GameParameter gameParameter) {
        // Because of BROKEN could happen, need to move result around
        List<SingleBetResult> playerCompleted = new ArrayList<>();
        calculateByBetOn(oriResults, playerCompleted, gameParameter, ResultEnum.PLAYER, 0.0, Optional.empty());

        List<SingleBetResult> completedResults = new ArrayList<>();
        calculateByBetOn(playerCompleted, completedResults, gameParameter, ResultEnum.BANKER, 0.0, Optional.empty());

        return completedResults;
    }

    /**
     * Calculate data for each bet, such as bet amount, balance after each bet, if is broke, etc.
     * @param betResults List of initialized bet results, which do not have bet amount, balance, etc.
     * @param completedResults the calculated results moved from betResults
     * @param gameParameter game parameters
     * @param betOn Banker or Player
     * @param previousBreakBalance balance when this method is called
     * @param optionalStartIndex index of the bet to start with. NOT USED for impl-b
     */
    @Override
    public void calculateByBetOn(List<SingleBetResult> betResults, List<SingleBetResult> completedResults,
                                 GameParameter gameParameter, ResultEnum betOn, double previousBreakBalance,
                                 Optional<Integer> optionalStartIndex) {

        // Set amount for the 1st result
        SingleResultSummary firstResult = betResults.get(0).getSummaryByBetOn(betOn);
        firstResult.setAmount(BET_AMOUNTS[0]);
        firstResult.setCurrentBalance(previousBreakBalance + calcAmountByBetOn(betResults.get(0).getResult(), betOn, BET_AMOUNTS[0]));

        int numOfWins = firstResult.isBetWon() ? 1 : 0;
        int numOfLooses = firstResult.isBetWon() ? 0 : 1;

        int brokenIndex = -1;
        for (int i = 0; i < betResults.size() - 1; i++) {

            SingleResultSummary currResult = betResults.get(i).getSummaryByBetOn(betOn);
            SingleResultSummary nextResult = betResults.get(i + 1).getSummaryByBetOn(betOn);

            numOfWins += nextResult.isBetWon() ? 1 : 0;
            numOfLooses += nextResult.isBetWon() ? 0 : 1;

            double nextAmount = getNextAmount(betResults, gameParameter, i, currResult);

            nextResult.setAmount(nextAmount);
            nextResult.setCurrentBalance(currResult.getCurrentBalance() +
                    calcAmountByBetOn(betResults.get(i + 1).getResult(), betOn, nextAmount));

            List<String> breakReasons = checkBreak(
                    gameParameter, previousBreakBalance, numOfWins, numOfLooses, nextResult, nextAmount);
            if (!breakReasons.isEmpty()) {
                nextResult.setBreakPoint(true);
                brokenIndex = i + 1;
                previousBreakBalance = nextResult.getCurrentBalance();
                nextResult.setBreakReasons(breakReasons);
//                log.info("{} - Broken ================== at {} ", betOn, brokenIndex);
                break;
            }
        }

        // ********* BROKEN *************
        if (brokenIndex >= 0) {
            processBroken(betResults, completedResults, brokenIndex);
        } else {
            completedResults.addAll(betResults);
            betResults.clear();
        }

        if (!CollectionUtils.isEmpty(betResults)) {
            calculateByBetOn(betResults, completedResults, gameParameter, betOn, previousBreakBalance, Optional.empty());
        }
    }

    private static List<String> checkBreak(GameParameter gameParameter, double previousBreakBalance,
                                           int numOfWins, int numOfLooses, SingleResultSummary nextResult,
                                           double nextAmount) {
        List<String> breakReasons = new ArrayList<>();
        if (nextResult.isBetWon()) {
            return breakReasons;
        }

        if (nextAmount == BET_AMOUNTS[BET_AMOUNTS.length - 1]) {
            breakReasons.add(BreakReasonEnum.REACHED_BREAK_AMOUNT.getCode());
        }

        if (nextResult.getCurrentBalance() - previousBreakBalance >= gameParameter.getWinBalanceToBreak()
                || nextResult.getCurrentBalance() - previousBreakBalance <= gameParameter.getLooseBalanceToBreak()) {
            breakReasons.add(BreakReasonEnum.REACHED_BREAK_BALANCE.getCode());
        }

        if (numOfWins >= gameParameter.getWinLostPairsTOBreak() && numOfLooses >= gameParameter.getWinLostPairsTOBreak()) {
            breakReasons.add(BreakReasonEnum.REACHED_MAX_WIN_LOOSE_PAIRS.getCode());
        }

        return breakReasons;
    }

    /**
     * Calculate the bet amount for the next bet
     * @return the bet amount for the next bet
     */
    private double getNextAmount(List<SingleBetResult> betResults, GameParameter param, int i, SingleResultSummary currResult) {
        double nextAmount;
        if (currResult.isBetWon()) {
            if (isSameResultsByBackwardsOffset(betResults, i, param.getWinsToIncrease())) {
                nextAmount = findNextAmountByOffset(currResult.getAmount(), 1);
            } else {
                nextAmount = currResult.getAmount();
            }
        } else {
            if (isSameResultsByBackwardsOffset(betResults, i, param.getLostsToStopIncrease())) {
                nextAmount = currResult.getAmount();
            } else {
                nextAmount = findNextAmountByOffset(currResult.getAmount(), 1);
            }
        }
        return nextAmount;
    }

    private void processBroken(List<SingleBetResult> betResults, List<SingleBetResult> completedResults, int brokenIndex) {
        if (brokenIndex == betResults.size() - 1) {   // Broken on the last one
            completedResults.addAll(betResults);
            betResults.clear();
            return;
        }

        completedResults.addAll(betResults.subList(0, brokenIndex + 1));  // Add completed to the completedResults
        betResults.subList(0, brokenIndex + 1).clear();
    }

    boolean isSameResultsByBackwardsOffset(List<SingleBetResult> betResults, int currentIndex, int offset) {
        if (currentIndex - offset < 0) {
            return false;
        }

        for (int i = currentIndex - 1; i >= currentIndex - offset; i--) {
            if (!betResults.get(currentIndex).getResult().equals(betResults.get(i).getResult())) {
                return false;
            }
        }

        return true;
    }

    @Override
    public boolean isActualIndex(int currIndex, int specifiedIndex, List<SingleBetResult> betResults, ResultEnum betOn) {
        // TBD base on whether continue to bet when the bet is broken
        return false;
    }

}
