package model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Represent a deck of playing cards for the Blackjack game
 * */

public class Deck {
	public static final int CARDS_PER_DECK = 52;
	public static final int MIN_DECKS = 2;
	public static final int MAX_DECKS = 6;

	private final int numDecks;
	private List<Card> cards;
	
	/**
	 * Create a deck with the specified number of standard 52-card decks.
	 * @param numDecks The number of standard decks to include (between {@value #MIN_DECKS} and {@value #MAX_DECKS})
	 * @throws IllegalArgumentException if numDecks is outside the allowed range
	 * */
	public Deck(int numDecks) {
		if (numDecks < MIN_DECKS || numDecks > MAX_DECKS) {
			throw new IllegalArgumentException(
				"Number of decks must be between " + MIN_DECKS + " and " + MAX_DECKS + "."
			);
		}
		this.numDecks = numDecks;
		this.cards = new ArrayList<>();
		reset();
	}

	/**
	 * Populates the shoe with all cards from {@code numDecks} standard 52-card decks.
	 */
	private void initializeCards() {
		String[] suits = {"Hearts", "Diamonds", "Clubs", "Spades"};
		String[] values = {"A", "K", "Q", "J", "10", "9", "8", "7", "6",
				"5", "4", "3", "2"};

		for (int i = 0; i < numDecks; i++) {
			for (String suit : suits) {
				for (String value : values) {
					cards.add(new Card(suit, value));
				}
			}
		}
	}

	/**
	 * Recreates the full shoe with all {@code numDecks * 52} cards and shuffles it.
	 */
	public void reset() {
		cards.clear();
		initializeCards();
		shuffle();
	}

	/**
	 * Returns true when more than half of the shoe has been used.
	 * @return true if the shoe needs to be reshuffled before starting a new hand
	 */
	public boolean needsReshuffle() {
		int totalCards = getInitialSize();
		int usedCards = totalCards - cards.size();
		return usedCards > totalCards / 2;
	}

	/**
	 * Returns the total number of cards in a full shoe.
	 * @return initial card count ({@code numDecks * 52})
	 */
	public int getInitialSize() {
		return numDecks * CARDS_PER_DECK;
	}
	
	/**
	 * Shuffles the deck randomly
	 * */
	public void shuffle() {
		Collections.shuffle(cards);
	}
	
	/**
	 * Draws a card from the top of the deck.
	 * @return the draw card 
	 * @throws IllegalStateException if the deck is empty*/
	
	public Card takeOutCard() {
		if (cards.isEmpty()) {
			throw new IllegalStateException("The deck is empty!");
			/* non dovrei mai arrivare ad avere il mazzo vuoto
			 * perchè a metà mazzo lo ricreo*/
		}
		return cards.remove(0);
	}
	
	/**
	 * Return the number of cards in the deck
	 * @return cards in the deck
	 * */
	public int size() {
		return cards.size();
	}

	/**
	 * Return the configured number of standard 52-card decks.
	 * @return number of decks
	 */
	public int getNumDecks() {
		return numDecks;
	}
	
	
	
}
