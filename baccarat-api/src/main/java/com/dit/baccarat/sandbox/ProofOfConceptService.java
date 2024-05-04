package com.dit.baccarat.sandbox;

import com.dit.baccarat.comm.ResultEnum;
import com.dit.baccarat.dto.comm.SingleBetResult;
import com.dit.baccarat.service.v1.BaccaratServiceV1;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class ProofOfConceptService {

    private final static String PLAYER_WIN = "1";
    private final static String BANKER_WIN = "0";

    private final BaccaratServiceV1 baccaratServiceV1;

    public BaccaratStatistic summarizeBaccaratBets(int numberOfShoes) {

        BaccaratStatistic finalResult = new BaccaratStatistic();
        long totalBets = 0l;

        for (int i = 0; i < numberOfShoes; i++) {
            List<SingleBetResult> bets = baccaratServiceV1.dealCards(i + 1);
            totalBets += bets.size();
//            log.info("Number of bets: {}", bets.size());
//            for (SingleBetResult sbr : bets) {
//                log.info(sbr.getResult().toString());
//            }
            List<String> currWinners = bets.stream()
                    .map(result -> {
                        if (result.getResult().equals(ResultEnum.PLAYER)) {
                            return PLAYER_WIN;
                        } else if (result.getResult().equals(ResultEnum.BANKER)) {
                            return BANKER_WIN;
                        }

                        return "N";
                    })
                    .collect(Collectors.toList());

            BaccaratStatistic currStatistic = countSequences(currWinners);
            currStatistic.setTotalPlayerWins(currWinners.stream().filter(PLAYER_WIN::equals).count());
            currStatistic.setTotalBankerWins(currWinners.stream().filter(BANKER_WIN::equals).count());
            finalResult.merge(currStatistic);
        }

        return finalResult;
    }

    public static int countValues(List<String> list, String value) {
        int count = 0;
        for (String item : list) {
            if (value.equals(item)) {  // Safe comparison to avoid null pointer exception
                count++;
            }
        }
        return count;
    }

    public BaccaratStatistic countSequences(List<String> list) {
        BaccaratStatistic result = new BaccaratStatistic();
        if (list.isEmpty()) {
            return result;
        }

        String currentString = list.get(0);
        int count = 1;

        for (int i = 1; i < list.size(); i++) {
            if (list.get(i).equals(currentString)) {
                count++;
            } else {
                updateMap(result, currentString, count);
                currentString = list.get(i);
                count = 1;
            }
        }
        // Update the map for the last sequence
        updateMap(result, currentString, count);

        return result;
    }

    private static void updateMap(BaccaratStatistic result, String string, int count) {
        Map<Integer, Integer> map = string.equals(PLAYER_WIN) ? result.getPlayerSummary() : result.getBankerSummary();
        map.put(count, map.getOrDefault(count, 0) + 1);
    }


    public static void main(String[] args) {
//        ProofOfConceptService service = new ProofOfConceptService(null);
//        List<String> input1 = List.of( "1", "1", "0", "0", "0", "1", "1", "0", "1", "0", "1", "0", "0", "0", "0", "1", "1", "1", "1", "1", "1" );
//        BaccaratStatistic result1 = service.countSequences(input1);
//        log.info("Player: " + result1.getPlayerSummary());
//        log.info("Banker: " + result1.getBankerSummary());
//
//        List<String> input2 = List.of( "1", "1", "0", "0", "1", "1", "1", "0", "1", "0", "1", "0", "1", "0", "0", "1", "1", "1", "0", "1", "1" );
//        BaccaratStatistic result2 = service.countSequences(input2);
//        log.info("Player: " + result2.getPlayerSummary());
//        log.info("Banker: " + result2.getBankerSummary());
//
//        result1.merge(result2);
//        log.info("Player: " + result1.getPlayerSummary());
//        log.info("Banker: " + result1.getBankerSummary());

        log.info(" " + 5/3);

    }
}
