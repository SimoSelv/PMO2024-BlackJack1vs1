package model;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.io.ByteArrayInputStream;
import java.io.InputStream;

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
        Game game = new Game(1, 500, "Simona");
        
        assertNotNull(game, "Game object should be successfully created");
        assertEquals(GameMode.BETTING, game.getGameMode(), "3-arg constructor should set BETTING mode");
        System.out.println("Game initialized successfully.");
    }

    @Test
    void testClassicGameInitialization() {
        System.out.println("TEST: Classic Game Initialization");
        Game game = new Game(1, "Simona");

        assertNotNull(game, "Classic Game object should be successfully created");
        assertEquals(GameMode.CLASSIC, game.getGameMode(), "2-arg constructor should set CLASSIC mode");
    }

    @Test
    void testPlaceBetSkippedInClassicMode() {
        System.out.println("TEST: placeBet skipped in Classic mode");
        Game game = new Game(1, "Simona");
        assertDoesNotThrow(() -> game.placeBet(), "placeBet should be a no-op in Classic mode");
    }

    @Test
    void testClassicModeFlowAndWinnerIs() {
        System.out.println("TEST: Classic mode flow and winnerIs without betting");
        Game game = new Game(1, "Simona");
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
        Game game = new Game(1, 500, "Simona");
        assertDoesNotThrow(() -> game.placeBet(), "placeBet should complete successfully with valid input");
    }

    @Test
    void testPlaceBetInvalidThenValid() {
        System.out.println("TEST: placeBet with text, over-budget bet, then valid bet");
        provideInput("test\n1000\n100\n");
        
        Game game = new Game(1, 500, "Simona");
        
        assertDoesNotThrow(() -> game.placeBet(), "placeBet should recover from invalid inputs and accept the valid one");
    }
}