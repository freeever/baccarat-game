package com.dit.baccarat.dto.comm;

import com.fasterxml.jackson.annotation.JsonProperty;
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

    public SingleResultSummary(boolean isWon) {
        this.isWon = isWon;
    }

    private double amount;
    private double currentBalance;
    /** If the bet is not restarted per shoe, currentRoundBalance == currentBalance */
    private double balanceOfCurrentRound;
    private int winsInARow;

    @JsonProperty("isBreakPoint")
    private boolean isBreakPoint;
    private List<String> breakReasons;

    @JsonProperty("isWon")
    private boolean isWon;

    @JsonProperty("isCancelled")
    private boolean isCancelled;

    @JsonProperty("isLast")
    private boolean isLast;

    @JsonProperty("isBypass")
    private boolean isBypass;
}
