package com.dit.baccarat.service;

import com.dit.baccarat.dto.ResultEnum;

import java.math.BigDecimal;
import java.math.RoundingMode;

import static com.dit.baccarat.service.BetCalculator.BET_AMOUNTS;

public abstract class BaseBetCalculator {

    protected double calcAmountByBetOn(ResultEnum result, ResultEnum betOn, double amount) {
        if (!result.equals(betOn)) {
            return -amount;
        } else if (ResultEnum.BANKER.equals(betOn)) {
            return amount * 0.95;
        }

        return roundUp(amount, 0);
    }

    protected double roundUp(double value, int places) {
        if (places < 0) {
            throw new IllegalArgumentException();
        }

        BigDecimal bd = BigDecimal.valueOf(value);
        bd = bd.setScale(places, RoundingMode.HALF_UP);
        return bd.doubleValue();
    }

    /**
     * Given the target amount, find the same amount in BET_AMOUNTS,
     *      if offset == 0, return theAmount
     *      if its index is i, return BET_AMOUNTS[i + offset] if exists.
     *      if it goes beyond the last amount in BET_AMOUNTS, return the last amount BET_AMOUNTS[BET_AMOUNTS.length - 1].
     * @param theAmount The amount that we do the search based on
     * @param offset The forwards offset upon the index of theAmount in BET_AMOUNTS, which is used to find the target amount
     */
    protected double findNextAmountByOffset(double theAmount, int offset) {
        if (offset == 0) {
            return theAmount;
        }

        for (int i = 0; i < BET_AMOUNTS.length - 1; i++) {
            if (BET_AMOUNTS[i] == theAmount) {
                if (i + offset < BET_AMOUNTS.length) {
                    return BET_AMOUNTS[i + offset];
                }

            }
        }
        return BET_AMOUNTS[BET_AMOUNTS.length - 1];  // Default to last if not found
    }

    /**
     * Given the target amount, find the same amount in BET_AMOUNTS,
     *      if its index is i, return BET_AMOUNTS[i - offset] if exists.
     *      if it goes beyond the first amount in BET_AMOUNTS, return the first amount BET_AMOUNTS[0].
     * @param theAmount The amount that we do the search based on
     * @param offset The forwards offset upon the index of theAmount in BET_AMOUNTS, which is used to find the target amount
     */
    protected static double findPreviousAmountByOffset(double theAmount, int offset) {
        if (offset == 0) {
            return theAmount;
        }

        for (int i = 0; i < BET_AMOUNTS.length; i++) {
            if (BET_AMOUNTS[i] == theAmount) {
                if (i - offset >= 0) {
                    return BET_AMOUNTS[i - offset];
                }
                break;
            }
        }
        return BET_AMOUNTS[0];  // Default to first if not found
    }


}
