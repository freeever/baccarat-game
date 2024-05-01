package com.dit.baccarat.service;

import com.dit.baccarat.dto.ResultEnum;
import com.dit.baccarat.dto.SingleBetResult;
import com.dit.baccarat.dto.SingleResultSummary;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

import static com.dit.baccarat.service.ImplBTestHelper.TEST_MANUAL_1;
import static com.dit.baccarat.service.ImplBTestHelper.TEST_MANUAL_1_VALUES;
import static org.junit.jupiter.api.Assertions.assertEquals;

@Slf4j
@ExtendWith(SpringExtension.class)
@SpringBootTest
public class BetCalculatorImplBTest {

    private final BetCalculator betCalculator;

    @Autowired
    public BetCalculatorImplBTest(BetCalculator betCalculator) {
        this.betCalculator = betCalculator;
    }

    @Test
    public void testManual1() {
        testResultsUponAmount(TEST_MANUAL_1, TEST_MANUAL_1_VALUES, ResultEnum.PLAYER);
    }

    private void testResultsUponAmount(List<ResultEnum> results, List<Integer> expectedAmounts, ResultEnum betOn) {
        List<SingleBetResult> betResults = initializeBetResults(results);
        assertEquals(results.size(), betResults.size());
        assertEquals(expectedAmounts.size(), betResults.size());

        List<SingleBetResult> completedResults = new ArrayList<>();
        betCalculator.calculateByBetOn(betResults, completedResults, betOn, Optional.empty(), Optional.empty());
        log.info("*********************** Printing Bet Results ***************************");
        ServiceTestHelper.printResultsByBetOn(completedResults, betOn);

        ServiceTestHelper.validateResultAmount(completedResults, expectedAmounts);
    }

    private List<SingleBetResult> initializeBetResults(List<ResultEnum> resultEnums) {
        return IntStream.range(0, resultEnums.size())
                .mapToObj(index -> SingleBetResult.builder()
                        .index(index + 1)
                        .result(resultEnums.get(index))
                        .betOnPlayer(new SingleResultSummary())
                        .betOnBanker(new SingleResultSummary())
                        .build())
                .collect(Collectors.toList());
    }

}
