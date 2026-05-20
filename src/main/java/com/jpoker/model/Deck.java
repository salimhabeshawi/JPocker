package com.jpoker.model;

import java.util.*;

/**
 * Represents a deck of playing cards.
 */
public class Deck {
    private List<Card> cards;

    public Deck() {
        this.cards = new ArrayList<>();
        initializeDeck();
    }

    private void initializeDeck() {
        for (Card.Suit suit : Card.Suit.values()) {
            for (Card.Rank rank : Card.Rank.values()) {
                cards.add(new Card(suit, rank));
            }
        }
    }

    /**
     * Shuffles the deck using Fisher-Yates shuffle algorithm.
     */
    public void shuffle() {
        Random random = new Random();
        for (int i = cards.size() - 1; i > 0; i--) {
            int j = random.nextInt(i + 1);
            Collections.swap(cards, i, j);
        }
    }

    /**
     * Draws a card from the top of the deck.
     */
    public Card drawCard() {
        if (cards.isEmpty()) {
            throw new IllegalStateException("No cards left in the deck");
        }
        return cards.remove(cards.size() - 1);
    }

    /**
     * Draws multiple cards from the deck.
     */
    public List<Card> drawCards(int count) {
        List<Card> drawnCards = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            drawnCards.add(drawCard());
        }
        return drawnCards;
    }

    /**
     * Returns the number of cards remaining in the deck.
     */
    public int cardsRemaining() {
        return cards.size();
    }

    /**
     * Resets the deck to a full 52 cards.
     */
    public void reset() {
        cards.clear();
        initializeDeck();
    }
}
