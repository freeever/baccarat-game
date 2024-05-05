package com.dit.baccarat.service.v2;

import com.dit.baccarat.comm.ResultEnum;
import com.dit.baccarat.dto.comm.SingleBetResult;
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
import java.util.Optional;

import static com.dit.baccarat.service.v2.ServieV2TestingData.TEST_MANUAL_1;
import static com.dit.baccarat.service.v2.ServieV2TestingData.TEST_MANUAL_1_VALUES;
import static org.junit.jupiter.api.Assertions.assertEquals;

@Slf4j
@ExtendWith(SpringExtension.class)
@SpringBootTest
public class BetCalculatorServiceV2Test extends BaseBetCalculatorTest {

    private final BetCalculatorServiceV2 betCalculator;

    @Autowired
    public BetCalculatorServiceV2Test(BetCalculatorServiceV2 betCalculator) {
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
        betCalculator.calculateByBetOn(betResults, completedResults, getGameParameter(), betOn, 0.0, Optional.empty());
        log.info("*********************** Printing Bet Results ***************************");
        ServiceTestUtil.printResultsByBetOn(completedResults, betOn);

        ServiceTestUtil.validateResultAmount(completedResults, expectedAmounts);
    }
}
