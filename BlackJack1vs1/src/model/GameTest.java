package model;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;

/**
 * Unit tests for the Game class.
 * Focuses on testing user input handling and game flow initialization.
 */
class GameTest {
    
    private final InputStream systemIn = System.in;

    @BeforeEach
    void setUp() {
        System.out.println("_____________");
    }

    @AfterEach
    void restoreSystemIn() {
        System.setIn(systemIn);
    }

    /**
     * Helper to simulate console input
     */
    private void provideInput(String data) {
        System.out.println("Simulating User Input: " + data.replace("\n", " [ENTER] "));
        System.setIn(new ByteArrayInputStream(data.getBytes()));
    }

    @Test
    void testGameInitialization() {
        System.out.println("TEST: Game Initialization (Betting mode)");
        Game game = new Game(2, 500, "Simona");
        
        assertNotNull(game, "Game object should be successfully created");
        assertEquals(GameMode.BETTING, game.getGameMode(), "3-arg constructor should set BETTING mode");
        System.out.println("Game initialized successfully.");
    }

    @Test
    void testClassicGameInitialization() {
        System.out.println("TEST: Classic Game Initialization");
        Game game = new Game(2, "Simona");

        assertNotNull(game, "Classic Game object should be successfully created");
        assertEquals(GameMode.CLASSIC, game.getGameMode(), "2-arg constructor should set CLASSIC mode");
    }

    @Test
    void testSingleDeckRejected() {
        System.out.println("TEST: Single deck rejected in Game constructors");
        assertThrows(IllegalArgumentException.class, () -> new Game(1, "Simona"));
        assertThrows(IllegalArgumentException.class, () -> new Game(1, 500, "Simona"));
    }

    @Test
    void testPlaceBetSkippedInClassicMode() {
        System.out.println("TEST: placeBet skipped in Classic mode");
        Game game = new Game(2, "Simona");
        assertDoesNotThrow(() -> game.placeBet(), "placeBet should be a no-op in Classic mode");
    }

    @Test
    void testClassicModeFlowAndWinnerIs() {
        System.out.println("TEST: Classic mode flow and winnerIs without betting");
        Game game = new Game(2, "Simona");
        assertDoesNotThrow(() -> {
            game.startHand();
            game.placeBet();
            game.initialCards();
            game.dealerTurn();
            game.winnerIs();
        }, "Classic mode hand flow should complete without betting");
    }

    @Test
    void testPlaceBetValid() {
        System.out.println("TEST: placeBet with valid amount");
        provideInput("50\n");
        Game game = new Game(2, 500, "Simona");
        assertDoesNotThrow(() -> game.placeBet(), "placeBet should complete successfully with valid input");
    }

    @Test
    void testPlaceBetInvalidThenValid() {
        System.out.println("TEST: placeBet with text, over-budget bet, then valid bet");
        provideInput("test\n1000\n100\n");
        
        Game game = new Game(2, 500, "Simona");
        
        assertDoesNotThrow(() -> game.placeBet(), "placeBet should recover from invalid inputs and accept the valid one");
    }

    @Test
    void testNoReshuffleMidHandAndReshufflesAtEndHandWithAllCards() {
        System.out.println("TEST: Reshuffle occurs at endHand when > half deck used, with all cards restored");
        Game game = new Game(2, "Simona");
        int fullSize = Deck.CARDS_PER_DECK * 2;

        game.startHand();
        for (int i = 0; i < 53; i++) {
            game.getDeck().takeOutCard();
        }
        assertEquals(51, game.getRemainingCards(), "Shoe should not reshuffle mid-hand");
        assertTrue(game.getDeck().needsReshuffle());

        game.initialCards();
        game.dealerTurn();
        game.winnerIs();
        assertTrue(game.getRemainingCards() < 51, "Hand must finish before reshuffling");

        game.endHand();
        assertEquals(fullSize, game.getRemainingCards(), "endHand should restore full 2-deck shoe");
        assertFalse(game.getDeck().needsReshuffle());

        Map<String, Integer> cardCount = new HashMap<>();
        String[] suits = {"Hearts", "Diamonds", "Clubs", "Spades"};
        String[] values = {"A", "K", "Q", "J", "10", "9", "8", "7", "6", "5", "4", "3", "2"};
        for (String suit : suits) {
            for (String value : values) {
                cardCount.put(value + " of " + suit, 0);
            }
        }
        while (game.getDeck().size() > 0) {
            String key = game.getDeck().takeOutCard().toString();
            assertTrue(cardCount.containsKey(key), "Unexpected card: " + key);
            cardCount.put(key, cardCount.get(key) + 1);
        }
        for (String key : cardCount.keySet()) {
            assertEquals(2, cardCount.get(key), "Missing or extra card after reshuffle: " + key);
        }
    }

    @Test
    void testNoReshuffleAtEndHandWhenHalfOrLessUsed() {
        System.out.println("TEST: No reshuffle when exactly half of the shoe is used");
        Game game = new Game(2, "Simona");
        game.startHand();
        for (int i = 0; i < 52; i++) {
            game.getDeck().takeOutCard();
        }

        game.endHand();
        assertEquals(52, game.getRemainingCards(), "Shoe should not reshuffle when <= half is used");
    }

    @Test
    void testStartHandNeverStartsWithOverHalfUsed() {
        System.out.println("TEST: startHand ensures shoe is reshuffled if > half was already used");
        Game game = new Game(2, "Simona");
        for (int i = 0; i < 53; i++) {
            game.getDeck().takeOutCard();
        }

        game.startHand();
        assertEquals(Deck.CARDS_PER_DECK * 2, game.getRemainingCards(), "New hand must not start with > half shoe used");
        assertFalse(game.getDeck().needsReshuffle());
    }
}