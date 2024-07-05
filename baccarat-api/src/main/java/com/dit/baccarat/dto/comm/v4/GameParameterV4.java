package com.dit.baccarat.dto.comm.v4;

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
public class GameParameterV4 extends GameParameter {

    /** The number of previous un-cancelled lost bets amounts that are summed as the next amount */
    private double numLostAmountForNextAmount;

    /** The number consequence looses after which to stop increasing bet amount */
    private int loosesToStopIncrease;

    /** The amount to break */
    private double betAmountToBreak;

    /** The next bet amount when there is not enough loot bets to cancel */
    private double amountWhenNotEnoughLooseToCancel;

    /** The amount of profit from where to stop on next loose */
    private double profitToStopCurrentShoe;

    /** The amount of loose from where to stop on next loose */
    private double looseToStopCurrentShoe;
}
