package hu.ordogugyvedje.jatek;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Random;

/** A draw is only recorded once the players accept it. */
final class Party implements Serializable {
    private static final long serialVersionUID = 1L;
    final ArrayList<String> names;
    final int[] played, proCount, lastRound, scores;
    int rounds;

    Party(ArrayList<String> names) {
        this.names = new ArrayList<>(names);
        int n = names.size();
        played = new int[n]; proCount = new int[n];
        lastRound = new int[n]; scores = new int[n];
    }

    int[] draw(Random random) {
        return draw(random, 1);
    }

    int[] draw(Random random, int size) {
        if (size < 1 || size > 3 || size * 2 > names.size()) throw new IllegalArgumentException();
        boolean[] taken = new boolean[names.size()];
        int[] slots = new int[size * 2];
        for (int i = 0; i < slots.length; i += 2) {
            int a = pick(random, taken);
            taken[a] = true;
            int b = pick(random, taken);
            taken[b] = true;
            int biasA = 2 * proCount[a] - played[a];
            int biasB = 2 * proCount[b] - played[b];
            // Still random, but favour the player with fewer PRO appearances.
            double proChance = biasA == biasB ? .5 : biasA < biasB ? .75 : .25;
            boolean aPro = random.nextDouble() < proChance;
            slots[i] = aPro ? a : b;
            slots[i + 1] = aPro ? b : a;
        }
        return slots;
    }

    private int pick(Random random, boolean[] taken) {
        int threshold = (names.size() + 1) / 2;
        int oldest = -1;
        ArrayList<Integer> urgent = new ArrayList<>();
        for (int i = 0; i < names.size(); i++) {
            if (taken[i]) continue;
            int missed = rounds - lastRound[i];
            if (missed < threshold) continue;
            if (missed > oldest) { urgent.clear(); oldest = missed; }
            if (missed == oldest) urgent.add(i);
        }
        if (!urgent.isEmpty()) return urgent.get(random.nextInt(urgent.size()));
        int min = Integer.MAX_VALUE;
        for (int i = 0; i < names.size(); i++) min = Math.min(min, played[i]);
        double total = 0;
        double[] weights = new double[names.size()];
        for (int i = 0; i < names.size(); i++) {
            if (taken[i]) continue;
            weights[i] = (1.0 + rounds - lastRound[i]) / (1.0 + played[i] - min);
            total += weights[i];
        }
        double target = random.nextDouble() * total;
        for (int i = 0; i < names.size(); i++) {
            if (taken[i]) continue;
            target -= weights[i];
            if (target < 0) return i;
        }
        throw new AssertionError("Invalid draw");
    }

    void accept(int pro, int contra) {
        accept(new int[]{pro, contra});
    }

    void accept(int[] slots) {
        boolean[] seen = new boolean[names.size()];
        for (int id : slots) {
            if (seen[id]) throw new IllegalArgumentException("Same player");
            seen[id] = true;
        }
        rounds++;
        for (int i = 0; i < slots.length; i++) {
            int id = slots[i];
            played[id]++;
            if (i % 2 == 0) proCount[id]++;
            lastRound[id] = rounds;
        }
    }
}

