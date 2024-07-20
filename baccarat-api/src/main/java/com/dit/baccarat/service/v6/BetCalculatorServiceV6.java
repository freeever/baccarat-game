package com.dit.baccarat.service.v6;

import com.dit.baccarat.comm.ResultEnum;
import com.dit.baccarat.config.GameConfigV6;
import com.dit.baccarat.dto.comm.GameResult;
import com.dit.baccarat.dto.comm.SingleBetResult;
import com.dit.baccarat.dto.comm.SingleResultSummary;
import com.dit.baccarat.dto.comm.v6.GameParameterV6;
import com.dit.baccarat.service.BaseBetCalculatorService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.ArrayList;
import java.util.List;

/**
 * Implementation 6.
 * <p>
 * 1. Set the first bet amount by GameConfigV6/GameParameterV6.
 * </p><p>
 * 2. Set next amount and cancel LOST bets (if applicable):
 *    If there are UN_CANCELLED Lost bet(s) Then
 *        If there is only one UN_CANCELLED Lost bet Then
 *            NextAmt = UN_CANCELLED Lost bet amount + GameParameterV6.incrementalAmount/GameConfigV6.defaultIncrementalAmount
 *            If Next Bet is WON Then
 *                Cancel this UN_CANCELLED Lost bet
 *            End If
 *        Else
 *            NextAmt = First UN_CANCELLED Lost bet amount + Last UN_CANCELLED Lost bet amount
 *            If Next Bet is WON Then
 *                Cancel these 2 UN_CANCELLED Lost bets
 *            End If
 *        End If
 *    Else
 *        NextAmt = GameParameterV6.initBetAmount/GameConfigV6.defaultInitBetAmount
 *    End If
 * </p><p>
 * 3. When number of consecutive LOSTs reaches GameParameterV6.maxConsecutiveLostBets/GameConfigV6.defaultMaxConsecutiveLostBets,
 *    stop betting, and restore betting on the next bet of the 1st WIN after the consecutive LOSTs
 * </p><p>
 * 4. For the last number of shoes (decided by GameParameterV6.lastShoeOffset/GameConfigV6.defaultLastShoeOffset)
 *    When all Lost bets are cancelled, STOP the game
 * </p>
 */
@Slf4j
@Service
public class BetCalculatorServiceV6 extends BaseBetCalculatorService<GameParameterV6> {

    public BetCalculatorServiceV6(GameConfigV6 gameConfig) {
        super(gameConfig);
    }

    @Override
    public List<SingleBetResult> calculateResult(List<SingleBetResult> betResults, GameParameterV6 gameParameter,
                                                 GameResult gameResult) {
        log.trace("BetCalculatorService V6 :: calculateResult :: bets :: {}", betResults.size());

        // Set amount for the 1st result
        calculateByBetOn(betResults, gameParameter, ResultEnum.PLAYER);

        calculateByBetOn(betResults, gameParameter, ResultEnum.BANKER);

        return betResults;
    }

    public void calculateByBetOn(List<SingleBetResult> betResults, GameParameterV6 gameParameter, ResultEnum betOn) {
        setByPassFlag(betResults, gameParameter, betOn);
        // Set amount for the 1st result
        setFirstBetResult(betResults, gameParameter, betOn);

        boolean toStop = false;
        for (int i = 0; !toStop && i < betResults.size() - 1; i++) {
            SingleResultSummary currResult = betResults.get(i).getSummaryByBetOn(betOn);
            SingleResultSummary nextResult = betResults.get(i + 1).getSummaryByBetOn(betOn);

            if (nextResult.isBypass()) {
                nextResult.setCurrentBalance(currResult.getCurrentBalance());
                nextResult.setBalanceOfCurrentRound(currResult.getBalanceOfCurrentRound());
                continue;
            }

            // Find the previous UN_CANCELLED Lost bet(s)
            List<SingleResultSummary> uncancelledLostBets = findUncancelledLostBets(betResults, i, betOn);
            double nextAmount = getNextAmount(uncancelledLostBets, gameParameter);

            nextResult.setAmount(nextAmount);
            double calcBalance = calcAmountByBetOn(betResults.get(i + 1).getResult(), betOn, nextAmount);
            nextResult.setCurrentBalance(currResult.getCurrentBalance() + calcBalance);
            nextResult.setBalanceOfCurrentRound(currResult.getBalanceOfCurrentRound() + calcBalance);

            // Cancel LOST bets when it's applicable
            cancelLostBets(nextResult, uncancelledLostBets, gameParameter);

            toStop = betResults.get(i + 1).getShoeNo() > gameParameter.getNumberOfShoes() - gameParameter.getLastShoeOffset()
                    && nextAmount == gameParameter.getInitBetAmount();
        }
    }

    /**
     * When number of consecutive LOSTs reaches GameParameterV6.maxConsecutiveLostBets/GameConfigV6.defaultMaxConsecutiveLostBets,
     * stop betting, and restore betting on the next bet of the 1st WIN after the consecutive LOSTs
     */
    private void setByPassFlag(List<SingleBetResult> betResults, GameParameterV6 gameParameter, ResultEnum betOn) {
        int consecutiveLosses = 0;
        boolean bypassing = false;

        for (int i = 0; i < betResults.size(); i++) {
            SingleResultSummary current = betResults.get(i).getSummaryByBetOn(betOn);

            if (bypassing) {
                current.setBypass(true);
                if (current.isWon()) {
                    bypassing = false;
                }
            } else {
                if (!current.isWon()) {
                    consecutiveLosses++;
                    if (consecutiveLosses == gameParameter.getMaxConsecutiveLostBets()) {
                        if (i + 1 < betResults.size()) {
                            betResults.get(i + 1).getSummaryByBetOn(betOn).setBypass(true);
                            bypassing = true;
                            consecutiveLosses = 0; // reset for the next series of losses
                        }
                    }
                } else {
                    consecutiveLosses = 0;
                }
            }
        }
    }

    /**
     * Calculate the bet amount for the next bet:
     * @return the bet amount for the next bet
     */
    private double getNextAmount(List<SingleResultSummary> uncancelledLostBets, GameParameterV6 gameParameter) {
        if (gameParameter.getLostBetsToCancel() == 2) {
            return getNextAmountByCanceling2LostBets(uncancelledLostBets, gameParameter);
        } else if (gameParameter.getLostBetsToCancel() == 3) {
            return getNextAmountByCanceling3LostBets(uncancelledLostBets, gameParameter);
        }

        return 0.0;
    }

    /**
     * When the next bet is WON, cancel the previous UN_CANCELLED Lost Bet(s) (If exists)
     */
    private static void cancelLostBets(SingleResultSummary nextBetSumm, List<SingleResultSummary> uncancelledLostBets,
                                       GameParameterV6 gameParameter) {
        if (nextBetSumm.isWon() && !CollectionUtils.isEmpty(uncancelledLostBets)) {
            if (gameParameter.getLostBetsToCancel() == 2) {
                if (uncancelledLostBets.size() == 1) {
                    uncancelledLostBets.get(0).setCancelled(true);
                }  else {
                    uncancelledLostBets.get(0).setCancelled(true);
                    uncancelledLostBets.get(uncancelledLostBets.size() - 1).setCancelled(true);
                }
            } else if (gameParameter.getLostBetsToCancel() == 3) {
                if (uncancelledLostBets.size() <= 3) {
                    uncancelledLostBets.forEach(bet -> bet.setCancelled(true));
                } else {
                    uncancelledLostBets.get(0).setCancelled(true);
                    uncancelledLostBets.get(uncancelledLostBets.size() - 1).setCancelled(true);
                    uncancelledLostBets.get(uncancelledLostBets.size() - 2).setCancelled(true);
                }
            }
        }
    }

    /**
     * Find UN_CANCELLED Lost Bet(s)
     * @param betResults The bet result list
     * @param currIndex The current bet index
     * @return UN_CANCELLED Lost Bet(s)
     */
    private List<SingleResultSummary> findUncancelledLostBets(List<SingleBetResult> betResults, int currIndex,
                                                          ResultEnum betOn) {
        List<SingleResultSummary> uncancelledLostBets = new ArrayList<>();
        for (int i = currIndex; i >= 0; i--) {
            SingleResultSummary resultSummary = betResults.get(i).getSummaryByBetOn(betOn);
            if (!resultSummary.isWon() && !resultSummary.isCancelled() && resultSummary.getAmount() > 0) {
                uncancelledLostBets.add(0, resultSummary);
            }
        }

        return uncancelledLostBets;
    }

    /**
     * Set the first bet amount
     */
    protected SingleResultSummary setFirstBetResult(List<SingleBetResult> betResults, GameParameterV6 gameParameter,
                                                    ResultEnum betOn) {
        SingleResultSummary firstResult = betResults.get(0).getSummaryByBetOn(betOn);
        double firstAmt = gameParameter.getInitBetAmount();
        firstResult.setAmount(firstAmt);
        firstResult.setCurrentBalance(calcAmountByBetOn(betResults.get(0).getResult(), betOn, firstAmt));
        firstResult.setBalanceOfCurrentRound(firstResult.getCurrentBalance());

        return firstResult;
    }

    /**
     * Calculate the bet amount for the next bet WHEN gameParameter.getLostBetsToCancel() == 3:
     *  - If there is not uncancelled LOST bet, return the configured/passed initBetAmount
     *  - If there is ONE uncancelled LOST bet, return its bet amount + configured/passed incrementalAmount
     *  - If there is TWO uncancelled LOST bets, return sum of their bet amounts
     *  - If there is THREE or MORE uncancelled LOST bets, return sum of the first and the last 2 bets
     * @return the bet amount for the next bet
     */
    private double getNextAmountByCanceling3LostBets(List<SingleResultSummary> uncancelledLostBets,
                                                     GameParameterV6 gameParameter) {
        if (CollectionUtils.isEmpty(uncancelledLostBets)) {
            return gameParameter.getInitBetAmount();
        } else if (uncancelledLostBets.size() == 1) {
            return uncancelledLostBets.get(0).getAmount() + gameParameter.getIncrementalAmount();
        } else if (uncancelledLostBets.size() == 2) {
            return uncancelledLostBets.get(0).getAmount() + uncancelledLostBets.get(1).getAmount();
        } else {
            return uncancelledLostBets.get(0).getAmount()
                    + uncancelledLostBets.get(uncancelledLostBets.size() - 1).getAmount()
                    + uncancelledLostBets.get(uncancelledLostBets.size() - 2).getAmount();
        }
    }

    /**
     * Calculate the bet amount for the next bet WHEN gameParameter.getLostBetsToCancel() == 2:
     *  - If there is not uncancelled LOST bet, return the configured/passed initBetAmount
     *  - If there is ONE uncancelled LOST bet, return its bet amount + configured/passed incrementalAmount
     *  - If there is TWO or MORE uncancelled LOST bets, return sum of the first and the last bets
     * @return the bet amount for the next bet
     */
    private double getNextAmountByCanceling2LostBets(List<SingleResultSummary> uncancelledLostBets,
                                                     GameParameterV6 gameParameter) {
        if (CollectionUtils.isEmpty(uncancelledLostBets)) {
            return gameParameter.getInitBetAmount();
        } else if (uncancelledLostBets.size() == 1) {
            return uncancelledLostBets.get(0).getAmount() + gameParameter.getIncrementalAmount();
        } else {
            return uncancelledLostBets.get(0).getAmount()
                    + uncancelledLostBets.get(uncancelledLostBets.size() - 1).getAmount();
        }
    }
}
