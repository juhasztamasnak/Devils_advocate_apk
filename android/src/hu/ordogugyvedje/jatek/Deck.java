package hu.ordogugyvedje.jatek;

import java.util.ArrayList;
import java.util.Random;

final class Deck {
    static final String MIXED = "Vegyes";
    static final String EVERYDAY = "Hétköznapok";
    static final String MONEY = "Munka és pénz";
    static final String TECH = "Technológia és AI";
    static final String HUNGARY = "Magyarország";
    static final String STRONG = "Erős";
    static final String[] OPTIONS = {MIXED, EVERYDAY, MONEY, TECH, HUNGARY, STRONG};

    static final class Card {
        final String category;
        final String statement;

        Card(String category, String statement) {
            this.category = category;
            this.statement = statement;
        }
    }

    static final Card[] CARDS = {
        new Card(EVERYDAY, "Ha az esküvő miatt szállást kell foglalniuk, a vendégek adhassanak kisebb nászajándékot."),
        new Card(EVERYDAY, "Közös nyaraláson az fizessen többet a szállásért, aki a legjobb szobát kapja."),
        new Card(EVERYDAY, "Aki az utolsó pillanatban mondja le a közös programot, fizesse ki a rá eső, már lefoglalt részt."),
        new Card(MONEY, "Közös kasszánál mindenki a fizetése arányában szálljon be a közös költségekbe."),
        new Card(MONEY, "A kollégáknak joguk legyen tudni, mennyit keresnek az azonos munkakörben dolgozók."),
        new Card(MONEY, "Az otthoni munkavégzésről a dolgozó dönthessen, ha a feladatait teljesen el tudja látni távolról."),
        new Card(TECH, "Elfogadható AI-jal megíratni egy bocsánatkérést, ha az üzenet pontosan kifejezi, amit mondani szeretnénk."),
        new Card(TECH, "Nyilvánosan lehessen álnéven kommentelni, de a platform ellenőrizze minden kommentelő valódi személyazonosságát."),
        new Card(TECH, "Egy cég csak akkor utasíthasson el egy álláspályázatot, ha egy ember is átnézte az AI döntését."),
        new Card(HUNGARY, "A balatoni strandokra a helyieknek és a turistáknak is ingyenes legyen a belépés, a fenntartást pedig az önkormányzat fizesse."),
        new Card(HUNGARY, "Budapest belvárosában kapjanak elsőbbséget az utcai parkolásnál azok, akiknek ott van az állandó lakcímük."),
        new Card(HUNGARY, "A magyar falvakban akkor is maradjon személyes postai ügyintézés, ha kevés ügyfél használja."),
        new Card(STRONG, "A magánszemélyek fegyvertartása kivételes engedélyhez legyen kötve, akkor is, ha ez korlátozza az önvédelem lehetőségét."),
        new Card(STRONG, "A szándékos emberölés legsúlyosabb eseteiben a bíróság kiszabhasson halálbüntetést."),
        new Card(STRONG, "A törvény akkor is tilthassa egy kisebbség nyilvános megalázását, ha a megszólalás nem uszít erőszakra."),
        new Card(STRONG, "A terhesség megszakításáról az első harmadban kizárólag a várandós nő dönthessen."),
        new Card(STRONG, "Az állam háború idején behívhassa azokat is, akik lelkiismereti okból megtagadják a katonai szolgálatot."),
        new Card(STRONG, "Egy állami vezető akkor is megkegyelmezhessen egy elítéltnek, ha az áldozat családja ezt ellenzi."),
        new Card(STRONG, "Egy diktatúra vezető köztisztviselőit a rendszerváltás után akkor is ki lehessen zárni a közhivatalokból, ha személyesen nem követtek el bűncselekményt."),
        new Card(STRONG, "Egy döntésképes felnőtt kérhessen orvosi segítséget az élete befejezéséhez akkor is, ha súlyos, gyógyíthatatlan betegsége nem halálos.")
    };

    static int draw(String category, ArrayList<Integer> used, Random random) {
        ArrayList<Integer> eligible = new ArrayList<>();
        for (int i = 0; i < CARDS.length; i++) {
            String cardCategory = CARDS[i].category;
            boolean matches = MIXED.equals(category) ? !STRONG.equals(cardCategory) : category.equals(cardCategory);
            if (matches) {
                eligible.add(i);
            }
        }

        ArrayList<Integer> available = new ArrayList<>(eligible);
        available.removeAll(used);
        if (available.isEmpty()) {
            int last = used.get(used.size() - 1);
            used.removeAll(eligible);
            available.addAll(eligible);
            if (available.size() > 1) {
                available.remove(Integer.valueOf(last));
            }
        }
        int selected = available.get(random.nextInt(available.size()));
        used.add(selected);
        return selected;
    }

    private Deck() {}
}
