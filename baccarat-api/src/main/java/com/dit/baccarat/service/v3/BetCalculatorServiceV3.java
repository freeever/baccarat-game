package com.dit.baccarat.service.v3;

import com.dit.baccarat.comm.BreakReasonEnum;
import com.dit.baccarat.comm.ResultEnum;
import com.dit.baccarat.config.GameConfigV3;
import com.dit.baccarat.dto.comm.GameResult;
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
 *     - WON column - Same Amount until { winsToIncrease } in a row; then increase by 1 place in BET_AMOUNTS until LOST
 *     - LOST column - Increase by 1 place in BET_AMOUNTS until { loosesToStopIncrease } in a row; then stop changing until WON
 *   - Start from first in BET_AMOUNTS for each shoe
 *   - Break when
 *     - Reach the last amount in BET_AMOUNTS, or
 *     - Both WON and LOST reach { winLoosePairsTOBreak } times, or
 *     - Profit reaches { winBalanceToBreak }， or
 *     - Lost money reaches { looseBalanceToBreak }
 *   - Restart upon every break
 */
@Slf4j
@Service
public class BetCalculatorServiceV3 extends BaseBetCalculatorService<GameParameterV3> {

    public BetCalculatorServiceV3(GameConfigV3 gameConfig) {
        super(gameConfig);
    }
    
    @Override
    public List<SingleBetResult> calculateResult(List<SingleBetResult> oriResults, GameParameterV3 gameParameter,
                                                 GameResult gameResult) {
        log.trace("BetCalculatorService V3 :: calculateResult");

        // Because of BROKEN could happen, need to move result around
        List<SingleBetResult> playerCompleted = new ArrayList<>();
        // Set amount for the 1st result
        setFirstBetResult(oriResults, ResultEnum.PLAYER, gameResult.getPlayerBalance(), 0.0);
        calculateByBetOn(oriResults, playerCompleted, gameParameter, ResultEnum.PLAYER, gameResult.getPlayerBalance());

        List<SingleBetResult> completedResults = new ArrayList<>();
        // Set amount for the 1st result
        setFirstBetResult(playerCompleted, ResultEnum.BANKER, gameResult.getBankerBalance(), 0.0);
        calculateByBetOn(playerCompleted, completedResults, gameParameter, ResultEnum.BANKER, gameResult.getBankerBalance());

        return completedResults;
    }

    /**
     * Calculate data for each bet, such as bet amount, balance after each bet, if is broke, etc.
     * @param betResults List of initialized bet results, which do not have bet amount, balance, etc.
     * @param completedResults the calculated results moved from betResults
     * @param gameParameter game parameters
     * @param betOn Banker or Player
     * @param previousBalance balance when this method is called
     */
    public void calculateByBetOn(List<SingleBetResult> betResults, List<SingleBetResult> completedResults,
                                 GameParameterV3 gameParameter, ResultEnum betOn, double previousBalance) {

        SingleResultSummary firstResult = betResults.get(0).getSummaryByBetOn(betOn);
        int numOfWins = firstResult.isWon() ? 1 : 0;
        int numOfLooses = firstResult.isWon() ? 0 : 1;

        int brokenIndex = -1;
        for (int i = 0; i < betResults.size() - 1; i++) {

            SingleResultSummary currResult = betResults.get(i).getSummaryByBetOn(betOn);
            SingleResultSummary nextResult = betResults.get(i + 1).getSummaryByBetOn(betOn);

            numOfWins += nextResult.isWon() ? 1 : 0;
            numOfLooses += nextResult.isWon() ? 0 : 1;

            double nextAmount = getNextAmount(betResults, gameParameter, i, currResult);

            nextResult.setAmount(nextAmount);
            nextResult.setCurrentBalance(currResult.getCurrentBalance() +
                    calcAmountByBetOn(betResults.get(i + 1).getResult(), betOn, nextAmount));

            List<String> breakReasons = checkBreak(
                    gameParameter, previousBalance, numOfWins, numOfLooses, nextResult, nextAmount);
            if (!breakReasons.isEmpty()) {
                nextResult.setBreakPoint(true);
                brokenIndex = i + 1;
                previousBalance = nextResult.getCurrentBalance();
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
            calculateByBetOn(betResults, completedResults, gameParameter, betOn, previousBalance);
        }
    }

    private List<String> checkBreak(GameParameterV3 gameParameter, double previousBreakBalance,
                                    int numOfWins, int numOfLooses, SingleResultSummary nextResult,
                                    double nextAmount) {
        List<String> breakReasons = new ArrayList<>();
        if (nextResult.isWon()) {
            return breakReasons;
        }

        if (nextAmount == gameConfig.getBetAmounts()[gameConfig.getBetAmounts().length - 1]) {
            breakReasons.add(BreakReasonEnum.REACHED_BREAK_AMOUNT.getCode());
        }

        if (nextResult.getCurrentBalance() - previousBreakBalance >= gameParameter.getWinBalanceToBreak()
                || nextResult.getCurrentBalance() - previousBreakBalance <= gameParameter.getLooseBalanceToBreak()) {
            breakReasons.add(BreakReasonEnum.REACHED_BREAK_BALANCE.getCode());
        }

        if (numOfWins >= gameParameter.getWinLoosePairsTOBreak() && numOfLooses >= gameParameter.getWinLoosePairsTOBreak()) {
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
        if (currResult.isWon()) {
            if (isSameResultsByBackwardsOffset(betResults, i, param.getWinsToIncrease())) {
                nextAmount = findNextAmountFromAmountList(currResult.getAmount());
            } else {
                nextAmount = currResult.getAmount();
            }
        } else {
            if (isSameResultsByBackwardsOffset(betResults, i, param.getLoosesToStopIncrease())) {
                nextAmount = currResult.getAmount();
            } else {
                nextAmount = findNextAmountFromAmountList(currResult.getAmount());
            }
        }
        return nextAmount;
    }
}
