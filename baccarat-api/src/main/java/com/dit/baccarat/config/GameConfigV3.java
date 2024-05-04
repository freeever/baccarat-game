package com.dit.baccarat.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Getter
@Setter
@Configuration
public class GameConfigV3 extends GameConfig {

    private NestedV3Config v3;

    @Getter
    @Setter
    public static class NestedV3Config {
        private int defaultWinsToIncrease;
        private int defaultLoosesToStopIncrease;

        private int defaultWinLoosePairsToBreak;
        private double defaultWinBalanceToBreak;
        private double defaultLooseBalanceToBreak;
    }
}
