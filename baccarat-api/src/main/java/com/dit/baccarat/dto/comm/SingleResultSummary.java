package com.dit.baccarat.dto.comm;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class SingleResultSummary {

    public SingleResultSummary(boolean betWon) {
        this.betWon = betWon;
    }

    private boolean betWon;
    private double amount;
    private double currentBalance;
    private int winsInARow;

    private boolean isBreakPoint;
    private List<String> breakReasons;
}
