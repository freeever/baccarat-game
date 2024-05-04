package com.dit.baccarat.dto.comm.v3;

import com.dit.baccarat.dto.comm.GameParameter;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
public class GameParameterV3 extends GameParameter {
    private int winsToIncrease;
    private int loosesToStopIncrease;
    private int winLoosePairsTOBreak;

    private double winBalanceToBreak;
    private double looseBalanceToBreak;
}
