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
        int a = pick(random, -1), b = pick(random, a);
        int biasA = 2 * proCount[a] - played[a];
        int biasB = 2 * proCount[b] - played[b];
        // Still random, but favour the player with fewer PRO appearances.
        double proChance = biasA == biasB ? .5 : biasA < biasB ? .75 : .25;
        return random.nextDouble() < proChance ? new int[]{a,b} : new int[]{b,a};
    }

    private int pick(Random random, int excluded) {
        int threshold = (names.size() + 1) / 2;
        int oldest = -1;
        ArrayList<Integer> urgent = new ArrayList<>();
        for (int i = 0; i < names.size(); i++) {
            if (i == excluded) continue;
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
            if (i == excluded) continue;
            weights[i] = (1.0 + rounds - lastRound[i]) / (1.0 + played[i] - min);
            total += weights[i];
        }
        double target = random.nextDouble() * total;
        for (int i = 0; i < names.size(); i++) {
            if (i == excluded) continue;
            target -= weights[i];
            if (target < 0) return i;
        }
        throw new AssertionError("Invalid draw");
    }

    void accept(int pro, int contra) {
        if (pro == contra) throw new IllegalArgumentException("Same player");
        rounds++;
        played[pro]++; played[contra]++; proCount[pro]++;
        lastRound[pro] = rounds; lastRound[contra] = rounds;
    }
}
