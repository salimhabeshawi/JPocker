package com.jpoker.model;

import org.junit.Test;
import java.util.*;
import static org.junit.Assert.*;

/**
 * Unit tests for hand evaluation.
 */
public class HandTest {

    @Test
    public void testRoyalFlush() {
        List<Card> cards = List.of(
            new Card(Card.Suit.HEARTS, Card.Rank.ACE),
            new Card(Card.Suit.HEARTS, Card.Rank.KING),
            new Card(Card.Suit.HEARTS, Card.Rank.QUEEN),
            new Card(Card.Suit.HEARTS, Card.Rank.JACK),
            new Card(Card.Suit.HEARTS, Card.Rank.TEN)
        );
        Hand hand = new Hand(cards);
        assertEquals(Hand.RankType.ROYAL_FLUSH, hand.getRankType());
    }

    @Test
    public void testStraightFlush() {
        List<Card> cards = List.of(
            new Card(Card.Suit.HEARTS, Card.Rank.NINE),
            new Card(Card.Suit.HEARTS, Card.Rank.EIGHT),
            new Card(Card.Suit.HEARTS, Card.Rank.SEVEN),
            new Card(Card.Suit.HEARTS, Card.Rank.SIX),
            new Card(Card.Suit.HEARTS, Card.Rank.FIVE)
        );
        Hand hand = new Hand(cards);
        assertEquals(Hand.RankType.STRAIGHT_FLUSH, hand.getRankType());
    }

    @Test
    public void testFourOfAKind() {
        List<Card> cards = List.of(
            new Card(Card.Suit.HEARTS, Card.Rank.ACE),
            new Card(Card.Suit.DIAMONDS, Card.Rank.ACE),
            new Card(Card.Suit.CLUBS, Card.Rank.ACE),
            new Card(Card.Suit.SPADES, Card.Rank.ACE),
            new Card(Card.Suit.HEARTS, Card.Rank.KING)
        );
        Hand hand = new Hand(cards);
        assertEquals(Hand.RankType.FOUR_OF_A_KIND, hand.getRankType());
    }

    @Test
    public void testFullHouse() {
        List<Card> cards = List.of(
            new Card(Card.Suit.HEARTS, Card.Rank.ACE),
            new Card(Card.Suit.DIAMONDS, Card.Rank.ACE),
            new Card(Card.Suit.CLUBS, Card.Rank.ACE),
            new Card(Card.Suit.SPADES, Card.Rank.KING),
            new Card(Card.Suit.HEARTS, Card.Rank.KING)
        );
        Hand hand = new Hand(cards);
        assertEquals(Hand.RankType.FULL_HOUSE, hand.getRankType());
    }

    @Test
    public void testFlush() {
        List<Card> cards = List.of(
            new Card(Card.Suit.HEARTS, Card.Rank.ACE),
            new Card(Card.Suit.HEARTS, Card.Rank.KING),
            new Card(Card.Suit.HEARTS, Card.Rank.QUEEN),
            new Card(Card.Suit.HEARTS, Card.Rank.JACK),
            new Card(Card.Suit.HEARTS, Card.Rank.NINE)
        );
        Hand hand = new Hand(cards);
        assertEquals(Hand.RankType.FLUSH, hand.getRankType());
    }

    @Test
    public void testStraight() {
        List<Card> cards = List.of(
            new Card(Card.Suit.HEARTS, Card.Rank.NINE),
            new Card(Card.Suit.DIAMONDS, Card.Rank.EIGHT),
            new Card(Card.Suit.CLUBS, Card.Rank.SEVEN),
            new Card(Card.Suit.SPADES, Card.Rank.SIX),
            new Card(Card.Suit.HEARTS, Card.Rank.FIVE)
        );
        Hand hand = new Hand(cards);
        assertEquals(Hand.RankType.STRAIGHT, hand.getRankType());
    }

    @Test
    public void testThreeOfAKind() {
        List<Card> cards = List.of(
            new Card(Card.Suit.HEARTS, Card.Rank.ACE),
            new Card(Card.Suit.DIAMONDS, Card.Rank.ACE),
            new Card(Card.Suit.CLUBS, Card.Rank.ACE),
            new Card(Card.Suit.SPADES, Card.Rank.KING),
            new Card(Card.Suit.HEARTS, Card.Rank.QUEEN)
        );
        Hand hand = new Hand(cards);
        assertEquals(Hand.RankType.THREE_OF_A_KIND, hand.getRankType());
    }

    @Test
    public void testTwoPair() {
        List<Card> cards = List.of(
            new Card(Card.Suit.HEARTS, Card.Rank.ACE),
            new Card(Card.Suit.DIAMONDS, Card.Rank.ACE),
            new Card(Card.Suit.CLUBS, Card.Rank.KING),
            new Card(Card.Suit.SPADES, Card.Rank.KING),
            new Card(Card.Suit.HEARTS, Card.Rank.QUEEN)
        );
        Hand hand = new Hand(cards);
        assertEquals(Hand.RankType.TWO_PAIR, hand.getRankType());
    }

    @Test
    public void testPair() {
        List<Card> cards = List.of(
            new Card(Card.Suit.HEARTS, Card.Rank.ACE),
            new Card(Card.Suit.DIAMONDS, Card.Rank.ACE),
            new Card(Card.Suit.CLUBS, Card.Rank.KING),
            new Card(Card.Suit.SPADES, Card.Rank.QUEEN),
            new Card(Card.Suit.HEARTS, Card.Rank.JACK)
        );
        Hand hand = new Hand(cards);
        assertEquals(Hand.RankType.PAIR, hand.getRankType());
    }

    @Test
    public void testHighCard() {
        List<Card> cards = List.of(
            new Card(Card.Suit.HEARTS, Card.Rank.ACE),
            new Card(Card.Suit.DIAMONDS, Card.Rank.KING),
            new Card(Card.Suit.CLUBS, Card.Rank.QUEEN),
            new Card(Card.Suit.SPADES, Card.Rank.JACK),
            new Card(Card.Suit.HEARTS, Card.Rank.NINE)
        );
        Hand hand = new Hand(cards);
        assertEquals(Hand.RankType.HIGH_CARD, hand.getRankType());
    }

    @Test
    public void testHandComparison() {
        Hand royalFlush = new Hand(List.of(
            new Card(Card.Suit.HEARTS, Card.Rank.ACE),
            new Card(Card.Suit.HEARTS, Card.Rank.KING),
            new Card(Card.Suit.HEARTS, Card.Rank.QUEEN),
            new Card(Card.Suit.HEARTS, Card.Rank.JACK),
            new Card(Card.Suit.HEARTS, Card.Rank.TEN)
        ));

        Hand straight = new Hand(List.of(
            new Card(Card.Suit.HEARTS, Card.Rank.NINE),
            new Card(Card.Suit.DIAMONDS, Card.Rank.EIGHT),
            new Card(Card.Suit.CLUBS, Card.Rank.SEVEN),
            new Card(Card.Suit.SPADES, Card.Rank.SIX),
            new Card(Card.Suit.HEARTS, Card.Rank.FIVE)
        ));

        assertTrue(royalFlush.compareTo(straight) > 0);
    }
}
