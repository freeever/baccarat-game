package com.dit.baccarat.service;

import com.dit.baccarat.dto.Card;
import com.dit.baccarat.dto.GameResult;

import com.dit.baccarat.dto.ResultEnum;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

@Service
public class BaccaratService {

    public List<GameResult> dealCards(ResultEnum betType, int numberOfDecks) {
        List<Card> deck = initializeDeck(numberOfDecks);
        List<GameResult> results = new ArrayList<>();

        while (deck.size() >= 8) { // Ensure there are enough cards for one more round
            List<Card> playerHand = dealHand(deck, 2);
            List<Card> bankerHand = dealHand(deck, 2);

            int playerScore = calculateScore(playerHand);
            int bankerScore = calculateScore(bankerHand);

            // Player's third card rule
            Card playerThirdCard = null;
            if (playerScore <= 5 && !deck.isEmpty()) {
                playerThirdCard = deck.remove(0);
                playerHand.add(playerThirdCard);
                playerScore = calculateScore(playerHand);
            }

            // Banker's third card rule
            if (shouldBankerDraw(bankerScore, playerThirdCard, deck)) {
                bankerHand.add(deck.remove(0));
                bankerScore = calculateScore(bankerHand);
            }

            GameResult result = new GameResult();
            result.setPlayerHand(playerHand);
            result.setBankerHand(bankerHand);
            result.setPlayerScore(playerScore);
            result.setBankerScore(bankerScore);
            result.setResult(determineResult(playerScore, bankerScore));
            result.setWin(betType.equals(result.getResult()));
            results.add(result);
        }
        return results;
    }

    private boolean shouldBankerDraw(int bankerScore, Card playerThirdCard, List<Card> deck) {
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
     * @param numberOfDecks number of decks of cards
     * @return Shuffled cards
     */
    private List<Card> initializeDeck(int numberOfDecks) {
        String[] suits = {"heart", "diamond", "club", "spade"};
        String[] ranks = {"1", "2", "3", "4", "5", "6", "7", "8", "9", "10", "J", "Q", "K"};
        List<Card> deck = new ArrayList<>();

        for (int i = 0; i < numberOfDecks; i++) {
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
        Random random = new Random();
        int cardsToBurn = random.nextInt(4) + 3; // Generates a random number between 3 and 6
        System.out.println("Burning " + cardsToBurn + " cards.");

        for (int i = 0; i < cardsToBurn; i++) {
            if (!deck.isEmpty()) {
                deck.remove(0); // Removes the top card from the deck
            }
        }
    }

    private List<Card> dealHand(List<Card> deck, int numCards) {
        List<Card> hand = new ArrayList<>();
        for (int i = 0; i < numCards; i++) {
            if (!deck.isEmpty()) {
                hand.add(deck.remove(0));
            } else {
                break; // Exit the loop if there are no more cards to prevent IndexOutOfBoundsException
            }
        }
        return hand;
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
            return ResultEnum.PLAYER_WIN;
        } else if (playerScore < bankerScore) {
            return ResultEnum.BANKER_WIN;
        }

        return ResultEnum.TIE;
    }
}
