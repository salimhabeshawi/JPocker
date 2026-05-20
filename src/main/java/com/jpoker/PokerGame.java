package com.jpoker;

import com.jpoker.model.Player;
import com.jpoker.game.TexasHoldem;
import java.util.*;

/**
 * Main entry point for the JPoker application.
 */
public class PokerGame {
    public static void main(String[] args) {
        System.out.println("╔════════════════════════════════════╗");
        System.out.println("║   WELCOME TO JPOKER - Texas Hold'em║");
        System.out.println("╚════════════════════════════════════╝\n");

        List<Player> players = new ArrayList<>();
        
        // Create players
        players.add(new Player("Alice", 1000));
        players.add(new Player("Bob", 1000));
        players.add(new Player("Charlie", 1000));

        // Create game with 0.5 small blind and 1.0 big blind
        TexasHoldem game = new TexasHoldem(players, 0.5, 1.0);

        Scanner scanner = new Scanner(System.in);
        boolean playing = true;

        while (playing) {
            game.playRound();
            game.printGameState();

            // Check if game should continue
            long activePlayers = players.stream()
                    .filter(p -> p.getChips() > 0)
                    .count();

            if (activePlayers <= 1) {
                System.out.println("\nGame over! " + players.stream()
                        .filter(p -> p.getChips() > 0)
                        .findFirst()
                        .orElse(players.get(0)).getName() + " is the winner!");
                break;
            }

            System.out.print("\nPlay another round? (yes/no): ");
            String response = scanner.nextLine().trim().toLowerCase();
            if (!response.equals("yes") && !response.equals("y")) {
                playing = false;
            }
        }

        System.out.println("\nThanks for playing JPoker!");
        scanner.close();
    }
}
