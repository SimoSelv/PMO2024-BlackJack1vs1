package main;

import model.Game;
import model.GameMode;
import java.util.Scanner;

/**
 * Main entry point for the console-based Blackjack 1vs1 game.
 * Dynamically requests player preferences upon startup.
 */
public class Main {

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        System.out.println("=================================");
        System.out.println("   WELCOME TO BLACKJACK 1VS1     ");
        System.out.println("=================================\n");

        // 1. Richiesta del nome
        System.out.print("Enter your name: ");
        String playerName = scanner.nextLine().trim();
        if (playerName.isEmpty()) {
            playerName = "Player";
        }

        // 2. Scelta della modalità di gioco
        GameMode gameMode = GameMode.CLASSIC; // Valore di fallback
        System.out.println("Select game mode:");
        System.out.println("1 - Classic mode (no chips, endless hands)");
        System.out.println("2 - Betting mode (play with chips)");
        System.out.print("Enter your choice (1 or 2, default 1): ");
        String modeInput = scanner.nextLine().trim();
        if (!modeInput.isEmpty()) {
            if (modeInput.equals("1")) {
                gameMode = GameMode.CLASSIC;
            } else if (modeInput.equals("2")) {
                gameMode = GameMode.BETTING;
            } else {
                System.out.println("Invalid choice. Defaulting to Classic mode.");
            }
        }

        // 3. Richiesta delle fiches iniziali (solo in modalità scommesse)
        int initialChips = 500; // Valore di fallback
        if (gameMode == GameMode.BETTING) {
            System.out.print("Enter starting chips (default 500): ");
            String chipsInput = scanner.nextLine().trim();
            if (!chipsInput.isEmpty()) {
                try {
                    initialChips = Integer.parseInt(chipsInput);
                    if (initialChips <= 0) {
                        System.out.println("Chips must be positive. Defaulting to 500.");
                        initialChips = 500;
                    }
                } catch (NumberFormatException e) {
                    System.out.println("Invalid number. Defaulting to 500 chips.");
                }
            }
        }

        // 4. Richiesta del numero di mazzi
        int numDecks = 1; // Valore di fallback
        System.out.print("Enter number of decks (1 to 6, default 1): ");
        String decksInput = scanner.nextLine().trim();
        if (!decksInput.isEmpty()) {
            try {
                numDecks = Integer.parseInt(decksInput);
                if (numDecks < 1 || numDecks > 6) {
                    System.out.println("Number of decks must be between 1 and 6. Defaulting to 1.");
                    numDecks = 1;
                }
            } catch (NumberFormatException e) {
                System.out.println("Invalid number. Defaulting to 1 deck.");
            }
        }

        System.out.println("\n---------------------------------");
        Game blackjack;
        if (gameMode == GameMode.BETTING) {
            System.out.println("Initializing Betting mode for " + playerName + " with " + initialChips + " chips and " + numDecks + " deck(s)...");
            blackjack = new Game(numDecks, initialChips, playerName);
        } else {
            System.out.println("Initializing Classic mode for " + playerName + " with " + numDecks + " deck(s)...");
            blackjack = new Game(numDecks, playerName);
        }
        System.out.println("---------------------------------\n");

        // Avvio del loop di gioco
        blackjack.play();
        
        scanner.close();
    }
}