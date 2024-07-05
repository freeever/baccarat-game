package com.dit.baccarat.service;

import com.dit.baccarat.comm.ResultEnum;
import com.dit.baccarat.dto.comm.SingleBetResult;
import com.dit.baccarat.dto.comm.SingleResultSummary;
import lombok.extern.slf4j.Slf4j;

import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

@Slf4j
public class ServiceTestUtil {

    public static List<SingleBetResult> initializeBetResults(List<ResultEnum> resultEnums) {
        return IntStream.range(0, resultEnums.size())
                .mapToObj(index -> SingleBetResult.builder()
                        .index(index + 1)
                        .result(resultEnums.get(index))
                        .betOnPlayer(new SingleResultSummary(resultEnums.get(index).equals(ResultEnum.PLAYER) ? true : false))
                        .betOnBanker(new SingleResultSummary(resultEnums.get(index).equals(ResultEnum.BANKER) ? true : false))
                        .build())
                .collect(Collectors.toList());
    }

    public static void printResultsByBetOn(List<SingleBetResult> betResults, ResultEnum betOn) {
        if (betResults == null || betResults.isEmpty()) {
            log.info("No results to process");
            return;
        }

        StringBuilder sb = new StringBuilder(betResults.get(0).getIndex() + " ==== "
                + betResults.get(0).getResult())
                .append(betOn.equals(betResults.get(0).getResult()) ? " - 1 -" : " - 0 -");
        SingleBetResult previousResult = betResults.get(0);

        for (SingleBetResult singleBetResult : betResults) {
            SingleResultSummary playerResult = betOn.equals(ResultEnum.PLAYER) ?
                    singleBetResult.getBetOnPlayer() : singleBetResult.getBetOnBanker();

            if (singleBetResult.getResult().equals(previousResult.getResult())) {
                sb.append(" ").append(playerResult.getAmount()).append(" ");
            } else {
//                sb.append(" ====== Balance: ")
//                        .append(previousResult.getBetOnPlayer().getCurrentBalance());
                log.info(sb.toString());
                sb = new StringBuilder(singleBetResult.getIndex() + " ==== ")
                        .append(singleBetResult.getResult())
                        .append(betOn.equals(singleBetResult.getResult()) ? " - 1 - " : " - 0 - ")
                        .append(playerResult.getAmount()).append(" ");
            }

            previousResult = singleBetResult;
        }
        log.info(sb.toString());
    }

    public static void validateResultAmount(List<SingleBetResult> betResults, List<Double> expectedAmounts) {
        assertNotNull(betResults);
        assertEquals(betResults.size(), expectedAmounts.size());

        for (int i = 0; i < betResults.size(); i++) {
            assertEquals(expectedAmounts.get(i), betResults.get(i).getBetOnPlayer().getAmount(), "bet #" + (i+1) + " should be " + expectedAmounts.get(i));
        }
    }


}
