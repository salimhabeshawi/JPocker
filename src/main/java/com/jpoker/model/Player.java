package com.jpoker.model;

import java.util.*;

/**
 * Represents a player in the poker game.
 */
public class Player {
    private String name;
    private double chips;
    private List<Card> holeCards;
    private double currentBet;
    private boolean folded;
    private boolean allIn;

    public Player(String name, double initialChips) {
        this.name = name;
        this.chips = initialChips;
        this.holeCards = new ArrayList<>();
        this.currentBet = 0;
        this.folded = false;
        this.allIn = false;
    }

    public String getName() {
        return name;
    }

    public double getChips() {
        return chips;
    }

    public void addChips(double amount) {
        this.chips += amount;
    }

    public void removeChips(double amount) {
        if (amount > chips) {
            throw new IllegalArgumentException("Insufficient chips");
        }
        this.chips -= amount;
    }

    public void bet(double amount) {
        if (amount > chips) {
            this.allIn = true;
            amount = chips;
        }
        removeChips(amount);
        this.currentBet += amount;
    }

    public void receiveCard(Card card) {
        if (holeCards.size() >= 2) {
            throw new IllegalStateException("Player already has 2 hole cards");
        }
        holeCards.add(card);
    }

    public List<Card> getHoleCards() {
        return new ArrayList<>(holeCards);
    }

    public void clearHoleCards() {
        holeCards.clear();
    }

    public double getCurrentBet() {
        return currentBet;
    }

    public void resetBet() {
        currentBet = 0;
    }

    public boolean isFolded() {
        return folded;
    }

    public void fold() {
        this.folded = true;
    }

    public void resetFold() {
        this.folded = false;
    }

    public boolean isAllIn() {
        return allIn;
    }

    public void resetAllIn() {
        this.allIn = false;
    }

    public boolean canBet() {
        return chips > 0 && !folded && !allIn;
    }

    public void reset() {
        clearHoleCards();
        resetBet();
        resetFold();
        resetAllIn();
    }

    @Override
    public String toString() {
        return name + " - Chips: $" + chips + " | Bet: $" + currentBet + (folded ? " (FOLDED)" : "");
    }
}
