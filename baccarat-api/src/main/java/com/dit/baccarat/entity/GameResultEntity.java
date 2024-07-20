package com.dit.baccarat.entity;

import com.dit.baccarat.dto.comm.GameParameter;
import com.dit.baccarat.dto.comm.SingleBetResult;
import lombok.Getter;
import lombok.Setter;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.List;

@Getter
@Setter
@Document(collection = "game_results")
public class GameResultEntity {

    @Id
    private String id;
    private List<SingleBetResult> betResults;

    private GameParameter gameParameter;

    private Double playerBalance;

    private Double bankerBalance;
}
