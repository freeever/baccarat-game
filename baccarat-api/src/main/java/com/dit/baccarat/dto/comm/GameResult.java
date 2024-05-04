package com.dit.baccarat.dto.comm;

import com.dit.baccarat.comm.ResultEnum;
import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
public class GameResult {

//    @JsonIgnore
    List<SingleBetResult> betResults = new ArrayList<>();

    public int getTotalNumOfBets() {
        return betResults.size();
    }

    public long getPlayerNumOfBreaks() {
        return betResults.stream()
                .filter(betResult -> betResult.getSummaryByBetOn(ResultEnum.PLAYER).isBreakPoint())
                .count();
    }

    public long getBankerNumOfBreaks() {
        return betResults.stream()
                .filter(betResult -> betResult.getSummaryByBetOn(ResultEnum.BANKER).isBreakPoint())
                .count();
    }

    public double getLowestPlayerBalance() {
        return (int)betResults.stream().mapToDouble(betResult -> betResult.getBetOnPlayer().getCurrentBalance())
                .min().orElse(-1);
    }

    public double getLowestBankerBalance() {
        return (int)betResults.stream().mapToDouble(betResult -> betResult.getBetOnBanker().getCurrentBalance())
                .min().orElse(-1);
    }

    public double getHighestPlayerBalance() {
        return (int)betResults.stream().mapToDouble(betResult -> betResult.getBetOnPlayer().getCurrentBalance())
                .max().orElse(-1);
    }

    public double getHighestBankerBalance() {
        return (int)betResults.stream().mapToDouble(betResult -> betResult.getBetOnBanker().getCurrentBalance())
                .max().orElse(-1);
    }
    public int getPlayerBalance() {
        if (betResults == null || betResults.isEmpty()) {
            return 0;
        }

        return (int)betResults.get(betResults.size() - 1).getBetOnPlayer().getCurrentBalance();
    }

    public double getBankerBalance() {
        if (betResults == null || betResults.isEmpty()) {
            return 0;
        }

        return (int)betResults.get(betResults.size() - 1).getBetOnBanker().getCurrentBalance();
    }

    public long getNumberOfPlayerWins() {
        return betResults.stream().filter(result -> result.getSummaryByBetOn(ResultEnum.PLAYER).isBetWon()).count();
    }

    public long getNumberOfBankerWins() {
        return betResults.stream().filter(result -> result.getSummaryByBetOn(ResultEnum.BANKER).isBetWon()).count();
    }

}
