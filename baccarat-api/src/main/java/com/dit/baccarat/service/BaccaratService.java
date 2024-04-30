package com.dit.baccarat.service;

import com.dit.baccarat.comm.Constants;
import com.dit.baccarat.dto.Card;
import com.dit.baccarat.dto.GameResult;
import com.dit.baccarat.dto.ResultEnum;
import com.dit.baccarat.dto.SingleBetResult;
import com.dit.baccarat.dto.SingleResultSummary;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class BaccaratService {

    private static final int INCREMENT_PCT = 16;
    private static final int NUM_TO_GOBACK = 3;
    private static final double MAX_BET = 93;
    private static final int CARDS_TO_DISCARD = 10;

    private final BetCalculator betCalculator;

    public GameResult play(int numberOfRounds) {
        log.trace("Playing Baccarat Game ... ...");
        GameResult gameResult = new GameResult();

        for (int i = 0; i < numberOfRounds; i++) {
            // Deal 8 decks of cards in the current shoe
            List<SingleBetResult> results = dealCards();

            // calculate bets amount
            betCalculator.calculateResult(results);

            gameResult.getBetResults().addAll(results);
        }

        return gameResult;
    }

    /**
     * Deal 8 decks of cards in the current shoe
     */
    public List<SingleBetResult> dealCards() {
        List<SingleBetResult> results = new ArrayList<>();

        List<Card> deck = initializeDeckForOneRound();

        while (deck.size() >= CARDS_TO_DISCARD) { // Ensure there are enough cards for one more round
            List<Card> playerHand = new ArrayList<>();
            List<Card> bankerHand = new ArrayList<>();
            playerHand.add(dealHand(deck));
            bankerHand.add(dealHand(deck));
            playerHand.add(dealHand(deck));
            bankerHand.add(dealHand(deck));

            int playerScore = calculateScore(playerHand);
            int bankerScore = calculateScore(bankerHand);

            boolean noThirdCard = bankerScore == 8 || bankerScore == 9 || playerScore == 8 || playerScore == 9;

            // Player's third card rule
            Card playerThirdCard = null;
            if (!noThirdCard && playerScore <= 5 && !deck.isEmpty()) {
                playerThirdCard = deck.remove(0);
                playerHand.add(playerThirdCard);
                playerScore = calculateScore(playerHand);
            }

            // Banker's third card rule
            if (!noThirdCard && shouldBankerDraw(bankerScore, playerScore, playerThirdCard, deck)) {
                bankerHand.add(deck.remove(0));
                bankerScore = calculateScore(bankerHand);
            }

            ResultEnum winner = determineResult(playerScore, bankerScore);
            if (winner.equals(ResultEnum.PLAYER) || winner.equals(ResultEnum.BANKER)) {
                SingleBetResult result = SingleBetResult.builder()
                        .index(results.size() + 1)
                        .playerHand(playerHand)
                        .bankerHand(bankerHand)
                        .playerScore(playerScore)
                        .bankerScore(bankerScore)
                        .result(determineResult(playerScore, bankerScore))
                        .betOnPlayer(new SingleResultSummary())
                        .betOnBanker(new SingleResultSummary())
                        .build();
                results.add(result);
            }
        }
        return results;
    }

    private boolean shouldBankerDraw(int bankerScore, int playerScore, Card playerThirdCard, List<Card> deck) {
        if (deck.isEmpty()) { // Ensure there is at least one card to draw
            return false;
        }

        if (bankerScore <= 2) {
            return true;
        }
        if (playerThirdCard != null) {
            int playerThirdCardValue = cardValue(playerThirdCard);
            if ((bankerScore == 3 && playerThirdCardValue != 8) ||
                    (bankerScore == 4 && playerThirdCardValue >= 2 && playerThirdCardValue <= 7) ||
                    (bankerScore == 5 && playerThirdCardValue >= 4 && playerThirdCardValue <= 7) ||
                    (bankerScore == 6 && (playerThirdCardValue == 6 || playerThirdCardValue == 7))) {
                return true;
            }
        }
        return bankerScore <= 5 && playerThirdCard == null;
    }

    private int cardValue(Card card) {
        String rank = card.getRank();
        return switch (rank) {
            case "1", "2", "3", "4", "5", "6", "7", "8", "9" -> Integer.parseInt(rank);
            default -> 0;
        };
    }

    /**
     * Build and shuffle all cards
     * @return Shuffled cards
     */
    private List<Card> initializeDeckForOneRound() {
        String[] suits = {"heart", "diamond", "club", "spade"};
        String[] ranks = {"1", "2", "3", "4", "5", "6", "7", "8", "9", "10", "J", "Q", "K"};
        List<Card> deck = new ArrayList<>();

        for (int i = 0; i < Constants.DECKS_PER_ROUND; i++) {
            for (String suit : suits) {
                for (String rank : ranks) {
                    deck.add(new Card(suit, rank));
                }
            }
        }

        Collections.shuffle(deck);
        burnCards(deck);
        return deck;
    }

    /**
     * In Baccarat, after the cards are shuffled, the top three to six cards are typically discarded in a process known as "burning."
     */
    private void burnCards(List<Card> deck) {
        int cardsToBurn = 10;
        String rank = deck.get(0).getRank();
        switch (rank) {
            case "1", "2", "3", "4", "5", "6", "7", "8", "9":
                cardsToBurn = Integer.parseInt(rank);
            default:
        };

        log.trace("Burning " + cardsToBurn + " cards.");
        for (int i = 0; i < cardsToBurn; i++) {
            if (!deck.isEmpty()) {
                deck.remove(0);
            }
        }
    }

    private Card dealHand(List<Card> deck) {
        if (!deck.isEmpty()) {
            return deck.remove(0);
        }

        return null;
    }

    private int calculateScore(List<Card> hand) {
        int score = 0;
        for (Card card : hand) {
            score += cardValue(card);
        }
        return score % 10;
    }

    private ResultEnum determineResult(int playerScore, int bankerScore) {
        if (playerScore > bankerScore) {
            return ResultEnum.PLAYER;
        } else if (playerScore < bankerScore) {
            return ResultEnum.BANKER;
        }

        return ResultEnum.TIE;
    }
}
