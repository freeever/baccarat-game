package com.dit.baccarat.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class SingleResultSummary {
    private boolean betWon;
    private int amount;
    private double currentBalance;
    private int winsInARow;

    private boolean isBreakPoint;
}
