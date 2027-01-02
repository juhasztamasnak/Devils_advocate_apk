package hu.ordogugyvedje.jatek;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.Random;
import java.util.Set;

public class DeckTest {
    private static void check(boolean value, String message) {
        if (!value) throw new AssertionError(message);
    }

    public static void main(String[] args) {
        check(Deck.CARDS.length == 330, "Expected 330 cards");
        check(Deck.OPTIONS.length == 12, "Expected 12 options including Mixed");
        Set<String> statements = new HashSet<>();
        for (Deck.Card card : Deck.CARDS) {
            check(!card.statement.trim().isEmpty(), "Empty card");
            check(statements.add(card.statement), "Duplicate: " + card.statement);
        }
        for (String category : Deck.OPTIONS) {
            boolean mixed = Deck.MIXED.equals(category);
            int size = mixed ? 300 : 30;
            ArrayList<Integer> used = new ArrayList<>();
            Set<Integer> drawn = new HashSet<>();
            Random random = new Random(23);
            int last = -1;
            for (int i = 0; i < size; i++) {
                last = Deck.draw(category, used, random);
                String actual = Deck.CARDS[last].category;
                check(mixed ? !Deck.STRONG.equals(actual) : category.equals(actual), "Incorrect category");
                check(drawn.add(last), "Repeated before exhaustion");
            }
            int next = Deck.draw(category, used, random);
            check(next != last, "Immediate repetition after reset");
        }
        System.out.println("PASS: 330 unique cards, all categories and mixed draws.");
        ArrayList<Integer> seen = new ArrayList<>();
        Random rng = new Random(11);
        for (int i=0; i<300; i++) {
            seen = Deck.decode(Deck.encode(seen));
            Deck.draw(Deck.MIXED, seen, rng, true);
            check(seen.size() == i+1, "Persistent mixed pool");
        }
        int strong = Deck.draw(Deck.STRONG, seen, rng, true);
        String saved = Deck.encode(seen);
        Deck.draw(Deck.FOOD, seen, rng, false);
        check(saved.equals(Deck.encode(seen)), "Paused protection");
        Deck.clearCategory(seen, Deck.FOOD);
        check(seen.size()==271 && seen.contains(strong), "Selective reset");
        int fresh = Deck.draw(Deck.MIXED, seen, rng, true);
        check(Deck.CARDS[fresh].category.equals(Deck.FOOD), "Shared pool");
        check(Deck.decode("unknown\n"+Deck.encode(seen)).equals(seen), "Restore order");
        System.out.println("PASS: saved history, mixed mode, selective reset and disabled protection.");
    }
}
