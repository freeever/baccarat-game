package com.dit.baccarat.service;

import com.dit.baccarat.dto.ResultEnum;

import java.math.BigDecimal;
import java.math.RoundingMode;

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
}
