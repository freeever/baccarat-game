package com.dit.baccarat.service.v2;

import com.dit.baccarat.comm.ResultEnum;
import com.dit.baccarat.config.GameConfig;
import com.dit.baccarat.dto.comm.GameParameter;
import com.dit.baccarat.dto.comm.SingleBetResult;
import com.dit.baccarat.dto.comm.SingleResultSummary;
import com.dit.baccarat.service.BaseBetCalculatorService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Implementation B
 *   - Basic amount change: WIN - Same Amount, LOOSE - Next Amount. This rule might be impacted by the later rules
 *   - Start from start amount (10) for each shoe
 *   - Stop betting til the next shoe when it's broken
 *   - Upon 1 0 1 (WIN - LOOSE - WIN), the next bet amount (for the 2nd WIN) is the same amount as the first 2 (WIN -LOOSE)
 *   - For 2 consequent WINS, if their amount is e.g. 18, and the bet amount list BET_AMOUNTS is
 *     [ 10, 12, 14, 16, 18, 21, ...], the next bet amount is the amount 3 places before the index of 18 in BET_AMOUNTS,
 *     which is 12.
 */
@Slf4j
@Service
public class BetCalculatorServiceV2 extends BaseBetCalculatorService<GameParameter> {

    public BetCalculatorServiceV2(GameConfig gameConfig) {
        super(gameConfig);
    }
    
    @Override
    public List<SingleBetResult> calculateResult(List<SingleBetResult> oriResults, GameParameter gameParameter) {
        log.trace("BetCalculatorService V2 :: calculateResult");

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
    public void calculateByBetOn(List<SingleBetResult> betResults, List<SingleBetResult> completedResults,
                                 GameParameter gameParameter, ResultEnum betOn, double previousBreakBalance,
                                 Optional<Integer> optionalStartIndex) {
        // Set amount for the 1st result
        SingleResultSummary firstResult = betResults.get(0).getSummaryByBetOn(betOn);
        firstResult.setAmount(gameConfig.getBetAmounts()[0]);
        firstResult.setCurrentBalance(previousBreakBalance + calcAmountByBetOn(betResults.get(0).getResult(), betOn, gameConfig.getBetAmounts()[0]));

        int brokenIndex = -1;
        double balanceOnBroken = 0;
        for (int i = 0; i < betResults.size() - 1; i++) {

            SingleResultSummary currResult = betResults.get(i).getSummaryByBetOn(betOn);
            SingleResultSummary nextResult = betResults.get(i + 1).getSummaryByBetOn(betOn);
            double nextAmount = getNextAmount(betResults, i, betOn);
            nextResult.setAmount(nextAmount);
            nextResult.setCurrentBalance(currResult.getCurrentBalance() +
                    calcAmountByBetOn(betResults.get(i + 1).getResult(), betOn, nextAmount));

            if (nextAmount == gameConfig.getBetAmounts()[gameConfig.getBetAmounts().length - 1]) {
                nextResult.setBreakPoint(true);
                brokenIndex = i + 1;
                balanceOnBroken = nextResult.getCurrentBalance();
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
            calculateByBetOn(betResults, completedResults, gameParameter, betOn, balanceOnBroken, Optional.empty());
        }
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

    /**
     * Get the bet amount for the next bet
     * @param betResults bet result list
     * @param currIndex Index of the current bet result
     * @param betOn Banker or Player
     * @return the amount that will be assigned to the next bet result in betResults
     */
    private double getNextAmount(List<SingleBetResult> betResults, int currIndex, ResultEnum betOn) {

        SingleResultSummary currResult = betResults.get(currIndex).getSummaryByBetOn(betOn);

        double currAmount = currResult.getAmount();
        if (currIndex == 0) {
            return currAmount;
        }

        SingleResultSummary preResult = betResults.get(currIndex - 1).getSummaryByBetOn(betOn);
        if (currResult.isBetWon()) {
            if (!preResult.isBetWon()) {
                return currAmount;
            } else {
                int streak = 1;
                for (int j = currIndex - 2; j >= 0 && betResults.get(j).getSummaryByBetOn(betOn).isBetWon(); j--) {
                    streak++;
                }
                if (streak % 2 == 0) {
                    return currAmount;
                } else {
                    return findPreviousAmountByOffset(currAmount, 3);
                }
            }
        } else {
            if (!preResult.isBetWon()) {
                return findNextAmountByOffset(currAmount, 1);
            }

            if (preResult.isBetWon()) {
                int streak = 1;
                for (int j = currIndex - 2; j >= 0 && betResults.get(j).getSummaryByBetOn(betOn).isBetWon(); j--) {
                    streak++;
                }
                if (streak % 2 == 0) {
                    return findNextAmountByOffset(currAmount, 1);
                } else {
                    return currAmount;
                }
            }
        }

        return currAmount;
    }
}
