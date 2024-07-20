package com.dit.baccarat.dto.comm;

import com.dit.baccarat.comm.ResultEnum;
import lombok.Getter;
import lombok.Setter;
import org.springframework.util.CollectionUtils;

import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
public class GameResult {

//    @JsonIgnore
    List<SingleBetResult> betResults = new ArrayList<>();

    GameParameter gameParameter;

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

    // Get the last player balance whose player bet amount is greater than ZERO
    public double getPlayerBalance() {
        if (!CollectionUtils.isEmpty(betResults)) {
            for (int i = betResults.size() - 1; i >= 0; i--) {
                SingleBetResult betResult = betResults.get(i);
                if (betResult.getBetOnPlayer().getAmount() > 0) {
                    return betResult.getBetOnPlayer().getCurrentBalance();
                }
            }
        }

        return 0;
    }

    public double getBankerBalance() {
        if (!CollectionUtils.isEmpty(betResults)) {
            for (int i = betResults.size() - 1; i >= 0; i--) {
                SingleBetResult betResult = betResults.get(i);
                if (betResult.getBetOnBanker().getAmount() > 0) {
                    return betResult.getBetOnBanker().getCurrentBalance();
                }
            }
        }

        return 0;
    }

    public long getNumberOfPlayerWins() {
        return betResults.stream().filter(result -> result.getSummaryByBetOn(ResultEnum.PLAYER).isWon()).count();
    }

    public long getNumberOfBankerWins() {
        return betResults.stream().filter(result -> result.getSummaryByBetOn(ResultEnum.BANKER).isWon()).count();
    }

}
