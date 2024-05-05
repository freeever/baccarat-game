package com.dit.baccarat.service.v3;

import com.dit.baccarat.comm.BreakReasonEnum;
import com.dit.baccarat.comm.ResultEnum;
import com.dit.baccarat.config.GameConfig;
import com.dit.baccarat.config.GameConfigV3;
import com.dit.baccarat.dto.comm.SingleBetResult;
import com.dit.baccarat.dto.comm.SingleResultSummary;
import com.dit.baccarat.dto.comm.v3.GameParameterV3;
import com.dit.baccarat.service.BaseBetCalculatorService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.ArrayList;
import java.util.List;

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
@Service
public class BetCalculatorServiceV3 extends BaseBetCalculatorService<GameParameterV3> {

    public BetCalculatorServiceV3(GameConfigV3 gameConfig) {
        super(gameConfig);
    }
    
    @Override
    public List<SingleBetResult> calculateResult(List<SingleBetResult> oriResults, GameParameterV3 gameParameter3) {
        log.trace("BetCalculatorService V3 :: calculateResult");

        // Because of BROKEN could happen, need to move result around
        List<SingleBetResult> playerCompleted = new ArrayList<>();
        calculateByBetOn(oriResults, playerCompleted, gameParameter3, ResultEnum.PLAYER, 0.0);

        List<SingleBetResult> completedResults = new ArrayList<>();
        calculateByBetOn(playerCompleted, completedResults, gameParameter3, ResultEnum.BANKER, 0.0);

        return completedResults;
    }

    /**
     * Calculate data for each bet, such as bet amount, balance after each bet, if is broke, etc.
     * @param betResults List of initialized bet results, which do not have bet amount, balance, etc.
     * @param completedResults the calculated results moved from betResults
     * @param gameParameter3 game parameters
     * @param betOn Banker or Player
     * @param previousBreakBalance balance when this method is called
     */
    public void calculateByBetOn(List<SingleBetResult> betResults, List<SingleBetResult> completedResults,
                                 GameParameterV3 gameParameter3, ResultEnum betOn, double previousBreakBalance) {

        // Set amount for the 1st result
        SingleResultSummary firstResult = betResults.get(0).getSummaryByBetOn(betOn);
        firstResult.setAmount(gameConfig.getBetAmounts()[0]);
        firstResult.setCurrentBalance(previousBreakBalance
                + calcAmountByBetOn(betResults.get(0).getResult(), betOn, gameConfig.getBetAmounts()[0]));

        int numOfWins = firstResult.isBetWon() ? 1 : 0;
        int numOfLooses = firstResult.isBetWon() ? 0 : 1;

        int brokenIndex = -1;
        for (int i = 0; i < betResults.size() - 1; i++) {

            SingleResultSummary currResult = betResults.get(i).getSummaryByBetOn(betOn);
            SingleResultSummary nextResult = betResults.get(i + 1).getSummaryByBetOn(betOn);

            numOfWins += nextResult.isBetWon() ? 1 : 0;
            numOfLooses += nextResult.isBetWon() ? 0 : 1;

            double nextAmount = getNextAmount(betResults, gameParameter3, i, currResult);

            nextResult.setAmount(nextAmount);
            nextResult.setCurrentBalance(currResult.getCurrentBalance() +
                    calcAmountByBetOn(betResults.get(i + 1).getResult(), betOn, nextAmount));

            List<String> breakReasons = checkBreak(
                    gameParameter3, previousBreakBalance, numOfWins, numOfLooses, nextResult, nextAmount);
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
            calculateByBetOn(betResults, completedResults, gameParameter3, betOn, previousBreakBalance);
        }
    }

    private List<String> checkBreak(GameParameterV3 gameParameter3, double previousBreakBalance,
                                    int numOfWins, int numOfLooses, SingleResultSummary nextResult,
                                    double nextAmount) {
        List<String> breakReasons = new ArrayList<>();
        if (nextResult.isBetWon()) {
            return breakReasons;
        }

        if (nextAmount == gameConfig.getBetAmounts()[gameConfig.getBetAmounts().length - 1]) {
            breakReasons.add(BreakReasonEnum.REACHED_BREAK_AMOUNT.getCode());
        }

        if (nextResult.getCurrentBalance() - previousBreakBalance >= gameParameter3.getWinBalanceToBreak()
                || nextResult.getCurrentBalance() - previousBreakBalance <= gameParameter3.getLooseBalanceToBreak()) {
            breakReasons.add(BreakReasonEnum.REACHED_BREAK_BALANCE.getCode());
        }

        if (numOfWins >= gameParameter3.getWinLoosePairsTOBreak() && numOfLooses >= gameParameter3.getWinLoosePairsTOBreak()) {
            breakReasons.add(BreakReasonEnum.REACHED_MAX_WIN_LOOSE_PAIRS.getCode());
        }

        return breakReasons;
    }

    /**
     * Calculate the bet amount for the next bet
     * @return the bet amount for the next bet
     */
    private double getNextAmount(List<SingleBetResult> betResults, GameParameterV3 param, int i, SingleResultSummary currResult) {
        double nextAmount;
        if (currResult.isBetWon()) {
            if (isSameResultsByBackwardsOffset(betResults, i, param.getWinsToIncrease())) {
                nextAmount = findNextAmountByOffset(currResult.getAmount(), 1);
            } else {
                nextAmount = currResult.getAmount();
            }
        } else {
            if (isSameResultsByBackwardsOffset(betResults, i, param.getLoosesToStopIncrease())) {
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

        for (int i = currentIndex - 1; i >= currentIndex - offset + 1; i--) {
            if (!betResults.get(currentIndex).getResult().equals(betResults.get(i).getResult())) {
                return false;
            }
        }

        return true;
    }

}
