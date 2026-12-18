
package model;

import static org.junit.jupiter.api.Assertions.*;

import java.util.HashMap;
import java.util.Map;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;

/**
 * Unit tests for the Deck class
 */
class DeckTest {
	private Deck deck;
	
	/**
	 * Create a minimum-size multi-deck shoe (2 decks = 104 cards)
	 */
	@BeforeEach
	void createStdDeck() {
		deck = new Deck(Deck.MIN_DECKS);
	}
	

	/**
	 * Test method for {@link model.Deck#Deck(int)}.
	 * Test the size and configured deck count
	 */
	@Test
	void testDeckSize() {
		assertEquals(52 * Deck.MIN_DECKS, deck.size(), "Deck should start with 104 cards");
		assertEquals(Deck.MIN_DECKS, deck.getNumDecks(), "Deck should report configured number of decks");
	}
	/**
	 * Verifies that the given deck contains every expected card exactly {@code expectedNumDecks} times.
	 */
	private void assertFullShoeComposition(Deck targetDeck, int expectedNumDecks) {
		Map<String, Integer> cardCount = new HashMap<>();
		String[] suits = {"Hearts", "Diamonds", "Clubs", "Spades"};
		String[] values = {"A", "K", "Q", "J", "10", "9", "8", "7", "6",
				"5", "4", "3", "2"};

		for (String suit : suits) {
			for (String value : values) {
				cardCount.put(value + " of " + suit, 0);
			}
		}

		while (targetDeck.size() > 0) {
			Card drawnCard = targetDeck.takeOutCard();
			String cardKey = drawnCard.toString();
			assertTrue(cardCount.containsKey(cardKey), "Unexpected card in deck: " + cardKey);
			cardCount.put(cardKey, cardCount.get(cardKey) + 1);
		}

		for (String key : cardCount.keySet()) {
			assertEquals(expectedNumDecks, cardCount.get(key), "Card count mismatch for: " + key);
		}
	}

	/**
	 * Test method for {@link model.Deck#Deck(int)}.
	 * Test the composition
	 */
	@Test
	void testDeckComposition() {
		assertFullShoeComposition(deck, Deck.MIN_DECKS);
	}

	/**
	 * Test method for {@link model.Deck#shuffle()}.
	 */
	@Test
	void testShuffle() {
		Deck testDeck = new Deck(Deck.MIN_DECKS);
		deck.shuffle();
		testDeck.shuffle();
		assertNotEquals(deck.takeOutCard(), testDeck.takeOutCard(),
				"Shuffled decks should not be in the same order");
	}

	/**
	 * Test method for {@link model.Deck#takeOutCard()}.
	 */
	@Test
	void testTakeOutCard() {
		int totalCards = 52 * Deck.MIN_DECKS;
		int counter = 0;
		for (int i = 0; i < totalCards; i++) {
			deck.takeOutCard();
			counter++;
		}
		assertEquals(totalCards, counter, "The deck should be empty after all cards are drawn");
		Exception exception =
				assertThrows(IllegalStateException.class, () -> deck.takeOutCard());
				assertEquals(exception.getMessage(), "The deck is empty!");
	}

	/**
	 * Test validation of numDecks outside the allowed 2-6 range.
	 */
	@Test
	void testInvalidNumDecksThrows() {
		assertThrows(IllegalArgumentException.class, () -> new Deck(0));
		assertThrows(IllegalArgumentException.class, () -> new Deck(-1));
		assertThrows(IllegalArgumentException.class, () -> new Deck(1));
		assertThrows(IllegalArgumentException.class, () -> new Deck(Deck.MAX_DECKS + 1));
	}

	/**
	 * Test maximum allowed deck count (6 decks = 312 cards).
	 */
	@Test
	void testMaxDecksAllowed() {
		Deck sixDecks = new Deck(Deck.MAX_DECKS);
		assertEquals(Deck.MAX_DECKS, sixDecks.getNumDecks());
		assertEquals(52 * Deck.MAX_DECKS, sixDecks.size());
	}

	/**
	 * Test that needsReshuffle becomes true only when more than half of the shoe has been used.
	 */
	@Test
	void testNeedsReshuffleThreshold() {
		int halfCards = deck.getInitialSize() / 2;
		for (int i = 0; i < halfCards; i++) {
			deck.takeOutCard();
		}
		assertFalse(deck.needsReshuffle(), "Exactly half used should not trigger reshuffle yet");

		deck.takeOutCard();
		assertTrue(deck.needsReshuffle(), "More than half used should trigger reshuffle");
	}

	/**
	 * Test that reset restores all expected cards after drawing more than half of the shoe.
	 */
	@Test
	void testResetRestoresAllCards() {
		for (int i = 0; i < 60; i++) {
			deck.takeOutCard();
		}
		assertTrue(deck.needsReshuffle());

		deck.reset();

		assertFalse(deck.needsReshuffle());
		assertEquals(Deck.CARDS_PER_DECK * Deck.MIN_DECKS, deck.size());
		assertFullShoeComposition(deck, Deck.MIN_DECKS);
	}

}
