package com.dit.baccarat.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.context.annotation.Configuration;

@Getter
@Setter
@Configuration
public class GameConfigV6 extends GameConfig {

    private GameConfigV6.NestedV6Config v6;

    @Getter
    @Setter
    public static class NestedV6Config {

        /** The default initial (first) bet amount.
         *  Can be replaced by parameter passed from UI
         */
        private double defaultInitBetAmount;

        /** The default incremental amount used to calculate the next bet amount
         *  when there are NOT 2 UN-CANCELLED LOST bet amounts used to calculate the next bet amount.
         *  Can be replaced by parameter passed from UI
         *
         *  Examples:
         *    Scenario 1: When there is not UN-CANCELLED LOST bet amount
         *                Next amount = (default)initBetAmount + (default)incrementalAmount
         *    Scenario 2: When there is only one UN-CANCELLED LOST bet amount
         *                Next amount = the UN-CANCELLED LOST bet amount + (default)incrementalAmount
         */
        private double defaultIncrementalAmount;

        /** The default # of the last shoe offset. E.g. if there are totally 10 shoes, and "lastShoeOffset" = 2, then,
         *  starting from shoe #9, once bet amount = "initBetAmount", stop the game
         */
        private int defaultLastShoeOffset;

        /** The default max number of consecutive lost bets */
        private int defaultMaxConsecutiveLostBets;

        /** The default number of lost bets to cancel */
        private int defaultLostBetsToCancel;
    }
}
