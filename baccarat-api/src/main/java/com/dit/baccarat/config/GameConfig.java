package com.dit.baccarat.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Getter
@Setter
@Configuration
@ConfigurationProperties(prefix = "game.baccarat")
public class GameConfig {

    private boolean restartPerShoe;

    private int decksPerShoe;
    private int shoesPerPlay;
    private int cardsToDiscard;

    private Integer[] betAmounts;
}
