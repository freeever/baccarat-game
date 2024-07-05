package com.dit.baccarat.service.v4;

import com.dit.baccarat.comm.BreakReasonEnum;
import com.dit.baccarat.comm.ResultEnum;
import com.dit.baccarat.config.GameConfigV4;
import com.dit.baccarat.dto.comm.GameResult;
import com.dit.baccarat.dto.comm.SingleBetResult;
import com.dit.baccarat.dto.comm.SingleResultSummary;
import com.dit.baccarat.dto.comm.v4.GameParameterV4;
import com.dit.baccarat.service.BaseBetCalculatorService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.ArrayList;
import java.util.List;

/**
 * Option 1: If set restartPerShoe = true AND profitToStopCurrentShoe > 0 Then
 *               Every shoe starts from scratch
 *               Every shoe could be stopped in the middle if conditions are met
 * Option 2: If set restartPerShoe = false AND profitToStopCurrentShoe <= 0 Then
 *               Same as before
 * <p>
 * Implementation 4
 *   - Basic amount change:
 *     - 1. WON column
 *       - Calculate amount for next bet
 *         - Find the previous { numLostAmountsForNextAmount } UN_CANCELLED LOST bet(s)
 *           - If 1 to { numLostAmountsForNextAmount } UN_CANCELLED LOST bets are found
 *             Then ext bet amount = sum of amount of found UN_CANCELLED LOST bets
 *           - If Not Found
 *             Then next bet amount = amountWhenNotEnoughLooseToCancel
 *       - Cancel UN_CANCELLED LOST bet(s)
 *         - if previous bet is LOOSE
 *           Then Cancel the previous bet
 *         - if previous bet is WIN
 *           Then Find the previous { numLostAmountsForNextAmount } UN_CANCELLED LOST bet(s)
 *           - If 1 to { numLostAmountsForNextAmount } UN_CANCELLED LOST bets are found
 *             Then Cancel the found UN_CANCELLED LOST bet(s)
 * <p>
 *     - 2. LOST column
 *       - Calculate amount for next bet
 *         Increase by 1 place in BET_AMOUNTS (See below NOTE) until { loosesToStopIncrease } in a row;
 *         NOTE ******************* Bet amount for both WON and LOOSE bets could be the amount that does not exist in BET_AMOUNTS
 * <p>
 *   - Start from first in BET_AMOUNTS for each shoe
 *   - Break when
 *     - Bet amount >= { betAmountToBreak }
 *   - Restart upon every break
 */
@Slf4j
@Service
public class BetCalculatorServiceV4 extends BaseBetCalculatorService<GameParameterV4> {

    public BetCalculatorServiceV4(GameConfigV4 gameConfig) {
        super(gameConfig);
    }

    @Override
    public List<SingleBetResult> calculateResult(List<SingleBetResult> oriResults, GameParameterV4 gameParameter,
                                                 GameResult gameResult) {
        log.trace("BetCalculatorService V4 :: calculateResult :: bets :: {}", oriResults.size());

        // Because of BROKEN could happen, need to move result around
        List<SingleBetResult> playerCompleted = new ArrayList<>();
        // Set amount for the 1st result
        calculateByBetOn(oriResults, playerCompleted, gameParameter, ResultEnum.PLAYER, gameResult.getPlayerBalance(), 0.0);

        List<SingleBetResult> completedResults = new ArrayList<>();
        calculateByBetOn(playerCompleted, completedResults, gameParameter, ResultEnum.BANKER, gameResult.getBankerBalance(), 0.0);

        return completedResults;
    }

    /**
     * Calculate data for each bet, such as bet amount, balance after each bet, if is broke, etc.
     * @param betResults List of initialized bet results, which do not have bet amount, balance, etc.
     * @param completedResults the calculated results moved from betResults
     * @param gameParameter game parameters
     * @param betOn Banker or Player
     * @param previousBalance balance when this method is called, which is first call, next ball upon break,
     *                        or next call on restart on each shoe (if enabled)
     * @param previousBalanceOfCurrRound balance of current round
     */
    public void calculateByBetOn(List<SingleBetResult> betResults, List<SingleBetResult> completedResults,
                                 GameParameterV4 gameParameter, ResultEnum betOn,
                                 double previousBalance, double previousBalanceOfCurrRound) {

        // Set amount for the 1st result
        setFirstBetResult(betResults, betOn, previousBalance, previousBalanceOfCurrRound);

        int brokenIndex = -1;
        for (int i = 0; i < betResults.size() - 1; i++) {
            SingleResultSummary currResult = betResults.get(i).getSummaryByBetOn(betOn);
            SingleResultSummary nextResult = betResults.get(i + 1).getSummaryByBetOn(betOn);

            double nextAmount = getNextAmount(betResults, gameParameter, i, currResult, betOn);

            nextResult.setAmount(nextAmount);
            nextResult.setCurrentBalance(currResult.getCurrentBalance() +
                    calcAmountByBetOn(betResults.get(i + 1).getResult(), betOn, nextAmount));
            nextResult.setBalanceOfCurrentRound(currResult.getBalanceOfCurrentRound() +
                    calcAmountByBetOn(betResults.get(i + 1).getResult(), betOn, nextAmount));

            // ********* when stop amount is reached and next is loose *************
            if (toStopCurrentRound(gameParameter, currResult, nextResult)) {
                processStop(betResults, completedResults, betOn, i + 1);
                return;
            }

            List<String> breakReasons = checkBreak(gameParameter, nextAmount);
            if (!breakReasons.isEmpty()) {
                nextResult.setBreakPoint(true);
                brokenIndex = i + 1;
                previousBalance = nextResult.getCurrentBalance();
                previousBalanceOfCurrRound = nextResult.getBalanceOfCurrentRound();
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
            calculateByBetOn(betResults, completedResults, gameParameter, betOn, previousBalance, previousBalanceOfCurrRound);
        }
    }

    /**
     * Calculate the bet amount for the next bet
     * @return the bet amount for the next bet
     */
    private double getNextAmount(List<SingleBetResult> betResults, GameParameterV4 gameParameter, int currIndex,
                                 SingleResultSummary currResult, ResultEnum betOn) {
        if (currResult.isWon()) {
            return calculateNextAmountOnWin(betResults, gameParameter, currIndex, betOn);
        } else {
            return calculateNextAmountOnLoss(betResults, gameParameter, currIndex, currResult);
        }
    }

    private double calculateNextAmountOnWin(List<SingleBetResult> betResults, GameParameterV4 gameParameter,
                                            int currIndex, ResultEnum betOn) {
        if (currIndex == 0) {
            return gameParameter.getAmountWhenNotEnoughLooseToCancel();
        }

        SingleResultSummary previousResult = betResults.get(currIndex - 1).getSummaryByBetOn(betOn);
        cancelPreviousLooseBets(betResults, gameParameter, currIndex, betOn, previousResult);

        double nextAmount = sumUncancelledBetAmounts(betResults, gameParameter, currIndex, betOn);
        if (nextAmount == 0) {
            nextAmount = gameParameter.getAmountWhenNotEnoughLooseToCancel();
        }

        return nextAmount;
    }

    private void cancelPreviousLooseBets(List<SingleBetResult> betResults, GameParameterV4 gameParameter,
                                         int currIndex, ResultEnum betOn, SingleResultSummary previousResult) {
        if (!previousResult.isWon()) {
            previousResult.setCancelled(true);
        } else {
            for (int i = currIndex - 1, countUncancelledBets = 0; i >= 0 && countUncancelledBets < gameParameter.getNumLostAmountForNextAmount(); i--) {
                SingleResultSummary result = betResults.get(i).getSummaryByBetOn(betOn);
                if (!result.isWon() && !result.isCancelled()) {
                    result.setCancelled(true);
                    ++countUncancelledBets;
                }
            }
        }
    }

    private double sumUncancelledBetAmounts(List<SingleBetResult> betResults, GameParameterV4 gameParameter,
                                            int currIndex, ResultEnum betOn) {
        double nextAmount = 0;
        for (int i = currIndex - 1, countUncancelledBets = 0; i >= 0 && countUncancelledBets < gameParameter.getNumLostAmountForNextAmount(); i--) {
            SingleResultSummary result = betResults.get(i).getSummaryByBetOn(betOn);
            if (!result.isWon() && !result.isCancelled()) {
                nextAmount += result.getAmount();
                ++countUncancelledBets;
            }
        }
        return nextAmount;
    }

    private double calculateNextAmountOnLoss(List<SingleBetResult> betResults, GameParameterV4 gameParameter,
                                             int currIndex, SingleResultSummary currResult) {
        if (isSameResultsByBackwardsOffset(betResults, currIndex, gameParameter.getLoosesToStopIncrease())) {
            return currResult.getAmount();
        } else {
            return findNextAmountFromAmountList(currResult.getAmount());
        }
    }

    private List<String> checkBreak(GameParameterV4 gameParameter, double nextAmount) {
        List<String> breakReasons = new ArrayList<>();
        if (nextAmount >= gameParameter.getBetAmountToBreak()) {
            breakReasons.add(BreakReasonEnum.REACHED_BREAK_AMOUNT.getCode());
        }

        return breakReasons;
    }

    private static boolean toStopCurrentRound(GameParameterV4 gameParameter, SingleResultSummary currResult, SingleResultSummary nextResult) {
        return gameParameter.getRestartPerShoe() != null
                && gameParameter.getRestartPerShoe().booleanValue()
                && (gameParameter.getProfitToStopCurrentShoe() > 0
                && currResult.getBalanceOfCurrentRound() >= gameParameter.getProfitToStopCurrentShoe()
                && currResult.isWon()
                && !nextResult.isWon()) || gameParameter.getLooseToStopCurrentShoe() < 0 && currResult.getBalanceOfCurrentRound() <= gameParameter.getLooseToStopCurrentShoe();
    }
}
