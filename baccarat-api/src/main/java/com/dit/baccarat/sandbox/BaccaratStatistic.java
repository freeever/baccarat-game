package com.dit.baccarat.sandbox;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

import java.util.HashMap;
import java.util.Map;

@Getter
@Setter
@AllArgsConstructor
public class BaccaratStatistic {

    private long totalPlayerWins = 0;
    private long totalBankerWins = 0;

    private Map<Integer, Integer> playerSummary;
    private Map<Integer, Integer> bankerSummary;

    public BaccaratStatistic() {
        this.playerSummary = new HashMap<>();
        this.bankerSummary = new HashMap<>();
    }

    // Method to merge another SequenceResult into this one
    public void merge(BaccaratStatistic other) {
        mergeMaps(this.playerSummary, other.playerSummary);
        mergeMaps(this.bankerSummary, other.bankerSummary);
        this.totalPlayerWins += other.totalPlayerWins;
        this.totalBankerWins += other.totalBankerWins;
    }

    private void mergeMaps(Map<Integer, Integer> target, Map<Integer, Integer> source) {
        source.forEach((key, value) ->
                target.merge(key, value, Integer::sum));
    }

    public int sumPlays() {
        int sum = 0;
        for (Map.Entry<Integer, Integer> entry : this.playerSummary.entrySet()) {
            sum += entry.getKey() * entry.getValue();
        }

        for (Map.Entry<Integer, Integer> entry : this.bankerSummary.entrySet()) {
            sum += entry.getKey() * entry.getValue();
        }

        return sum;
    }
}
