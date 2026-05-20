package com.jpoker.game;

import com.jpoker.model.*;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Manages a Texas Hold'em poker game.
 */
public class TexasHoldem {
    private List<Player> players;
    private Deck deck;
    private List<Card> communityCards;
    private int dealerIndex;
    private double bigBlind;
    private double smallBlind;

    public TexasHoldem(List<Player> players, double smallBlind, double bigBlind) {
        if (players.size() < 2) {
            throw new IllegalArgumentException("Need at least 2 players");
        }
        this.players = new ArrayList<>(players);
        this.deck = new Deck();
        this.communityCards = new ArrayList<>();
        this.dealerIndex = 0;
        this.smallBlind = smallBlind;
        this.bigBlind = bigBlind;
    }

    /**
     * Plays a complete round of poker.
     */
    public void playRound() {
        System.out.println("\n=== NEW ROUND ===");
        System.out.println("Dealer: " + players.get(dealerIndex).getName());

        resetPlayers();
        deck.reset();
        deck.shuffle();
        communityCards.clear();

        // Post blinds
        postBlinds();

        // Deal hole cards
        dealHoleCards();

        // Pre-flop betting
        System.out.println("\n--- PRE-FLOP ---");
        if (!conductBettingRound()) {
            endRound();
            return;
        }

        // Flop
        System.out.println("\n--- FLOP ---");
        dealFlop();
        if (!conductBettingRound()) {
            endRound();
            return;
        }

        // Turn
        System.out.println("\n--- TURN ---");
        dealTurn();
        if (!conductBettingRound()) {
            endRound();
            return;
        }

        // River
        System.out.println("\n--- RIVER ---");
        dealRiver();
        if (!conductBettingRound()) {
            endRound();
            return;
        }

        // Showdown
        determineWinner();
        endRound();
    }

    private void postBlinds() {
        int smallBlindIndex = (dealerIndex + 1) % players.size();
        int bigBlindIndex = (dealerIndex + 2) % players.size();

        players.get(smallBlindIndex).bet(smallBlind);
        players.get(bigBlindIndex).bet(bigBlind);

        System.out.println(players.get(smallBlindIndex).getName() + " posts small blind: $" + smallBlind);
        System.out.println(players.get(bigBlindIndex).getName() + " posts big blind: $" + bigBlind);
    }

    private void dealHoleCards() {
        for (int i = 0; i < 2; i++) {
            for (Player player : players) {
                player.receiveCard(deck.drawCard());
            }
        }
        System.out.println("Hole cards dealt");
    }

    private void dealFlop() {
        deck.drawCard(); // burn card
        for (int i = 0; i < 3; i++) {
            communityCards.add(deck.drawCard());
        }
        System.out.println("Community cards: " + communityCards);
    }

    private void dealTurn() {
        deck.drawCard(); // burn card
        communityCards.add(deck.drawCard());
        System.out.println("Community cards: " + communityCards);
    }

    private void dealRiver() {
        deck.drawCard(); // burn card
        communityCards.add(deck.drawCard());
        System.out.println("Community cards: " + communityCards);
    }

    private boolean conductBettingRound() {
        // Reset bets for this round
        for (Player player : players) {
            player.resetBet();
        }

        int activePlayers = (int) players.stream().filter(p -> !p.isFolded()).count();
        if (activePlayers <= 1) {
            return false;
        }

        double currentBet = 0;
        boolean roundComplete = false;

        while (!roundComplete) {
            roundComplete = true;
            for (Player player : players) {
                if (player.isFolded() || player.isAllIn()) {
                    continue;
                }

                System.out.println("\n" + player.getName() + "'s turn (Chips: $" + player.getChips() + ")");
                System.out.println("Current bet to call: $" + (currentBet - player.getCurrentBet()));
                System.out.println("Community cards: " + communityCards);

                String action = getPlayerAction(player, currentBet);

                if (action.equals("fold")) {
                    player.fold();
                } else if (action.startsWith("raise")) {
                    double raiseAmount = Double.parseDouble(action.split(" ")[1]);
                    currentBet = player.getCurrentBet() + raiseAmount;
                    player.bet(raiseAmount);
                    roundComplete = false;
                } else if (action.equals("call")) {
                    double amountToCall = currentBet - player.getCurrentBet();
                    player.bet(amountToCall);
                } else if (action.equals("check")) {
                    // Do nothing
                }
            }
        }

        activePlayers = (int) players.stream().filter(p -> !p.isFolded()).count();
        return activePlayers > 1;
    }

    private String getPlayerAction(Player player, double currentBet) {
        Scanner scanner = new Scanner(System.in);
        double toCall = currentBet - player.getCurrentBet();

        while (true) {
            System.out.print("Action (fold/call/raise <amount>/check): ");
            String action = scanner.nextLine().trim().toLowerCase();

            if (action.equals("fold")) {
                return "fold";
            } else if (action.equals("call") && toCall <= player.getChips()) {
                return "call";
            } else if (action.equals("check") && toCall == 0) {
                return "check";
            } else if (action.startsWith("raise")) {
                try {
                    String[] parts = action.split(" ");
                    double raiseAmount = Double.parseDouble(parts[1]);
                    if (raiseAmount <= player.getChips() && raiseAmount >= bigBlind) {
                        return action;
                    }
                } catch (Exception e) {
                    // Invalid format
                }
            }
            System.out.println("Invalid action. Try again.");
        }
    }

    private void determineWinner() {
        List<Player> activePlayers = players.stream()
                .filter(p -> !p.isFolded())
                .collect(Collectors.toList());

        if (activePlayers.size() == 1) {
            Player winner = activePlayers.get(0);
            double pot = calculatePot();
            winner.addChips(pot);
            System.out.println("\n" + winner.getName() + " wins by default! Pot: $" + pot);
            return;
        }

        // Evaluate hands
        Map<Player, Hand> hands = new HashMap<>();
        for (Player player : activePlayers) {
            List<Card> allCards = new ArrayList<>(player.getHoleCards());
            allCards.addAll(communityCards);
            Hand bestHand = findBestHand(allCards);
            hands.put(player, bestHand);
        }

        // Find winner
        Player winner = hands.keySet().stream()
                .max(Comparator.comparing(hands::get))
                .orElse(null);

        double pot = calculatePot();
        winner.addChips(pot);

        System.out.println("\n=== SHOWDOWN ===");
        for (Map.Entry<Player, Hand> entry : hands.entrySet()) {
            System.out.println(entry.getKey().getName() + ": " + entry.getValue());
        }
        System.out.println("\nWinner: " + winner.getName());
        System.out.println("Pot: $" + pot);
    }

    private Hand findBestHand(List<Card> cards) {
        Hand bestHand = null;
        for (int i = 0; i <= cards.size() - 5; i++) {
            for (int j = i + 1; j <= cards.size() - 4; j++) {
                for (int k = j + 1; k <= cards.size() - 3; k++) {
                    for (int l = k + 1; l <= cards.size() - 2; l++) {
                        for (int m = l + 1; m < cards.size(); m++) {
                            List<Card> hand = List.of(cards.get(i), cards.get(j), cards.get(k), cards.get(l), cards.get(m));
                            Hand h = new Hand(hand);
                            if (bestHand == null || h.compareTo(bestHand) > 0) {
                                bestHand = h;
                            }
                        }
                    }
                }
            }
        }
        return bestHand;
    }

    private double calculatePot() {
        return players.stream().mapToDouble(Player::getCurrentBet).sum();
    }

    private void resetPlayers() {
        for (Player player : players) {
            player.reset();
        }
    }

    private void endRound() {
        dealerIndex = (dealerIndex + 1) % players.size();
        System.out.println("\n--- ROUND RESULTS ---");
        for (Player player : players) {
            System.out.println(player);
        }
    }

    public void printGameState() {
        System.out.println("\n=== GAME STATE ===");
        for (Player player : players) {
            System.out.println(player);
        }
    }
}
