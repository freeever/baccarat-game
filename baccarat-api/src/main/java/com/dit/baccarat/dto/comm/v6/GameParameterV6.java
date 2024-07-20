package com.dit.baccarat.dto.comm.v6;

import com.dit.baccarat.dto.comm.GameParameter;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
public class GameParameterV6 extends GameParameter {

    /** The initial (first) bet amount */
    private double initBetAmount;

    /**
     * The default incremental amount used to calculate the next bet amount
     * when there are NOT 2 UN-CANCELLED LOST bet amounts used to calculate the next bet amount.
     */
    private double incrementalAmount;

    /** The # of the last shoe offset. E.g. if there are totally 10 shoes, and "lastShoeOffset" = 2, then, starting
     *  from shoe #9, once bet amount = "initBetAmount", stop the game
     */
    private int lastShoeOffset;

    /** The max number of consecutive lost bets */
    private int maxConsecutiveLostBets;

    /** The number of lost bets to cancel */
    private int lostBetsToCancel;
}
