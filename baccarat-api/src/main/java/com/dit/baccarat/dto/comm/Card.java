package com.dit.baccarat.dto.comm;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class Card {
    private String suit;
    private String rank;
}
