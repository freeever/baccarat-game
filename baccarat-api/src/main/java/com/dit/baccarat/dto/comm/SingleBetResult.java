package com.dit.baccarat.dto.comm;

import com.dit.baccarat.comm.ResultEnum;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@Builder
public class SingleBetResult {

    private int index;
    private int shoeNo;
    private List<Card> playerHand;
    private List<Card> bankerHand;
    private int playerScore;
    private int bankerScore;
    private ResultEnum result;

    private SingleResultSummary betOnPlayer;
    private SingleResultSummary betOnBanker;

    public SingleResultSummary getSummaryByBetOn(ResultEnum betOn) {
        return betOn.equals(ResultEnum.PLAYER) ? betOnPlayer : betOnBanker;
    }
}
