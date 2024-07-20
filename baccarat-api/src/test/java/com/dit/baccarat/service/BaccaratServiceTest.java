package com.dit.baccarat.service;

import com.dit.baccarat.comm.Constants;
import com.dit.baccarat.comm.ResultEnum;
import com.dit.baccarat.dto.comm.GameParameter;
import com.dit.baccarat.dto.comm.GameResult;
import com.dit.baccarat.dto.comm.v3.GameParameterV3;
import com.dit.baccarat.dto.comm.v4.GameParameterV4;
import com.dit.baccarat.dto.comm.v6.GameParameterV6;
import com.dit.baccarat.entity.GameResultEntity;
import com.dit.baccarat.service.v1.BaccaratServiceV1;
import com.dit.baccarat.service.v2.BaccaratServiceV2;
import com.dit.baccarat.service.v3.BaccaratServiceV3;
import com.dit.baccarat.service.v4.BaccaratServiceV4;
import com.dit.baccarat.service.v5.BaccaratServiceV5;
import com.dit.baccarat.service.v6.BaccaratServiceV6;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import java.util.ArrayList;
import java.util.List;

import static com.dit.baccarat.service.TestConstants.DAYS_PER_MONTH;
import static com.dit.baccarat.service.TestConstants.MONTHS_PER_YEAR;
import static com.dit.baccarat.service.TestConstants.SHOES_PER_DAY;
import static com.dit.baccarat.service.TestConstants.YEARS_TO_PLAY;

@Slf4j
@TestPropertySource(properties = {
        "test.version=V6"
})
@ExtendWith(SpringExtension.class)
@SpringBootTest
public class BaccaratServiceTest {

    private final BaccaratServiceV1 baccaratServiceV1;
    private final BaccaratServiceV2 baccaratServiceV2;
    private final BaccaratServiceV3 baccaratServiceV3;
    private final BaccaratServiceV4 baccaratServiceV4;
    private final BaccaratServiceV5 baccaratServiceV5;
    private final BaccaratServiceV6 baccaratServiceV6;

    private final GameResultService gameResultService;

    @Value("${test.version}")
    private String testVersion;

    @Autowired
    public BaccaratServiceTest(BaccaratServiceV1 baccaratServiceV1,
                               BaccaratServiceV2 baccaratServiceV2,
                               BaccaratServiceV3 baccaratServiceV3,
                               BaccaratServiceV4 baccaratServiceV4,
                               BaccaratServiceV5 baccaratServiceV5,
                               BaccaratServiceV6 baccaratServiceV6,
                               GameResultService gameResultService) {
        this.baccaratServiceV1 = baccaratServiceV1;
        this.baccaratServiceV2 = baccaratServiceV2;
        this.baccaratServiceV3 = baccaratServiceV3;
        this.baccaratServiceV4 = baccaratServiceV4;
        this.baccaratServiceV5 = baccaratServiceV5;
        this.baccaratServiceV6 = baccaratServiceV6;

        this.gameResultService = gameResultService;
    }

    /**
     * Simulate real world game
     */
    @Test
    public void testPlay_Simulate() {

        testPlay_byBeTon(ResultEnum.PLAYER);

//        testPlay_byBeTon(ResultEnum.BANKER);
    }

    private void testPlay_byBeTon(ResultEnum betOn) {

        log.info("================== {} ==================\n", betOn);

        double maxTotalBalance = 0;
        double minTotalBalance = 0;

        for (int i = 0; i < 10 ; i++) {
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
        double monthlyBalance = 0;
        List<Double> lowestBalance = new ArrayList<>();
        for (int day = 0; day < DAYS_PER_MONTH; day++) {

            List<GameResult> gameResults = getBaccaratService().play(getGameParameter());
            for (GameResult gameResult : gameResults) {
                if (gameResult.getLowestPlayerBalance() < -10000) {
                    lowestBalance.add(gameResult.getLowestPlayerBalance());
                }
                double balance = betOn.equals(ResultEnum.PLAYER) ? gameResult.getPlayerBalance() : gameResult.getBankerBalance();
                if (balance < -0) {
                    log.info("Lost amount ======== ((((((((({})))))))))))", balance);
//                    this.saveGameResult(gameResult);
                }
//                if (balance > 1000) {
//                    log.info("Won amount ======== *************{}*************", balance);
//                }
                monthlyBalance += balance;
            }
        }

//        lowestBalance.stream().forEach(bal -> log.info("Lowest balance ======================== {}", bal));

//        log.info("Monthly balance ========= {}", monthlyBalance);
        yearlyBalance += monthlyBalance;
//        log.info("Yearly balance ========= {}", yearlyBalance);
        return yearlyBalance;
    }

    private void saveGameResult(GameResult gameResult) {
        GameResultEntity entity = new GameResultEntity();
        entity.setBetResults(gameResult.getBetResults());
        entity.setGameParameter(gameResult.getGameParameter());
        entity.setPlayerBalance(gameResult.getPlayerBalance());
        entity.setBankerBalance(gameResult.getBankerBalance());

        gameResultService.saveGameResult(entity);
    }

    private GameParameter getGameParameter() {
        if (this.testVersion.equals("V1")) {
            return GameParameter.builder().algorithm(Constants.ALGORITHM_1).numberOfShoes(SHOES_PER_DAY).build();
        } else if (this.testVersion.equals("V3")) {
            return GameParameter.builder().algorithm(Constants.ALGORITHM_3).numberOfShoes(SHOES_PER_DAY).build();
        } else if (this.testVersion.equals("V5")) {
            return GameParameter.builder().algorithm(Constants.ALGORITHM_5).numberOfShoes(SHOES_PER_DAY).build();
        } else if (this.testVersion.equals("V3")) {
            return GameParameterV3.builder()
                    .algorithm(Constants.ALGORITHM_3)
                    .numberOfShoes(SHOES_PER_DAY)
                    .winsToIncrease(2)
                    .loosesToStopIncrease(2)
                    .winBalanceToBreak(50)
                    .looseBalanceToBreak(-150)
                    .winLoosePairsTOBreak(10)
                    .build();
        } else if (this.testVersion.equals("V4")) {
            return GameParameterV4.builder()
                    .algorithm(Constants.ALGORITHM_4)
                    .restartPerShoe(true)
                    .numberOfShoes(SHOES_PER_DAY)
                    .loosesToStopIncrease(3)
                    .numLostAmountForNextAmount(2)
                    .betAmountToBreak(1000)
                    .amountWhenNotEnoughLooseToCancel(20)
                    .profitToStopCurrentShoe(100)  // 每shoe牌赢的金额
                    .loosesToStopIncrease(-500)    // 每shoe牌输的最大金额
                    .build();
        } else if (this.testVersion.equals("V6")) {
            return GameParameterV6.builder()
                    .algorithm(Constants.ALGORITHM_6)
                    .restartPerShoe(false)
                    .numberOfShoes(SHOES_PER_DAY)
                    .initBetAmount(5)
                    .incrementalAmount(1)
                    .lastShoeOffset(2)
                    .maxConsecutiveLostBets(4)
                    .lostBetsToCancel(3)
                    .build();
        }

        return null;
    }

    private BaseBaccaratService getBaccaratService() {
        if (this.testVersion.equals("V1")) {
            return this.baccaratServiceV1;
        }

        if (this.testVersion.equals("V2")) {
            return this.baccaratServiceV2;
        }

        if (this.testVersion.equals("V3")) {
            return this.baccaratServiceV3;
        }

        if (this.testVersion.equals("V4")) {
            return this.baccaratServiceV4;
        }

        if (this.testVersion.equals("V5")) {
            return this.baccaratServiceV5;
        }

        if (this.testVersion.equals("V6")) {
            return this.baccaratServiceV6;
        }

        return null;
    }
}
