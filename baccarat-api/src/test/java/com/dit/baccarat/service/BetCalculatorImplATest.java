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

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

import static com.dit.baccarat.service.ImplATestHelper.TEST_ACTUAL_INDEX;
import static com.dit.baccarat.service.ImplATestHelper.TEST_CONSEQUENT_WINS;
import static com.dit.baccarat.service.ImplATestHelper.TEST_CONSEQUENT_WINS_01_GROUP;
import static com.dit.baccarat.service.ImplATestHelper.TEST_CONSEQUENT_WINS_01_GROUP_VALUES;
import static com.dit.baccarat.service.ImplATestHelper.TEST_CONSEQUENT_WINS_AT_BEGINNING;
import static com.dit.baccarat.service.ImplATestHelper.TEST_CONSEQUENT_WINS_AT_BEGINNING_VALUES;
import static com.dit.baccarat.service.ImplATestHelper.TEST_CONSEQUENT_WINS_VALUES;
import static com.dit.baccarat.service.ImplATestHelper.TEST_WINNERS_1;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

@Slf4j
@ExtendWith(SpringExtension.class)
@SpringBootTest
public class BetCalculatorImplATest {

    private final BetCalculator betCalculator;

    @Autowired
    public BetCalculatorImplATest(BetCalculator betCalculator) {
        this.betCalculator = betCalculator;
    }

    @Test
    public void testSummarizeResult() {
        List<SingleBetResult> betResults = initializeBetResults(TEST_WINNERS_1);

        betCalculator.calculateResult(betResults);

        log.info("*********************** Printing Bet Results ***************************");
        ServiceTestHelper.printResultsByBetOn(betResults, ResultEnum.PLAYER);
    }

    /**
     *  1, 0, 1, 0
     *     0, 1, 0
     *     0
     */
    @Test
    public void testIsActualIndex_No_BreakPoint() {
        ResultEnum betOn = ResultEnum.PLAYER;
        List<SingleBetResult> results = initializeBetResults(TEST_CONSEQUENT_WINS);
        assertTrue(betCalculator.isActualIndex(3, 3, results, betOn));
        assertTrue(betCalculator.isActualIndex(4, 4, results, betOn));
        assertFalse(betCalculator.isActualIndex(3, 4, results, betOn));
        assertFalse(betCalculator.isActualIndex(4, 3, results, betOn));
    }

    /**
     *  results[3] and results[4] are break points
     *  1, 0, 1, 0
     *     0, 1, 0
     *     0
     */
    @Test
    public void testIsActualIndex_With_BreakPoint() {
        ResultEnum betOn = ResultEnum.PLAYER;
        List<SingleBetResult> results = buildBetResultsForActualIndexWithBreakPoint(betOn);

        assertTrue(betCalculator.isActualIndex(0, 0, results, betOn));
        assertTrue(betCalculator.isActualIndex(1, 1, results, betOn));
        assertTrue(betCalculator.isActualIndex(2, 2, results, betOn));
        assertTrue(betCalculator.isActualIndex(6, 1, results, betOn));
        assertTrue(betCalculator.isActualIndex(7, 2, results, betOn));
        assertTrue(betCalculator.isActualIndex(5, 0, results, betOn));

        assertFalse(betCalculator.isActualIndex(3, 0, results, betOn));
        assertFalse(betCalculator.isActualIndex(4, 0, results, betOn));
        assertFalse(betCalculator.isActualIndex(3, 3, results, betOn));
        assertFalse(betCalculator.isActualIndex(6, 2, results, betOn));
    }

    /**
     * Testing consequent 3 or more WINs, which DOES NOT go back BEYOND the 1st bet.
     */
    @Test
    public void testGetNextBetAmountForConsequentWins() {
        testResultsUponAmount(TEST_CONSEQUENT_WINS, TEST_CONSEQUENT_WINS_VALUES, ResultEnum.PLAYER);
    }

    @Test
    public void testGetNextBetAmountForConsequentWins_AtBeginning() {
        testResultsUponAmount(TEST_CONSEQUENT_WINS_AT_BEGINNING, TEST_CONSEQUENT_WINS_AT_BEGINNING_VALUES, ResultEnum.PLAYER);
    }

    @Test
    public void testConsequentWinsFollowed01Group() {
        testResultsUponAmount(TEST_CONSEQUENT_WINS_01_GROUP, TEST_CONSEQUENT_WINS_01_GROUP_VALUES, ResultEnum.PLAYER);
    }

    private void testResultsUponAmount(List<ResultEnum> results, List<Integer> expectedAmounts, ResultEnum betOn) {
        List<SingleBetResult> betResults = initializeBetResults(results);
        assertEquals(results.size(), betResults.size());
        assertEquals(expectedAmounts.size(), betResults.size());

        betCalculator.calculateByBetOn(betResults, null, betOn, Optional.of(0), Optional.of(0.0));
        log.info("*********************** Printing Bet Results ***************************");
        ServiceTestHelper.printResultsByBetOn(betResults, betOn);

        ServiceTestHelper.validateResultAmount(betResults, expectedAmounts);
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

    private List<SingleBetResult> buildBetResultsForActualIndexWithBreakPoint(ResultEnum betOn) {
        List<SingleBetResult> results = initializeBetResults(TEST_ACTUAL_INDEX);
        results.get(3).getSummaryByBetOn(betOn).setBreakPoint(true);
        results.get(4).getSummaryByBetOn(betOn).setBreakPoint(true);

        return results;
    }

}
