package com.dit.baccarat.service;

import com.dit.baccarat.comm.Constants;
import com.dit.baccarat.dto.Card;
import com.dit.baccarat.dto.GameParameter;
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

import static com.dit.baccarat.comm.Constants.DEFAULT_LOOSE_BALANCE_TO_BREAK;
import static com.dit.baccarat.comm.Constants.DEFAULT_LOSTS_TO_STOP_INCREASE;
import static com.dit.baccarat.comm.Constants.DEFAULT_SHOES;
import static com.dit.baccarat.comm.Constants.DEFAULT_WINS_TO_INCREASE;
import static com.dit.baccarat.comm.Constants.DEFAULT_WIN_BALANCE_TO_BREAK;
import static com.dit.baccarat.comm.Constants.DEFAULT_WIN_LOOSE_PAIR_TO_BREAK;

@Slf4j
@Service
@RequiredArgsConstructor
public class BaccaratService {

    private static final int CARDS_TO_DISCARD = 10;

    private final BetCalculator betCalculator;

    public GameResult play(GameParameter gameParameter) {
        log.trace("Playing Baccarat Game ... ...");
        GameResult gameResult = new GameResult();

        List<SingleBetResult> betResults = new ArrayList<>();
        for (int i = 0; i < gameParameter.getNumberOfShoes(); i++) {
            // Deal 8 decks of cards in the current shoe
            betResults.addAll(dealCards(i + 1));
        }

        // calculate bets amount
        List<SingleBetResult> completedResults = betCalculator.calculateResult(betResults, gameParameter);
        gameResult.setBetResults(completedResults);

        return gameResult;
    }

    private void preProcessParameter(GameParameter gameParameter) {
        if (gameParameter.getNumberOfShoes() <= 0) {
            gameParameter.setNumberOfShoes(DEFAULT_SHOES);
        }

        if (gameParameter.getWinsToIncrease() <= 0) {
            gameParameter.setWinsToIncrease(DEFAULT_WINS_TO_INCREASE);
        }

        if (gameParameter.getLostsToStopIncrease() <= 0) {
            gameParameter.setLostsToStopIncrease(DEFAULT_LOSTS_TO_STOP_INCREASE);
        }

        if (gameParameter.getWinLostPairsTOBreak() <= 0) {
            gameParameter.setWinLostPairsTOBreak(DEFAULT_WIN_LOOSE_PAIR_TO_BREAK);
        }

        if (gameParameter.getWinBalanceToBreak() <= 0) {
            gameParameter.setWinBalanceToBreak(DEFAULT_WIN_BALANCE_TO_BREAK);
        }

        if (gameParameter.getLooseBalanceToBreak() <= 0) {
            gameParameter.setLooseBalanceToBreak(DEFAULT_LOOSE_BALANCE_TO_BREAK);
        }
    }

    /**
     * Deal 8 decks of cards in the current shoe
     * @param shoeNo No. of shoe
     */
    public List<SingleBetResult> dealCards(int shoeNo) {
        List<SingleBetResult> results = new ArrayList<>();

        List<Card> shoe = initializeDeckForOneShoe();

        while (shoe.size() >= CARDS_TO_DISCARD) { // Ensure there are enough cards for one more bet
            List<Card> playerHand = new ArrayList<>();
            List<Card> bankerHand = new ArrayList<>();
            playerHand.add(dealHand(shoe));
            bankerHand.add(dealHand(shoe));
            playerHand.add(dealHand(shoe));
            bankerHand.add(dealHand(shoe));

            int playerScore = calculateScore(playerHand);
            int bankerScore = calculateScore(bankerHand);

            boolean noThirdCard = bankerScore == 8 || bankerScore == 9 || playerScore == 8 || playerScore == 9;

            // Player's third card rule
            Card playerThirdCard = null;
            if (!noThirdCard && playerScore <= 5 && !shoe.isEmpty()) {
                playerThirdCard = shoe.remove(0);
                playerHand.add(playerThirdCard);
                playerScore = calculateScore(playerHand);
            }

            // Banker's third card rule
            if (!noThirdCard && shouldBankerDraw(bankerScore, playerScore, playerThirdCard, shoe)) {
                bankerHand.add(shoe.remove(0));
                bankerScore = calculateScore(bankerHand);
            }

            ResultEnum winner = determineResult(playerScore, bankerScore);
            if (winner.equals(ResultEnum.PLAYER) || winner.equals(ResultEnum.BANKER)) {
                SingleResultSummary betOnPlayer = new SingleResultSummary();
                betOnPlayer.setBetWon(winner.equals(ResultEnum.PLAYER));
                SingleResultSummary betOnBanker = new SingleResultSummary();
                betOnBanker.setBetWon(winner.equals(ResultEnum.BANKER));

                SingleBetResult result = SingleBetResult.builder()
                        .index(results.size() + 1)
                        .shoeNo(shoeNo)
                        .playerHand(playerHand)
                        .bankerHand(bankerHand)
                        .playerScore(playerScore)
                        .bankerScore(bankerScore)
                        .result(determineResult(playerScore, bankerScore))
                        .betOnPlayer(betOnPlayer)
                        .betOnBanker(betOnBanker)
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
    private List<Card> initializeDeckForOneShoe() {
        String[] suits = {"heart", "diamond", "club", "spade"};
        String[] ranks = {"1", "2", "3", "4", "5", "6", "7", "8", "9", "10", "J", "Q", "K"};
        List<Card> deck = new ArrayList<>();

        for (int i = 0; i < Constants.DECKS_PER_SHOE; i++) {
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
