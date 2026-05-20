package com.jpoker.model;

import java.util.*;
import java.util.stream.Collectors;

/**
 * Evaluates and compares poker hands.
 */
public class Hand implements Comparable<Hand> {
    public enum RankType {
        HIGH_CARD(0),
        PAIR(1),
        TWO_PAIR(2),
        THREE_OF_A_KIND(3),
        STRAIGHT(4),
        FLUSH(5),
        FULL_HOUSE(6),
        FOUR_OF_A_KIND(7),
        STRAIGHT_FLUSH(8),
        ROYAL_FLUSH(9);

        public final int value;

        RankType(int value) {
            this.value = value;
        }
    }

    private List<Card> cards;
    private RankType rankType;
    private List<Integer> kickers;

    public Hand(List<Card> cards) {
        if (cards.size() != 5) {
            throw new IllegalArgumentException("A hand must contain exactly 5 cards");
        }
        this.cards = new ArrayList<>(cards);
        this.cards.sort(Collections.reverseOrder());
        evaluateHand();
    }

    private void evaluateHand() {
        if (isRoyalFlush()) {
            rankType = RankType.ROYAL_FLUSH;
            kickers = List.of(14);
        } else if (isStraightFlush()) {
            rankType = RankType.STRAIGHT_FLUSH;
            kickers = getHighCard();
        } else if (isFourOfAKind()) {
            rankType = RankType.FOUR_OF_A_KIND;
            kickers = getKickers(4);
        } else if (isFullHouse()) {
            rankType = RankType.FULL_HOUSE;
            kickers = getKickers(3);
            kickers.addAll(getKickers(2));
        } else if (isFlush()) {
            rankType = RankType.FLUSH;
            kickers = cards.stream().map(c -> c.getRank().value).sorted(Collections.reverseOrder()).collect(Collectors.toList());
        } else if (isStraight()) {
            rankType = RankType.STRAIGHT;
            kickers = getHighCard();
        } else if (isThreeOfAKind()) {
            rankType = RankType.THREE_OF_A_KIND;
            kickers = getKickers(3);
        } else if (isTwoPair()) {
            rankType = RankType.TWO_PAIR;
            kickers = getTwoPairKickers();
        } else if (isPair()) {
            rankType = RankType.PAIR;
            kickers = getKickers(2);
        } else {
            rankType = RankType.HIGH_CARD;
            kickers = cards.stream().map(c -> c.getRank().value).sorted(Collections.reverseOrder()).collect(Collectors.toList());
        }
    }

    private boolean isRoyalFlush() {
        return isStraightFlush() && cards.get(0).getRank() == Card.Rank.ACE;
    }

    private boolean isStraightFlush() {
        return isStraight() && isFlush();
    }

    private boolean isFourOfAKind() {
        return hasNOfAKind(4);
    }

    private boolean isFullHouse() {
        return hasNOfAKind(3) && hasNOfAKind(2);
    }

    private boolean isFlush() {
        Card.Suit firstSuit = cards.get(0).getSuit();
        return cards.stream().allMatch(c -> c.getSuit() == firstSuit);
    }

    private boolean isStraight() {
        for (int i = 0; i < cards.size() - 1; i++) {
            if (cards.get(i).getRank().value - cards.get(i + 1).getRank().value != 1) {
                return false;
            }
        }
        return true;
    }

    private boolean isThreeOfAKind() {
        return hasNOfAKind(3) && !isFullHouse();
    }

    private boolean isTwoPair() {
        List<Integer> rankCounts = getRankCounts();
        return rankCounts.stream().filter(c -> c == 2).count() == 2;
    }

    private boolean isPair() {
        return hasNOfAKind(2) && !isTwoPair();
    }

    private boolean hasNOfAKind(int n) {
        List<Integer> rankCounts = getRankCounts();
        return rankCounts.stream().anyMatch(c -> c == n);
    }

    private List<Integer> getRankCounts() {
        Map<Card.Rank, Integer> rankMap = new HashMap<>();
        for (Card card : cards) {
            rankMap.put(card.getRank(), rankMap.getOrDefault(card.getRank(), 0) + 1);
        }
        return rankMap.values().stream().sorted(Collections.reverseOrder()).collect(Collectors.toList());
    }

    private List<Integer> getKickers(int n) {
        Map<Card.Rank, Integer> rankMap = new HashMap<>();
        for (Card card : cards) {
            rankMap.put(card.getRank(), rankMap.getOrDefault(card.getRank(), 0) + 1);
        }

        List<Integer> result = new ArrayList<>();
        rankMap.entrySet().stream()
               .filter(e -> e.getValue() == n)
               .sorted((a, b) -> Integer.compare(b.getKey().value, a.getKey().value))
               .forEach(e -> result.add(e.getKey().value));

        rankMap.entrySet().stream()
               .filter(e -> e.getValue() != n)
               .sorted((a, b) -> Integer.compare(b.getKey().value, a.getKey().value))
               .forEach(e -> result.add(e.getKey().value));

        return result;
    }

    private List<Integer> getTwoPairKickers() {
        Map<Card.Rank, Integer> rankMap = new HashMap<>();
        for (Card card : cards) {
            rankMap.put(card.getRank(), rankMap.getOrDefault(card.getRank(), 0) + 1);
        }

        List<Integer> pairs = new ArrayList<>();
        List<Integer> kicker = new ArrayList<>();

        rankMap.entrySet().stream()
               .filter(e -> e.getValue() == 2)
               .sorted((a, b) -> Integer.compare(b.getKey().value, a.getKey().value))
               .forEach(e -> pairs.add(e.getKey().value));

        rankMap.entrySet().stream()
               .filter(e -> e.getValue() == 1)
               .sorted((a, b) -> Integer.compare(b.getKey().value, a.getKey().value))
               .forEach(e -> kicker.add(e.getKey().value));

        pairs.addAll(kicker);
        return pairs;
    }

    private List<Integer> getHighCard() {
        return List.of(cards.get(0).getRank().value);
    }

    public RankType getRankType() {
        return rankType;
    }

    public List<Integer> getKickers() {
        return new ArrayList<>(kickers);
    }

    public List<Card> getCards() {
        return new ArrayList<>(cards);
    }

    @Override
    public int compareTo(Hand other) {
        int rankComparison = Integer.compare(this.rankType.value, other.rankType.value);
        if (rankComparison != 0) {
            return rankComparison;
        }

        for (int i = 0; i < this.kickers.size() && i < other.kickers.size(); i++) {
            int kickerComparison = Integer.compare(this.kickers.get(i), other.kickers.get(i));
            if (kickerComparison != 0) {
                return kickerComparison;
            }
        }

        return 0;
    }

    @Override
    public String toString() {
        return rankType + " (" + cards + ")";
    }
}
