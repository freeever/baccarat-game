package com.dit.baccarat.service;

import com.dit.baccarat.sandbox.BaccaratStatistic;
import com.dit.baccarat.sandbox.ProofOfConceptService;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

@Slf4j
@ExtendWith(SpringExtension.class)
@SpringBootTest
public class ProofOfConceptServiceTest {

    private ProofOfConceptService pocService;

    @Autowired
    public ProofOfConceptServiceTest(ProofOfConceptService pocService) {
        this.pocService = pocService;
    }

    @Test
    public void testSummarizeBaccaratBets() {

        BaccaratStatistic result = pocService.summarizeBaccaratBets(1000);

        long totalBets = result.getTotalPlayerWins() + result.getTotalBankerWins();
        assertEquals(totalBets, result.sumPlays());

        log.info("total bets: " + totalBets);
        log.info("Player wins: " + result.getTotalPlayerWins());
        log.info("Banker wins: " + result.getTotalBankerWins());

        log.info("****************** Player *******************");
        int totalPlayerOf3 = 0;
        for (Map.Entry<Integer, Integer> entry : result.getPlayerSummary().entrySet()) {
            if (entry.getKey() >= 3) {
                totalPlayerOf3 += entry.getValue() * (entry.getKey() / 3);
            }
            log.info("{} ======> {}", entry.getKey(), entry.getValue() );
        }
        log.info("3 ======> {}", totalPlayerOf3);

        log.info("****************** Banker *******************");
        int totalBankerOf3 = 0;
        for (Map.Entry<Integer, Integer> entry : result.getBankerSummary().entrySet()) {
            if (entry.getKey() >= 3) {
                totalBankerOf3 += entry.getValue() * (entry.getKey() / 3);
            }
            log.info("{} ======> {}", entry.getKey(), entry.getValue() );
        }
        log.info("3 ======> {}", totalBankerOf3);

    }
}
