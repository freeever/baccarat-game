package com.dit.baccarat.dto;

import com.fasterxml.jackson.annotation.JsonIgnore;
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

    public int getWorstPlayerBalance() {
        return betResults.stream().mapToInt(betResult -> betResult.getBetOnPlayer().getCurrentBalance())
                .min().orElse(-1);
    }

    public int getWorstBankerBalance() {
        return betResults.stream().mapToInt(betResult -> betResult.getBetOnBanker().getCurrentBalance())
                .min().orElse(-1);
    }

    public int getPlayerBalance() {
        if (betResults == null || betResults.isEmpty()) {
            return 0;
        }

        return betResults.get(betResults.size() - 1).getBetOnPlayer().getCurrentBalance();
    }

    public int getBankerBalance() {
        if (betResults == null || betResults.isEmpty()) {
            return 0;
        }

        return betResults.get(betResults.size() - 1).getBetOnBanker().getCurrentBalance();
    }

}
