package com.jpoker.ui;

import com.jpoker.model.Card;
import com.jpoker.model.Deck;
import com.jpoker.model.Hand;
import com.jpoker.model.Player;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

public class GameEngine {
    public enum GameState {
        PRE_FLOP, FLOP, TURN, RIVER, SHOWDOWN, GAME_OVER
    }

    private Deck deck;
    private List<Player> players;
    private List<Card> communityCards;
    private GameState gameState;
    private int currentPlayerIndex;
    private double pot;
    private double smallBlind;
    private double bigBlind;
    private int dealerIndex;

    public GameEngine(List<Player> players) {
        this.players = players;
        this.communityCards = new ArrayList<>();
        this.smallBlind = 10;
        this.bigBlind = 20;
        this.pot = 0;
        this.dealerIndex = 0;
        this.deck = new Deck();
        reset();
    }

    public void reset() {
        deck.reset();
        deck.shuffle();
        communityCards.clear();
        pot = 0;
        gameState = GameState.PRE_FLOP;

        // Reset players
        for (Player p : players) {
            p.reset();
        }

        // Post blinds
        int smallBlindIndex = (dealerIndex + 1) % players.size();
        int bigBlindIndex = (dealerIndex + 2) % players.size();

        Player smallBlindPlayer = players.get(smallBlindIndex);
        Player bigBlindPlayer = players.get(bigBlindIndex);

        smallBlindPlayer.bet(smallBlind);
        bigBlindPlayer.bet(bigBlind);
        pot += smallBlind + bigBlind;

        // Deal hole cards
        for (int i = 0; i < 2; i++) {
            for (Player p : players) {
                p.receiveCard(deck.drawCard());
            }
        }

        currentPlayerIndex = bigBlindIndex;
    }

    public void dealFlop() {
        deck.drawCard(); // burn
        communityCards.add(deck.drawCard());
        communityCards.add(deck.drawCard());
        communityCards.add(deck.drawCard());
        gameState = GameState.FLOP;
        resetBettingRound();
    }

    public void dealTurn() {
        deck.drawCard(); // burn
        communityCards.add(deck.drawCard());
        gameState = GameState.TURN;
        resetBettingRound();
    }

    public void dealRiver() {
        deck.drawCard(); // burn
        communityCards.add(deck.drawCard());
        gameState = GameState.RIVER;
        resetBettingRound();
    }

    public void fold() {
        Player current = players.get(currentPlayerIndex);
        current.fold();
        advancePlayer();
    }

    public void check() {
        advancePlayer();
    }

    public void bet(double amount) {
        Player current = players.get(currentPlayerIndex);
        current.bet(amount);
        pot += amount;
        advancePlayer();
    }

    public void call() {
        Player current = players.get(currentPlayerIndex);
        double callAmount = getMaxBet() - current.getCurrentBet();
        current.bet(callAmount);
        pot += callAmount;
        advancePlayer();
    }

    private void advancePlayer() {
        do {
            currentPlayerIndex = (currentPlayerIndex + 1) % players.size();
        } while (players.get(currentPlayerIndex).isFolded() && !allFoldedButOne());
    }

    private void resetBettingRound() {
        for (Player p : players) {
            p.resetBet();
        }
    }

    public boolean isBettingRoundOver() {
        int activePlayers = (int) players.stream().filter(p -> !p.isFolded()).count();
        if (activePlayers <= 1) return true;

        // Check if all remaining players have matched bet
        double maxBet = getMaxBet();
        for (Player p : players) {
            if (!p.isFolded() && p.getCurrentBet() < maxBet && p.getChips() > 0) {
                return false;
            }
        }
        return true;
    }

    private double getMaxBet() {
        return players.stream().mapToDouble(Player::getCurrentBet).max().orElse(0);
    }

    public Player determineWinner() {
        List<Player> activePlayers = players.stream()
                .filter(p -> !p.isFolded())
                .collect(Collectors.toList());

        if (activePlayers.size() == 1) {
            return activePlayers.get(0);
        }

        // Evaluate best hands
        Player winner = activePlayers.stream().max((p1, p2) -> {
            List<Card> p1Cards = new ArrayList<>(p1.getHoleCards());
            List<Card> p2Cards = new ArrayList<>(p2.getHoleCards());
            p1Cards.addAll(communityCards);
            p2Cards.addAll(communityCards);

            // Find best 5-card hand
            Hand p1Hand = findBestHand(p1Cards);
            Hand p2Hand = findBestHand(p2Cards);

            return p1Hand.compareTo(p2Hand);
        }).orElse(null);

        return winner;
    }

    private Hand findBestHand(List<Card> cards) {
        Hand bestHand = null;
        // Generate all 5-card combinations from 7 cards
        for (int i = 0; i < cards.size() - 4; i++) {
            for (int j = i + 1; j < cards.size() - 3; j++) {
                for (int k = j + 1; k < cards.size() - 2; k++) {
                    for (int l = k + 1; l < cards.size() - 1; l++) {
                        for (int m = l + 1; m < cards.size(); m++) {
                            List<Card> combo = List.of(cards.get(i), cards.get(j), cards.get(k), cards.get(l), cards.get(m));
                            Hand hand = new Hand(combo);
                            if (bestHand == null || hand.compareTo(bestHand) > 0) {
                                bestHand = hand;
                            }
                        }
                    }
                }
            }
        }
        return bestHand;
    }

    public void awardPot(Player winner) {
        winner.addChips(pot);
        pot = 0;
    }

    private boolean allFoldedButOne() {
        return players.stream().filter(p -> !p.isFolded()).count() <= 1;
    }

    // Getters
    public GameState getGameState() { return gameState; }
    public List<Card> getCommunityCards() { return new ArrayList<>(communityCards); }
    public List<Player> getPlayers() { return players; }
    public double getPot() { return pot; }
    public Player getCurrentPlayer() { return players.get(currentPlayerIndex); }
    public boolean hasActiveBet() { return getMaxBet() > 0; }
}
