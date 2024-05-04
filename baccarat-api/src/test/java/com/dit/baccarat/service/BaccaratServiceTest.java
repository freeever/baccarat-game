package com.dit.baccarat.service;

import com.dit.baccarat.dto.GameParameter;
import com.dit.baccarat.dto.GameResult;
import com.dit.baccarat.dto.ResultEnum;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import static com.dit.baccarat.service.TestConstants.DAYS_PER_MONTH;
import static com.dit.baccarat.service.TestConstants.MONTHS_PER_YEAR;
import static com.dit.baccarat.service.TestConstants.SHOES_PER_DAY;
import static com.dit.baccarat.service.TestConstants.YEARS_TO_PLAY;

@Slf4j
@ExtendWith(SpringExtension.class)
@SpringBootTest
public class BaccaratServiceTest {

    private final BaccaratService baccaratService;

    @Autowired
    public BaccaratServiceTest(BaccaratService baccaratService) {
        this.baccaratService = baccaratService;
    }

    /**
     * Simulate real world game
     */
    @Test
    public void testPlay_Simulate() {

        testPlay_byBeTon(ResultEnum.PLAYER);

        testPlay_byBeTon(ResultEnum.BANKER);
    }

    private void testPlay_byBeTon(ResultEnum betOn) {

        log.info("================== {} ==================\n", betOn);

        double maxTotalBalance = 0;
        double minTotalBalance = 0;

        for (int i = 0; i < 2; i++) {
            double totalBalance = 0;

            for (int year = 0; year < YEARS_TO_PLAY; year++) {

                double yearlyBalance = 0;

                for(int month = 0; month < MONTHS_PER_YEAR; month++) {

                    yearlyBalance = runMonthlyBet(yearlyBalance, betOn);  // ************************
                }

//                log.info("Year {} ========= balance {}", year, yearlyBalance);

                totalBalance += yearlyBalance;
            }

            if (maxTotalBalance == 0 || maxTotalBalance < totalBalance) {
                maxTotalBalance = totalBalance;
            }

            if (minTotalBalance == 0 || minTotalBalance > totalBalance) {
                minTotalBalance = totalBalance;
            }

//            log.info("************************************* Final Balance **************************************");
            log.info("{} - {} years. Total Balance ********** {}", i, YEARS_TO_PLAY, totalBalance);

        }

        log.info("Max Balacne: {} ====== Min Balance: {}", maxTotalBalance, minTotalBalance);
    }

    private double runMonthlyBet(double yearlyBalance, ResultEnum betOn) {
        int monthlyWinTimes = 0;
        int monthlyLostTimes = 0;
        double monthlyBalance = 0;



        for (int day = 0; day < DAYS_PER_MONTH; day++) {

            GameResult gameResult = baccaratService.play(getGameParameter());
            double balance = betOn.equals(ResultEnum.PLAYER) ? gameResult.getPlayerBalance() : gameResult.getBankerBalance();
            if (balance > 0) {
                ++monthlyWinTimes;
            } else if (balance < 0) {
                ++monthlyLostTimes;
            }

            monthlyBalance += balance;
        }

        double winOdds = ((double)monthlyWinTimes) / (monthlyWinTimes + monthlyLostTimes) * 100;
        winOdds = Math.round(winOdds * 100.0) / 100.0;
//                    log.info("Year {} - Month {} - Wins: {}% ========= balance {}", year, month, winOdds, monthlyBalance);

        yearlyBalance += monthlyBalance;
        return yearlyBalance;
    }

    private GameParameter getGameParameter() {
        return GameParameter.builder()
                .numberOfShoes(SHOES_PER_DAY)
                .winsToIncrease(2)
                .lostsToStopIncrease(2)
                .winBalanceToBreak(50)
                .lostsToStopIncrease(-100)
                .winLostPairsTOBreak(10)
                .build();
    }

    @Test
    public void testPlay_Extream() {
    }

}
