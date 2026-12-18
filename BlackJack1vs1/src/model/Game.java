package model;

import java.util.Scanner;

/**
 * Orchestrates the Blackjack game logic, managing the player, dealer, deck, and betting.
 */
public class Game {
    private final GameMode gameMode;
    private Deck deck;
    private UserPlayer player;
    private DealerCPU dealer;
    private BettingSystem bettingSystem;
    private int currentBet;
    private Scanner scanner;

    /**
     * Initializes a new Game in Classic mode (without betting/chips).
     * @param numDecks Number of 52-card decks to use (between {@value Deck#MIN_DECKS} and {@value Deck#MAX_DECKS})
     * @param playerName Custom name for the user player
     * @throws IllegalArgumentException if numDecks is outside the allowed range
     */
    public Game(int numDecks, String playerName) {
        this(numDecks, playerName, GameMode.CLASSIC, null);
    }

    /**
     * Initializes a new Game in Betting mode with the specified number of decks, initial chips and player's name.
     * @param numDecks Number of 52-card decks to use (between {@value Deck#MIN_DECKS} and {@value Deck#MAX_DECKS})
     * @param initialChips Starting amount of chips for the player
     * @param playerName Custom name for the user player
     * @throws IllegalArgumentException if numDecks is outside the allowed range
     */
    public Game(int numDecks, int initialChips, String playerName) {
        this(numDecks, playerName, GameMode.BETTING, new BettingSystem(initialChips));
    }

    private Game(int numDecks, String playerName, GameMode gameMode, BettingSystem bettingSystem) {
        this.deck = new Deck(numDecks);
        this.player = new UserPlayer(playerName);
        this.dealer = new DealerCPU();
        this.gameMode = gameMode;
        this.bettingSystem = bettingSystem;
        this.scanner = new Scanner(System.in);
    }

    /**
     * Returns the active game mode.
     * @return The current GameMode
     */
    public GameMode getGameMode() {
        return gameMode;
    }

    /**
     * Returns the number of cards currently remaining in the shoe.
     * @return remaining card count
     */
    public int getRemainingCards() {
        return deck.size();
    }

    Deck getDeck() {
        return deck;
    }

    private void reshuffleIfNeeded() {
        if (deck.needsReshuffle()) {
            deck.reset();
            System.out.println("More than half of the shoe used. Reshuffling all " + deck.getNumDecks() + " decks...");
        }
    }

    /**
     * Starts a new hand, ensuring the shoe is reshuffled if over half was used, and resetting players' hands.
     */
    public void startHand() {
        reshuffleIfNeeded();
        System.out.println("\n--- New Hand Starting ---");
        player.clearHand();
        dealer.clearHand();
    }

    /**
     * Completes the current hand and reshuffles the shoe if more than half of the cards have been used.
     */
    public void endHand() {
        reshuffleIfNeeded();
    }

    /**
     * Handles the betting phase when running in Betting mode.
     */
    public void placeBet() {
        if (gameMode != GameMode.BETTING) {
            return;
        }

        System.out.println("Current chips: " + bettingSystem.getChips());
        boolean validBet = false;
        
        while (!validBet) {
            try {
                System.out.print("Enter your bet: ");
                int amount = Integer.parseInt(scanner.nextLine());
                bettingSystem.placeBet(amount);
                this.currentBet = amount;
                validBet = true;
            } catch (IllegalArgumentException e) {
                System.out.println("Invalid bet: " + e.getMessage());
            } catch (Exception e) {
                System.out.println("Please enter a valid number.");
            }
        }
    }

    /**
     * Deals the first two cards to both player and dealer.
     */
    public void initialCards() {
        player.drawCard(deck.takeOutCard());
        dealer.drawCard(deck.takeOutCard());
        player.drawCard(deck.takeOutCard());
        dealer.drawCard(deck.takeOutCard());

        System.out.println("Cards dealt.");
        System.out.println("Player's hand: " + player.toString());
        
    }

    /**
     * Logic for the player's turn.
     */
    private void playerTurn() {
        while (player.calculateScore() < 21 && player.decideMove()) {
            player.drawCard(deck.takeOutCard());
            System.out.println("Player draws a card. New state: " + player.toString());
        }
    }

    /**
     * Logic for the dealer's turn.
     */
    public void dealerTurn() {
        System.out.println("Dealer's turn...");
        dealer.playTurn(deck);
        System.out.println("Dealer's final hand: " + dealer.toString());
    }

    /**
     * Determines the winner and updates the betting system.
     */
    public void winnerIs() {
        int playerScore = player.calculateScore();
        int dealerScore = dealer.calculateScore();

        System.out.println("\n--- Final Results ---");
        System.out.println("Player Score: " + playerScore);
        System.out.println("Dealer Score: " + dealerScore);

        if (playerScore > 21) {
            System.out.println("Player Busts! Dealer wins.");
        } else if (dealerScore > 21 || playerScore > dealerScore) {
            System.out.println("Player wins!");
            if (gameMode == GameMode.BETTING) {
                bettingSystem.win(currentBet * 2);
            }
        } else if (playerScore < dealerScore) {
            System.out.println("Dealer wins.");
        } else {
            if (gameMode == GameMode.BETTING) {
                System.out.println("It's a Tie (Push). Bet returned.");
                bettingSystem.win(currentBet);
            } else {
                System.out.println("It's a Tie (Push).");
            }
        }
    }

    /**
     * Asks if the player wants to play another hand.
     * @return true if yes, false if no or out of chips in Betting mode
     */
    private boolean nextHand() {
        if (gameMode == GameMode.BETTING && bettingSystem.getChips() <= 0) {
            System.out.println("You are out of chips! Game Over.");
            return false;
        }
        
        System.out.print("Do you want to play another hand? (Y/N): ");
        String choice = scanner.nextLine().trim().toUpperCase();
        return choice.equals("Y");
    }

    /**
     * Main game loop to run the game in console mode.
     */
    public void play() {
        boolean keepPlaying = true;
        while (keepPlaying) {
            startHand();
            if (gameMode == GameMode.BETTING) {
                placeBet();
            }
            initialCards();
            
            playerTurn();
            
            if (player.calculateScore() <= 21) {
                dealerTurn();
            }
            
            winnerIs();
            endHand();
            keepPlaying = nextHand();
        }
        System.out.println("Thanks for playing!");
    }
}