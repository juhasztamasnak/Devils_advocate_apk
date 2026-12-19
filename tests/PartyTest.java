package hu.ordogugyvedje.jatek;

import java.util.ArrayList;
import java.util.Random;

public final class PartyTest {
    public static void main(String[] args) {
        boolean consecutive = false;
        for (int n = 2; n <= 20; n++) {
            for (int seed = 0; seed < 80; seed++) {
                ArrayList<String> names = new ArrayList<>();
                for (int i = 0; i < n; i++) names.add("Player " + i);
                Party p = new Party(names);
                Random rng = new Random(seed);
                int maxGap = (n+1)/2 + (n+1)/2;
                for (int r = 0; r < 200; r++) {
                    int[] pair = p.draw(rng);
                    if (pair[0] == pair[1] || p.rounds != r) throw new AssertionError("Invalid pending draw");
                    if (n > 2 && r > 0 && p.lastRound[pair[0]] == r) consecutive = true;
                    p.accept(pair[0], pair[1]);
                    for (int i = 0; i < n; i++) {
                        if (p.rounds - p.lastRound[i] > maxGap) throw new AssertionError("Starvation at " + n);
                    }
                }
                int total = 0;
                for (int played : p.played) total += played;
                if (total != 400) throw new AssertionError("Incorrect count");
            }
        }
        if (!consecutive) throw new AssertionError("Draw is too rigid");
        if (!Narration.asset("abc").equals("narration/ba7816bf8f01cfea414140de5dae2223b00361a396177a9cb410ff61f20015ad.mp3"))
            throw new AssertionError("Wrong audio filename");
        System.out.println("Party + narration tests passed (304,000 rounds)");
    }
}
