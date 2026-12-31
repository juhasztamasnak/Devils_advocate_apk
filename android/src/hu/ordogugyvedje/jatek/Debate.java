package hu.ordogugyvedje.jatek;

import java.io.Serializable;
import java.util.*;

final class Debate implements Serializable {
    private static final long serialVersionUID = 1L;
    static final String[] TASKS = {
        "Építsd be az érvelésedbe a „kávészünet” szót.",
        "Hasonlítsd a helyzetet egy vasárnapi családi ebédhez.",
        "Kezdj egy mondatot így: „Ha őszinték vagyunk…”",
        "Sorolj fel három érvet, az ujjaidon számolva.",
        "Idézz egy magyar közmondást az álláspontod mellett.",
        "Használd a „fordítva is igaz” kifejezést.",
        "Mondj egy példát, amelyben szerepel egy macska.",
        "Kérdezd meg, mit tenne ebben a helyzetben egy gyerek.",
        "Építs be egy időjárással kapcsolatos hasonlatot.",
        "Ejtsd ki kétszer a „pontosan” szót egy megszólaláson belül.",
        "Hivatkozz egy képzeletbeli szomszédra.",
        "Nevezz meg egy magyar várost az érvelésedben.",
        "Mondj egy lehetséges ellenérvet, majd azonnal cáfold meg.",
        "Tegyél fel két kérdést közvetlenül egymás után.",
        "Használd a „húsz év múlva” kifejezést.",
        "Zárd az érvelésedet egy kérdéssel.",
        "Magyarázd el az álláspontodat egy sportpéldával.",
        "Említs meg egy közlekedési eszközt és egy napszakot egy mondatban."
    };
    final int[] slots;
    final String[] tasks;
    final boolean[] bonus;
    int delivered, reviewed;
    boolean preparing, credited;
    long prepEnd;

    Debate(int[] players, boolean secret, Random random) {
        slots = players.clone();
        preparing = slots.length > 2;
        ArrayList<String> pool = new ArrayList<>(Arrays.asList(TASKS));
        Collections.shuffle(pool, random);
        tasks = secret ? pool.subList(0, slots.length).toArray(new String[0]) : new String[0];
        bonus = new boolean[tasks.length];
    }
    boolean contains(int id) {
        for (int slot : slots) if (slot == id) return true;
        return false;
    }
    int speaker(int turn) { return slots[turn % slots.length]; }
    int turns(int length) { return slots.length * (slots.length == 2 ? length : length - 1); }
    void credit(Party party, int side) {
        if (credited) return;
        credited = true;
        for (int i = side; i < slots.length; i += 2) party.scores[slots[i]]++;
    }
    void review(Party party, int index, boolean earned) {
        if (!credited || index != reviewed || reviewed >= tasks.length) return;
        bonus[index] = earned;
        if (earned) party.scores[slots[index]]++;
        reviewed++;
    }
}

