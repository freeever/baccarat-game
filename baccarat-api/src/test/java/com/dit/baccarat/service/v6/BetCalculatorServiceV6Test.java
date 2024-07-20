package com.dit.baccarat.service.v6;

import com.dit.baccarat.comm.Constants;
import com.dit.baccarat.comm.ResultEnum;
import com.dit.baccarat.dto.comm.SingleBetResult;
import com.dit.baccarat.dto.comm.v6.GameParameterV6;
import com.dit.baccarat.service.BaseBetCalculatorTest;
import com.dit.baccarat.service.ServiceTestUtil;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import java.util.List;

import static com.dit.baccarat.service.TestConstants.SHOES_PER_DAY;
import static com.dit.baccarat.service.v6.V6TestingData.TEST_MANUAL_1;
import static com.dit.baccarat.service.v6.V6TestingData.TEST_MANUAL_1_VALUES;
import static com.dit.baccarat.service.v6.V6TestingData.TEST_MANUAL_2;
import static com.dit.baccarat.service.v6.V6TestingData.TEST_MANUAL_2_MAX_3_LOSTS_VALUES;
import static com.dit.baccarat.service.v6.V6TestingData.TEST_MANUAL_2_VALUES;
import static org.junit.jupiter.api.Assertions.assertEquals;

@Slf4j
@ExtendWith(SpringExtension.class)
@SpringBootTest
public class BetCalculatorServiceV6Test extends BaseBetCalculatorTest {

    private final BetCalculatorServiceV6 betCalculator;

    @Autowired
    public BetCalculatorServiceV6Test(BetCalculatorServiceV6 betCalculator) {
        this.betCalculator = betCalculator;
    }

    @Test
    public void testManual1() {
        testResultsUponAmount(TEST_MANUAL_1, TEST_MANUAL_1_VALUES, ResultEnum.PLAYER, 10);
    }

    @Test
    public void testManual2_Max_3_Losts() {
        testResultsUponAmount(TEST_MANUAL_1, TEST_MANUAL_2_MAX_3_LOSTS_VALUES, ResultEnum.PLAYER, 3);
    }

    @Test
    public void testManual2_Losts() {
        testResultsUponAmount(TEST_MANUAL_2, TEST_MANUAL_2_VALUES, ResultEnum.PLAYER, 4);
    }

    private void testResultsUponAmount(List<ResultEnum> results, List<Double> expectedAmounts, ResultEnum betOn,
                                       int maxConsecutiveLostBets) {
        List<SingleBetResult> betResults = ServiceTestUtil.initializeBetResults(results);
        assertEquals(results.size(), betResults.size());
        assertEquals(expectedAmounts.size(), betResults.size());

        betCalculator.calculateByBetOn(betResults, getGameParameter(maxConsecutiveLostBets), betOn);
        log.info("*********************** Printing Bet Results ***************************");
        ServiceTestUtil.printResultsByBetOn(betResults, betOn);

        ServiceTestUtil.validateResultAmount(betResults, expectedAmounts);
    }


    private GameParameterV6 getGameParameter(int maxConsecutiveLostBets) {
        return GameParameterV6.builder()
                .algorithm(Constants.ALGORITHM_6)
                .restartPerShoe(false)
                .numberOfShoes(SHOES_PER_DAY)
                .initBetAmount(5)
                .incrementalAmount(1)
                .lastShoeOffset(2)
                .maxConsecutiveLostBets(maxConsecutiveLostBets)
                .lostBetsToCancel(3)
                .build();
    }

}
