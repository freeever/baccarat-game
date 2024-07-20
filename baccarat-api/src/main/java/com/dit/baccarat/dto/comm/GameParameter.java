package com.dit.baccarat.dto.comm;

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
public class GameParameter {
    private String algorithm;
    private Boolean restartPerShoe;
    private int numberOfShoes;
}
