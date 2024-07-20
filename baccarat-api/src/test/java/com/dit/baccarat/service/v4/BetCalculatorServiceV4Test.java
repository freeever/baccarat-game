package com.dit.baccarat.service.v4;

import com.dit.baccarat.comm.Constants;
import com.dit.baccarat.comm.ResultEnum;
import com.dit.baccarat.dto.comm.SingleBetResult;
import com.dit.baccarat.dto.comm.v4.GameParameterV4;
import com.dit.baccarat.service.BaseBetCalculatorTest;
import com.dit.baccarat.service.ServiceTestUtil;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import java.util.ArrayList;
import java.util.List;

import static com.dit.baccarat.service.TestConstants.SHOES_PER_DAY;
import static com.dit.baccarat.service.v4.V4TestingData.TEST_MANUAL_1;
import static com.dit.baccarat.service.v4.V4TestingData.TEST_MANUAL_1_VALUES;
import static org.junit.jupiter.api.Assertions.assertEquals;

@Slf4j
@ExtendWith(SpringExtension.class)
@SpringBootTest
public class BetCalculatorServiceV4Test extends BaseBetCalculatorTest {

    private final BetCalculatorServiceV4 betCalculator;

    @Autowired
    public BetCalculatorServiceV4Test(BetCalculatorServiceV4 betCalculator) {
        this.betCalculator = betCalculator;
    }

    @Test
    public void testManual1() {
        testResultsUponAmount(TEST_MANUAL_1, TEST_MANUAL_1_VALUES, ResultEnum.PLAYER);
    }

    private void testResultsUponAmount(List<ResultEnum> results, List<Double> expectedAmounts, ResultEnum betOn) {
        List<SingleBetResult> betResults = ServiceTestUtil.initializeBetResults(results);
        assertEquals(results.size(), betResults.size());
        assertEquals(expectedAmounts.size(), betResults.size());

        List<SingleBetResult> completedResults = new ArrayList<>();
        betCalculator.calculateByBetOn(betResults, completedResults, getGameParameter(), betOn, 0, 0);
        log.info("*********************** Printing Bet Results ***************************");
        ServiceTestUtil.printResultsByBetOn(completedResults, betOn);

        ServiceTestUtil.validateResultAmount(completedResults, expectedAmounts);
    }


    private GameParameterV4 getGameParameter() {
        return GameParameterV4.builder()
                .algorithm(Constants.ALGORITHM_4)
                .restartPerShoe(false)
                .numberOfShoes(SHOES_PER_DAY)
                .loosesToStopIncrease(3)
                .numLostAmountForNextAmount(2)
                .betAmountToBreak(1000)
                .amountWhenNotEnoughLooseToCancel(20)
                .profitToStopCurrentShoe(0.0)
                .looseToStopCurrentShoe(0.0)
                .build();
    }

}
