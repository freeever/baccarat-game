package com.dit.baccarat.service;

import com.dit.baccarat.dto.ResultEnum;
import com.dit.baccarat.dto.SingleBetResult;
import com.dit.baccarat.dto.SingleResultSummary;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Implementation A
 *   - Basic amount change: WIN - Next Amount, LOOS - Same Amount. This rule might be impacted by the later rules
 *   - Start from start amount (10) for each shoe
 *   - Continue betting upon break
 *   - For 0 1 0 1 group, next amount is the amount prior to the first 0 in the group
 *   - When consequent 2 wins, the next amount is the same as the 2nd win amount
 *   - For consequent 3 or more wins, go backwards to offset until WIN - LOOSE == 0
 *     - If next (backwards) is "1" and then "0", by pass them and repeat checking this "0 1" group until no more this pair.
 *       Then get the amount that is prior to the last found pair, and take the next amount in BET_AMOUNTS as the next bet amount.
 *     - If no "0 1" pair is found, get the prior amount, and and take the next amount in BET_AMOUNTS as the next bet amount.
 */
@Slf4j
@Profile("impl_a")
@Service
public class BetCalculatorImplA implements BetCalculator {

    @Override
    public List<SingleBetResult> calculateResult(List<SingleBetResult> betResults) {
        calculateByBetOn(betResults, null, ResultEnum.PLAYER, Optional.of(0), Optional.of(0.0));
        calculateByBetOn(betResults, null, ResultEnum.BANKER, Optional.of(0), Optional.of(0.0));

        return betResults;
    }

    /**
     * Calculate data for each bet, such as bet amount, balance after each bet, if is break point, etc.
     * @param betResults List of initial bet results
     * @param completedResults Not used for impl-a
     * @param betOn Banker or Player
     * @param optionalStartIndex index of the bet to start with
     * @param optionalCurrBalance balance after each bet
     */
    @Override
    public void calculateByBetOn(List<SingleBetResult> betResults, List<SingleBetResult> completedResults,
                                 ResultEnum betOn,
                                 Optional<Integer> optionalStartIndex, Optional<Double> optionalCurrBalance) {
        if (!optionalStartIndex.isPresent() || !optionalCurrBalance.isPresent()) {
            throw new RuntimeException("startIndex and currentBalance are REQUIRED");
        }

        Integer startIndex = optionalStartIndex.get();
        double currentBalance = optionalCurrBalance.get();
        int betAmount = BET_AMOUNTS[0];
        int winsInARow = 0;

        for (int index = startIndex; index < betResults.size(); index++) {
            log.trace("Calculating No. {} result for Betting On {} ... ...", index+1, betOn);
            int previousAmount = betAmount;
            SingleBetResult singleBetResult =  betResults.get(index);
            SingleResultSummary betResultRow = singleBetResult.getSummaryByBetOn(betOn);
            betResultRow.setAmount(betAmount);

            if (singleBetResult.getResult().equals(betOn)) {  // Win the current bet
                betResultRow.setBetWon(true);
                if (betOn.equals(ResultEnum.PLAYER)) {
                    currentBalance += betAmount;
                } else {
                    currentBalance += betAmount * 0.95;  // 5% commission for banker win
                }

                if (winsInARow == 0) {
                    betAmount = getBetAmountForFirstWonBet(betAmount, betResults, index, betOn);
                } else if (winsInARow == 1) {
                    // betAmount Do Not Change
                } else if (winsInARow >= 2) {
                    betAmount = getNextBetAmountForConsequentWins(betResults, betOn, betAmount, index);
                }

                winsInARow++;

            } else if (singleBetResult.getResult().equals(ResultEnum.TIE)) { // Tie
                // Do nothing for 'TIE' in terms of balance or bet amount change
            } else {  // The current bet is LOST
                currentBalance -= betAmount;
                winsInARow = 0;
            }

            betResultRow.setCurrentBalance(currentBalance);
            betResultRow.setWinsInARow(winsInARow);

            if (previousAmount == BET_AMOUNTS[BET_AMOUNTS.length - 1]) {
                log.trace("Bet for {} breaks on No. {}", betOn, index+1);
                betResultRow.setBreakPoint(true);
                calculateByBetOn(betResults, null, betOn, Optional.of(index+1), Optional.of(currentBalance));
                return;
            }
        }
    }

    /**
     * When the current bet is the 3rd or more WON bet in a consequent WON bets, get the next bet amount
     */
    public int getNextBetAmountForConsequentWins(List<SingleBetResult> betResults, ResultEnum betOn,
                                                 int betAmount, int currIndex) {
        int backTotalWins = 0;
        for (int index = currIndex; index >= 0; index--) {
            if (betResults.get(index).getResult().equals(ResultEnum.TIE)) {
                continue;
            }

            if (betResults.get(index).getSummaryByBetOn(betOn).isBreakPoint()) {
                return BET_AMOUNTS[0];
            }

            if (betResults.get(index).getResult().equals(betOn)) {
                ++backTotalWins;
            } else {
                --backTotalWins;
            }

            if (backTotalWins == 0) {
                if (index > 0) {
                    // Keep looping backward one or more consequent group "0 1", and return the amount prior to
                    // the "0" of the last found group.
                    betAmount = findAmountBy01Group(betResults, index, betOn, currIndex);
                    if (betAmount == -1) {  // Not found 0 1 group
                        SingleResultSummary currBetResult = betResults.get(index - 1).getSummaryByBetOn(betOn);
                        betAmount = getNextAmtFromDefinedAmtList(currBetResult.getAmount(), currBetResult);
                    }

                    return betAmount;
                } else {
                    betAmount = BET_AMOUNTS[0];
                }

                return betAmount;
            } else if (index == 0) {
                betAmount = BET_AMOUNTS[0];
            }
        }

        return betAmount;
    }

    /**
     * If the current bet is the first bet (either the very first bet, or the first bet after a break point) and it's WON,
     * or is WON and its preceding is LOST, then find the amount for the next bet.
     *
     * This contains 2 scenarios:
     * 1. If The previous 3 bets and the current bet are :::: LOST - WON - LOST - WON
     *       And None of them are BREAK POINT
     *       And the bet prior to these 4 bets (currentIndex - 4) is NOT BREAK POINT then
     *       return the betAmount of the PREVIOUS_BET (based on betOn to decide)
     * 2. Else if current bet amount (based on betOn to decide) < MAX amount in BET_AMOUNTS
     *       Find the item in BET_AMOUNTS whose value equals to the give target, return it's next item if exists.
     *
     * @param currentBeAmt Current bet amount
     * @param betResults The result list
     * @param currIndex The current index
     * @param betOn BANKER or PLAYER
     */
    private int getBetAmountForFirstWonBet(int currentBeAmt, List<SingleBetResult> betResults,
                                           int currIndex, ResultEnum betOn) {
        // Scenario #1
        int group0101NextAmount = find0101GroupNextAmount(betResults, currIndex, betOn);
        if (group0101NextAmount > 0) {
            return group0101NextAmount;
        }

        // Scenario #2
        SingleResultSummary currBetResult = betResults.get(currIndex).getSummaryByBetOn(betOn);
        Integer nextBetAmt = getNextAmtFromDefinedAmtList(currentBeAmt, currBetResult);
        if (nextBetAmt != null) {
            return nextBetAmt;
        }

        // The current bet is the BREAK POINT
        return -1;
    }

    private Integer getNextAmtFromDefinedAmtList(int currentBeAmt, SingleResultSummary currBetResult) {
        if (currBetResult.getAmount() < BET_AMOUNTS[BET_AMOUNTS.length - 1]) {
            for (int i = 0; i < BET_AMOUNTS.length - 1; i++) {
                if (BET_AMOUNTS[i] == currentBeAmt) {
                    return BET_AMOUNTS[i + 1];
                }
            }
        }
        return BET_AMOUNTS[0];
    }

    /**
     * Find nex amount for 0101 group LOST - WON - LOST - WON
     * E.g.
     *   #10  #11  #12  #13  #14
     *   1    0    1    0    1    0
     *   10   12   12   14   16
     *        12
     *
     *   For betting on PLAYER, because starting FROM 2nd row of #11 TO 1st row of #14, it matches group pattern:
     *       LOST - WON - LOST - WON
     *   So for the next bet, not matter PLAYER wins or BANKER wins, its amount will be the amount of the bet prior to
     *   the 1st bet in the group, which is the 1st row of #11
     *
     */
    public int find0101GroupNextAmount(List<SingleBetResult> betResults, int currIndex, ResultEnum betOn) {

        if (isActualIndex(currIndex, 0, betResults, betOn)
            || isActualIndex(currIndex, 1, betResults, betOn)
            || isActualIndex(currIndex, 2, betResults, betOn)) {
            return -1;
        }

        if (currIndex >= 3) {
            List<SingleResultSummary> betSummaries = new ArrayList<>();
            for (int i = currIndex; i >= currIndex - 3; i--) {
                betSummaries.add(betResults.get(i).getSummaryByBetOn(betOn));
            }

            // If The previous 3 bets and the current bet are :::: LOST - WON - LOST - WON
            if (!betSummaries.get(3).isBetWon() && betSummaries.get(2).isBetWon()
                    && !betSummaries.get(1).isBetWon() && betSummaries.get(0).isBetWon()) {

                if (isActualIndex(currIndex, 3, betResults, betOn)) {  // Reach the first bet of the current shoe
                    return -1;
                } else if (currIndex >= 4) {
                    betSummaries.add(betResults.get(currIndex - 4).getSummaryByBetOn(betOn));
                    boolean hasBreakPoint = betSummaries.stream().anyMatch(SingleResultSummary::isBreakPoint);
                    if (hasBreakPoint) {
                        return -1;
                    }

                    return betSummaries.get(4).getAmount();
                }
            }
        }

        return -1;
    }

    /**
     * Either currIndex == specifiedIndex, or if counting from the next result of last BREAK_POINT result, the index
     * of result betResults[currIndex] is specifiedIndex
     */
    @Override
    public boolean isActualIndex(int currIndex, int specifiedIndex, List<SingleBetResult> betResults, ResultEnum betOn) {
        if (currIndex == specifiedIndex) {
            return !hasBreakPointBetween(0, currIndex, betResults, betOn);
        } else if (currIndex > specifiedIndex) {
            return !hasBreakPointBetween(currIndex - specifiedIndex, currIndex, betResults, betOn)
                    && betResults.get(currIndex - specifiedIndex - 1).getSummaryByBetOn(betOn).isBreakPoint();
        }

        return false;
    }

    private boolean hasBreakPointBetween(int startIndex, int endIndex, List<SingleBetResult> betResults, ResultEnum betOn) {
        for (int index = startIndex; index <= endIndex; index++) {
            if (betResults.get(index).getSummaryByBetOn(betOn).isBreakPoint()) {
                return true;
            }
        }
        return false;
    }

    /**
     * Given the index of the betResults, iterates backwards from it in betResults. Checks for pair(s) of
     * WON followed LOST (backwards), continuing until it cannot find any more such pairs, THEN
     *  returns the element just before the last found pair
     *
     *  If no pairs are found, it returns -1
     *
     *  If the last found pair is at the start of betResults, returns BET_AMOUNTS[0]
     */
    public int findAmountBy01Group(List<SingleBetResult> betResults, int index, ResultEnum betOn, int currIndexForTrack) {
//        log.info("Current index : {} - findAmountBy01Group Checking 0 1 group from {}", currIndexForTrack, index);
        if (index < 2) {  // Not enough space to have two elements before index
            return -1;
        }

        // Check if the immediate previous pair matches WON and LOST (backward)
        if (isWon(betResults.get(index - 1).getResult(), betOn) && !isWon(betResults.get(index - 2).getResult(), betOn)) {
//            log.info("Found 0 1 pair at {}", index - 2);
            // Start checking further pairs from the next position back
            for (int i = index - 2; i >= 2; i -= 2) {
                if (isWon(betResults.get(i - 1).getResult(), betOn) && !isWon(betResults.get(i - 2).getResult(), betOn)) {
//                    log.info("Found 0 1 pair at {}", i - 2);
                    // Continue checking backwards for the pattern
                    if (i - 2 == 0) {
                        // If the last valid pair starts at the beginning of the list
                        return BET_AMOUNTS[0];
                    }
                } else {// No more valid pairs, return the item before the last valid pair
                    return betResults.get(i - 1).getSummaryByBetOn(betOn).getAmount();
                }
            }
        } else { // The first pair does not match 1, 0 starting from index-1
//            log.info("No Pair is found!");
            return -1;
        }

        // Handle the case where the list is exactly right to end on a valid pair check
        return BET_AMOUNTS[0];
    }

    private boolean isWon(ResultEnum winner, ResultEnum betOn) {
        return betOn.equals(winner);
    }


}
