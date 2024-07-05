package com.dit.baccarat.config;


import lombok.Getter;
import lombok.Setter;
import org.springframework.context.annotation.Configuration;

@Getter
@Setter
@Configuration
public class GameConfigV4 extends GameConfig {

    private GameConfigV4.NestedV4Config v4;

    @Getter
    @Setter
    public static class NestedV4Config {
        /** The default number of previous nu-cancelled lost bets amounts that are summed as the next amount */
        private double defaultNumLostAmountsForNextAmount;

        /** The default number consequence looses after which to stop increasing bet amount */
        private int defaultLoosesToStopIncrease;

        /** The default amount to break */
        private double defaultBetAmountToBreak;

        /** The default next bet amount when there is not enough loot bets to cancel */
        private double defaultNextAmountWhenNotEnoughLooseToCancel;

        /** The default amount of profit from where to stop on next loose */
        private double defaultProfitToStopCurrentShoe;

        /** The default amount of lost from where to stop on next loose */
        private double defaultLooseToStopCurrentShoe;
    }
}
