package com.dit.baccarat.service.v2;

import com.dit.baccarat.comm.ResultEnum;
import com.dit.baccarat.config.GameConfig;
import com.dit.baccarat.dto.comm.GameParameter;
import com.dit.baccarat.dto.comm.GameResult;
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
 *   - For 2 consequent WINS after loose, if their amount are both e.g. 18, and the bet amount list BET_AMOUNTS is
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
    public List<SingleBetResult> calculateResult(List<SingleBetResult> oriResults, GameParameter gameParameter,
                                                 GameResult gameResult) {
        log.trace("BetCalculatorService V2 :: calculateResult");

        // Because of BROKEN could happen, need to move result around
        List<SingleBetResult> playerCompleted = new ArrayList<>();
        // Set amount for the 1st result
        setFirstBetResult(oriResults, ResultEnum.PLAYER, gameResult.getPlayerBalance(), 0.0);
        calculateByBetOn(oriResults, playerCompleted, ResultEnum.PLAYER, gameResult.getPlayerBalance());

        List<SingleBetResult> completedResults = new ArrayList<>();
        // Set amount for the 1st result
        setFirstBetResult(playerCompleted, ResultEnum.BANKER, gameResult.getBankerBalance(), 0.0);
        calculateByBetOn(playerCompleted, completedResults, ResultEnum.BANKER, gameResult.getBankerBalance());

        return completedResults;
    }

    /**
     * Calculate data for each bet, such as bet amount, balance after each bet, if is broke, etc.
     * @param betResults List of initialized bet results, which do not have bet amount, balance, etc.
     * @param completedResults the calculated results moved from betResults
     * @param betOn Banker or Player
     * @param previousBreakBalance balance when this method is called
     */
    public void calculateByBetOn(List<SingleBetResult> betResults, List<SingleBetResult> completedResults,
                                 ResultEnum betOn, double previousBreakBalance) {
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
            calculateByBetOn(betResults, completedResults, betOn, balanceOnBroken);
        }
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
        if (currResult.isWon()) {
            if (!preResult.isWon()) {
                return currAmount;
            } else {
                int streak = 1;
                for (int j = currIndex - 2; j >= 0 && betResults.get(j).getSummaryByBetOn(betOn).isWon(); j--) {
                    streak++;
                }
                if (streak % 2 == 0) {
                    return currAmount;
                } else {
                    return findPreviousAmountByOffset(currAmount, 3);
                }
            }
        } else {
            if (!preResult.isWon()) {
                return findNextAmountFromAmountList(currAmount);
            }

            if (preResult.isWon()) {  // When current is LOOSE, previous is WIN
                int streak = 1;
                for (int j = currIndex - 2; j >= 0 && betResults.get(j).getSummaryByBetOn(betOn).isWon(); j--) {
                    streak++;
                }
                if (streak % 2 == 0) {
                    return findNextAmountFromAmountList(currAmount);
                } else {
                    return currAmount;
                }
            }
        }

        return currAmount;
    }
}
