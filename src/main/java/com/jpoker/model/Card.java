package com.jpoker.model;

/**
 * Represents a playing card with a suit and rank.
 */
public class Card implements Comparable<Card> {
    public enum Suit {
        HEARTS, DIAMONDS, CLUBS, SPADES
    }

    public enum Rank {
        TWO(2), THREE(3), FOUR(4), FIVE(5), SIX(6), SEVEN(7), EIGHT(8), 
        NINE(9), TEN(10), JACK(11), QUEEN(12), KING(13), ACE(14);

        public final int value;

        Rank(int value) {
            this.value = value;
        }
    }

    private final Suit suit;
    private final Rank rank;

    public Card(Suit suit, Rank rank) {
        this.suit = suit;
        this.rank = rank;
    }

    public Suit getSuit() {
        return suit;
    }

    public Rank getRank() {
        return rank;
    }

    @Override
    public String toString() {
        return rank.name().charAt(0) + (rank.value < 11 ? "" : rank.name().substring(1).toLowerCase()) 
               + suit.name().charAt(0);
    }

    @Override
    public int compareTo(Card other) {
        return Integer.compare(this.rank.value, other.rank.value);
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (!(obj instanceof Card)) return false;
        Card other = (Card) obj;
        return this.suit == other.suit && this.rank == other.rank;
    }

    @Override
    public int hashCode() {
        return suit.ordinal() * 13 + rank.ordinal();
    }
}
