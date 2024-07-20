package com.dit.baccarat.service.v1;

import com.dit.baccarat.comm.Constants;
import com.dit.baccarat.comm.ResultEnum;
import com.dit.baccarat.dto.comm.GameParameter;
import com.dit.baccarat.dto.comm.GameResult;
import com.dit.baccarat.dto.comm.SingleBetResult;
import com.dit.baccarat.service.BaseBetCalculatorTest;
import com.dit.baccarat.service.ServiceTestUtil;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import java.util.List;

import static com.dit.baccarat.service.ServiceTestUtil.initializeBetResults;
import static com.dit.baccarat.service.TestConstants.SHOES_PER_DAY;
import static com.dit.baccarat.service.v1.V1TestingData.TEST_ACTUAL_INDEX;
import static com.dit.baccarat.service.v1.V1TestingData.TEST_CONSEQUENT_WINS;
import static com.dit.baccarat.service.v1.V1TestingData.TEST_CONSEQUENT_WINS_01_GROUP;
import static com.dit.baccarat.service.v1.V1TestingData.TEST_CONSEQUENT_WINS_01_GROUP_VALUES;
import static com.dit.baccarat.service.v1.V1TestingData.TEST_CONSEQUENT_WINS_AT_BEGINNING;
import static com.dit.baccarat.service.v1.V1TestingData.TEST_CONSEQUENT_WINS_AT_BEGINNING_VALUES;
import static com.dit.baccarat.service.v1.V1TestingData.TEST_CONSEQUENT_WINS_VALUES;
import static com.dit.baccarat.service.v1.V1TestingData.TEST_WINNERS_1;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

@Slf4j
@ExtendWith(SpringExtension.class)
@SpringBootTest
public class BetCalculatorServiceV1Test extends BaseBetCalculatorTest {

    private final BetCalculatorServiceV1 betCalculator;

    @Autowired
    public BetCalculatorServiceV1Test(BetCalculatorServiceV1 betCalculator) {
        this.betCalculator = betCalculator;
    }

    @Test
    public void testSummarizeResult() {
        List<SingleBetResult> betResults = initializeBetResults(TEST_WINNERS_1);

        betCalculator.calculateResult(betResults, getGameParameter(), new GameResult());

        log.info("*********************** Printing Bet Results ***************************");
        ServiceTestUtil.printResultsByBetOn(betResults, ResultEnum.PLAYER);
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

    private void testResultsUponAmount(List<ResultEnum> results, List<Double> expectedAmounts, ResultEnum betOn) {
        List<SingleBetResult> betResults = initializeBetResults(results);
        assertEquals(results.size(), betResults.size());
        assertEquals(expectedAmounts.size(), betResults.size());

        betCalculator.calculateByBetOn(betResults, betOn, 0.0, 0);
        log.info("*********************** Printing Bet Results ***************************");
        ServiceTestUtil.printResultsByBetOn(betResults, betOn);

        ServiceTestUtil.validateResultAmount(betResults, expectedAmounts);
    }

    private List<SingleBetResult> buildBetResultsForActualIndexWithBreakPoint(ResultEnum betOn) {
        List<SingleBetResult> results = ServiceTestUtil.initializeBetResults(TEST_ACTUAL_INDEX);
        results.get(3).getSummaryByBetOn(betOn).setBreakPoint(true);
        results.get(4).getSummaryByBetOn(betOn).setBreakPoint(true);

        return results;
    }


    private GameParameter getGameParameter() {
        return GameParameter.builder()
                .algorithm(Constants.ALGORITHM_1)
                .numberOfShoes(SHOES_PER_DAY)
                .build();
    }
}
