package hu.ordogugyvedje.jatek;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.Insets;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.media.AudioManager;
import android.media.ToneGenerator;
import android.media.MediaPlayer;
import android.content.res.AssetFileDescriptor;
import android.widget.Switch;
import android.widget.Toast;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.text.TextUtils;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.WindowInsets;
import android.view.WindowManager;
import android.view.inputmethod.InputMethodManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.Locale;
import java.util.Random;

public final class MainActivity extends Activity {
    private static final int BACKGROUND = 0xff100e12, PANEL = 0xff25191d, BORDER = 0xff795844;
    private static final int TEXT = 0xfffff1d9, MUTED = 0xffdbc8b9, ACCENT = 0xffedc789;
    private static final int TEAL = 0xff85dadd, CORAL = 0xffff8877;
    private static final long TURN_MS = 30_000;
    private static final int NO_WINNER = -1;
    private static final int PRO = 0;
    private static final int CONTRA = 1;

    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Random random = new Random();
    private ArrayList<Integer> used = new ArrayList<>();
    private android.content.SharedPreferences history;
    private final Runnable tick = this::updateTimer;
    private ScrollView scroll;
    private LinearLayout page;
    private EditText rosterInput;
    private String roster = "";
    private Party party;
    private Debate debate;
    private int size = 1;
    private boolean secret, revealed;
    private final Runnable prepTick = this::refreshPrep;
    private TextView prepClock;
    private boolean preview, autoNarrate;
    private MediaPlayer narration;


    private TextView topTimer;
    private TextView bottomTimer;
    private Button topAction;
    private Button bottomAction;
    private ToneGenerator tone;

    private int category;
    private int turnsPerPlayer = 2;
    private int card = -1;
    private int turn;
    private long deadline;
    private boolean turnFinished;

    private int judgeCount = 1;
    private int proVotes;
    private int contraVotes;
    private boolean ballotOpen;
    private int winner = NO_WINNER;

    @Override
    public void onCreate(Bundle state) {
        super.onCreate(state);
        history = getSharedPreferences("cards", MODE_PRIVATE);
        used = Deck.decode(history.getString("seen", ""));
        getWindow().setStatusBarColor(BACKGROUND);
        getWindow().setNavigationBarColor(BACKGROUND);
        if (android.os.Build.VERSION.SDK_INT >= 30) {
            getWindow().setDecorFitsSystemWindows(false);
        }
        setVolumeControlStream(AudioManager.STREAM_MUSIC);
        if (state != null) {
            size = state.getInt("size", 1);
            secret = state.getBoolean("secret");
            debate = (Debate) state.getSerializable("debate");
            category = state.getInt("category");
            turnsPerPlayer = state.getInt("turns", 2);
            card = state.getInt("card", -1);
            turn = state.getInt("turn");
            deadline = state.getLong("deadline");
            turnFinished = state.getBoolean("turnFinished");
            roster = state.getString("roster", "");
            party = (Party) state.getSerializable("party");
            preview = state.getBoolean("preview");
            autoNarrate = state.getBoolean("autoNarrate");
            judgeCount = state.getInt("judgeCount", 1);
            proVotes = state.getInt("proVotes");
            contraVotes = state.getInt("contraVotes");
            ballotOpen = state.getBoolean("ballotOpen");
            winner = state.getInt("winner", NO_WINNER);
        }
        try {
            tone = new ToneGenerator(AudioManager.STREAM_MUSIC, 85);
        } catch (RuntimeException unavailable) {
            // The on-screen end-of-turn indication is always available.
        }
        render();
    }

    @Override
    protected void onSaveInstanceState(Bundle state) {
        saveSetup();
        state.putInt("size", size);
        state.putBoolean("secret", secret);
        state.putSerializable("debate", debate);
        state.putInt("category", category);
        state.putInt("turns", turnsPerPlayer);
        state.putInt("card", card);
        state.putInt("turn", turn);
        state.putLong("deadline", deadline);
        state.putBoolean("turnFinished", turnFinished);
        state.putString("roster", roster);
        state.putSerializable("party", party);
        state.putBoolean("preview", preview);
        state.putBoolean("autoNarrate", autoNarrate);
        state.putInt("judgeCount", judgeCount);
        state.putInt("proVotes", proVotes);
        state.putInt("contraVotes", contraVotes);
        state.putBoolean("ballotOpen", ballotOpen);
        state.putInt("winner", winner);
        super.onSaveInstanceState(state);
    }

    @Override
    protected void onDestroy() {
        handler.removeCallbacks(tick);
        handler.removeCallbacks(prepTick);
        if (tone != null) {
            tone.release();
        }
        stopNarration();
        super.onDestroy();
    }

    @Override
    public void onBackPressed() {
        if (card < 0) super.onBackPressed();
        else confirmNewGame();
    }

    @Override
    protected void onStop() {
        stopNarration();
        super.onStop();
    }

    @Override
    protected void onPause() {
        if (revealed) {
            revealed = false;
            render();
        }
        super.onPause();
    }

    private void saveSetup() {
        if (card < 0 && rosterInput != null) roster = rosterInput.getText().toString();
    }

    private void confirmNewGame() {
        new AlertDialog.Builder(this)
            .setTitle("Új játékot indítotok?")
            .setMessage("A pontok és a szereposztások törlődnek. A kártyaelőzmények megmaradnak.")
            .setNegativeButton("Folytatjuk", null)
            .setPositiveButton("Új játék", (dialog, which) -> returnToSetup())
            .show();
    }

    private void render() {
        handler.removeCallbacks(tick);
        handler.removeCallbacks(prepTick);
        boolean dealing = card >= 0 && !preview && debate.delivered < debate.tasks.length;
        boolean prep = card >= 0 && !preview && !dealing && debate.preparing;
        if (dealing) getWindow().addFlags(WindowManager.LayoutParams.FLAG_SECURE);
        else getWindow().clearFlags(WindowManager.LayoutParams.FLAG_SECURE);
        if (card >= 0 && !preview && !dealing && !prep && turn < debate.turns(turnsPerPlayer)) {
            getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
            renderTurn();
            return;
        }
        getWindow().clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        scroll.setBackground(new Stage());
        applyInsets(scroll, false);
        page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        page.setPadding(dp(18), dp(16), dp(18), dp(22));
        page.setGravity(Gravity.CENTER_VERTICAL);
        page.setFocusableInTouchMode(true);
        scroll.addView(page);
        setContentView(scroll);
        page.addView(new Stage.Seal(this), new LinearLayout.LayoutParams(-1, dp(preview ? 68 : 88)));
        if (card < 0) {
            renderSetup();
        } else if (preview) {
            renderPreview();
        } else if (dealing) {
            renderSecret();
        } else if (prep) {
            getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
            renderPrep();
        } else if (winner != NO_WINNER) {
            if (debate.reviewed < debate.tasks.length) renderReview();
            else renderResult();
        } else if (proVotes + contraVotes == judgeCount) {
            renderTieBreak();
        } else {
            renderVoting();
        }
        scroll.requestApplyInsets();
    }

    private void applyInsets(View root, boolean table) {
        root.setOnApplyWindowInsetsListener((view, insets) -> {
            if (android.os.Build.VERSION.SDK_INT >= 30) {
                Insets edges = insets.getInsets(
                    WindowInsets.Type.systemBars() | WindowInsets.Type.displayCutout() | WindowInsets.Type.ime());
                if (table) {
                    // Opposite edges use the same inset so the clock stays in the middle.
                    int horizontal = Math.max(edges.left, edges.right);
                    int vertical = Math.max(edges.top, edges.bottom);
                    view.setPadding(horizontal, vertical, horizontal, vertical);
                } else {
                    view.setPadding(edges.left, edges.top, edges.right, edges.bottom);
                }
            }
            return insets;
        });
    }

    private void renderSetup() {
        add(page, title("Ördög ügyvédje", 32), 0);
        add(page, text("Írjátok be a társaság tagjait!", 17, MUTED), 7);
        LinearLayout players = panel(page, 24);
        add(players, text("Játékosok (2–20 fő, soronként egy név)", 16, TEXT), 0);
        rosterInput = new EditText(this);
        rosterInput.setTextColor(TEXT);
        rosterInput.setHintTextColor(MUTED);
        rosterInput.setTextSize(17);
        rosterInput.setInputType(android.text.InputType.TYPE_CLASS_TEXT |
            android.text.InputType.TYPE_TEXT_FLAG_MULTI_LINE | android.text.InputType.TYPE_TEXT_FLAG_CAP_WORDS);
        rosterInput.setMinLines(4);
        rosterInput.setMaxLines(8);
        rosterInput.setGravity(Gravity.TOP);
        rosterInput.setHint("Tomi\nTimi\nDani\nZsófi");
        rosterInput.setText(roster);
        add(players, rosterInput, 8);
        add(page, text("Felállás", 16, ACCENT), 16);
        LinearLayout modes = new LinearLayout(this);
        TextView hint = text("", 14, MUTED);
        Button[] options = new Button[3];
        Runnable select = () -> {
            for (int i = 0; i < 3; i++) {
                styleButton(options[i], i + 1 == size);
                options[i].setSelected(i + 1 == size);
            }
            hint.setText((size == 1 ? "A két vitázón kívül mindenki szavaz." :
                "60 mp közös felkészülés. A csapattagok felváltva beszélnek. A győztesek fejenként 1 pontot kapnak.")
                + " Pontosan " + (size*2) + " játékos esetén külső bíró kell.");
        };
        for (int i = 0; i < 3; i++) {
            final int n = i + 1;
            options[i] = button(n + " : " + n, n == size, null);
            placeInRow(modes, options[i], i == 0 ? 0 : 6);
        }
        add(page, modes, 8);
        add(page, hint, 8);
        Switch missions = new Switch(this);
        missions.setText("Titkos küldetések");
        missions.setTextColor(TEXT);
        missions.setChecked(secret);
        missions.setOnCheckedChangeListener((v, checked) -> secret = checked);
        add(page, missions, 16);
        add(page, text("Minden vitázó saját feladatot kap. Ha észrevétlenül teljesíti, 1 bónuszpont jár.", 14, MUTED), 6);
        add(page, text("Vita hossza", 16, TEXT), 20);

        Button shortOption = button("Rövid · 2 kör", turnsPerPlayer == 2, null);
        Button longOption = button("Hosszú · 3 kör", turnsPerPlayer == 3, null);
        Runnable lengths = () -> {
            shortOption.setText("Rövid · " + (size == 1 ? 2 : 1) + "×30 mp/fő");
            longOption.setText("Hosszú · " + (size == 1 ? 3 : 2) + "×30 mp/fő");
        };
        select.run();
        lengths.run();
        for (int i = 0; i < 3; i++) {
            final int n = i + 1;
            options[i].setOnClickListener(v -> { size = n; select.run(); lengths.run(); });
        }
        shortOption.setSelected(turnsPerPlayer == 2);
        longOption.setSelected(turnsPerPlayer == 3);
        LinearLayout choices = new LinearLayout(this);
        placeInRow(choices, shortOption, 0);
        placeInRow(choices, longOption, 8);
        add(page, choices, 8);

        shortOption.setOnClickListener(v -> chooseLength(2, shortOption, longOption));
        longOption.setOnClickListener(v -> chooseLength(3, shortOption, longOption));

        add(page, text("Témakategória", 16, TEXT), 20);
        Button pick = button(Deck.OPTIONS[category] + "  ▾", false, null);
        pick.setContentDescription("Témakategória, " + Deck.OPTIONS[category]);
        pick.setOnClickListener(v -> new AlertDialog.Builder(this)
            .setTitle("Témakategória")
            .setSingleChoiceItems(Deck.OPTIONS, category, (dialog, selected) -> {
                category = selected;
                pick.setText(Deck.OPTIONS[selected] + "  ▾");
                pick.setContentDescription("Témakategória, " + Deck.OPTIONS[selected]);
                dialog.dismiss();
            })
            .setNegativeButton("Mégse", null)
            .show());
        add(page, pick, 8);
        Switch protect = new Switch(this);
        protect.setText("Ismétlésvédelem");
        protect.setTextColor(TEXT);
        protect.setChecked(history.getBoolean("protect", true));
        protect.setOnCheckedChangeListener((v, checked) ->
            history.edit().putBoolean("protect", checked).apply());
        add(page, protect, 16);
        add(page, text("Kikapcsolva bármelyik lap visszatérhet. A korábbi lista megmarad, új lapokat nem jegyzünk meg.", 14, MUTED), 6);
        add(page, button("Kártyaelőzmények", false, this::showHistory), 8);
        Switch automatic = new Switch(this);
        automatic.setText("Az új állítás automatikus felolvasása");
        automatic.setTextColor(TEXT);
        automatic.setChecked(autoNarrate);
        automatic.setOnCheckedChangeListener((view, checked) -> autoNarrate = checked);
        add(page, automatic, 20);
        add(page, button("Játék indítása", true, this::startDebate), 24);
    }

    private void chooseLength(int length, Button shortOption, Button longOption) {
        turnsPerPlayer = length;
        styleButton(shortOption, length == 2);
        styleButton(longOption, length == 3);
        shortOption.setSelected(length == 2);
        longOption.setSelected(length == 3);
    }

    private void showHistory() {
        String[] labels = new String[Deck.OPTIONS.length - 1];
        for (int i = 0; i < labels.length; i++) {
            String cat = Deck.OPTIONS[i + 1];
            int count = 0;
            for (int id : used) if (cat.equals(Deck.CARDS[id].category)) count++;
            labels[i] = cat + "  ·  " + count + " / 30";
        }
        new AlertDialog.Builder(this).setTitle("Látott lapok · válassz a törléshez")
            .setItems(labels, (dialog, i) -> {
                String cat = Deck.OPTIONS[i + 1];
                new AlertDialog.Builder(this).setTitle(cat)
                    .setMessage("Törlöd ennek a kategóriának az előzményeit? A lapjai újra húzhatók lesznek.")
                    .setNegativeButton("Mégse", (d, w) -> showHistory())
                    .setPositiveButton("Törlés", (d, w) -> {
                        Deck.clearCategory(used, cat);
                        history.edit().putString("seen", Deck.encode(used)).apply();
                        showHistory();
                    }).show();
            }).setNegativeButton("Bezárás", null).show();
    }

    private void startDebate() {
        saveSetup();
        ArrayList<String> names = new ArrayList<>();
        for (String line : roster.split("\\r?\\n")) {
            String name = line.trim();
            if (name.isEmpty()) continue;
            if (name.length() > 32) {
                rosterInput.setError("Egy név legfeljebb 32 karakter lehet.");
                return;
            }
            for (String existing : names) {
                if (existing.equalsIgnoreCase(name)) {
                    rosterInput.setError("Minden játékosnak különböző nevet adjatok.");
                    return;
                }
            }
            names.add(name);
        }
        if (names.size() < size * 2 || names.size() > 20) {
            rosterInput.setError((size * 2) + "–20 játékos szükséges.");
            return;
        }
        getSystemService(InputMethodManager.class).hideSoftInputFromWindow(rosterInput.getWindowToken(), 0);
        party = new Party(names);
        nextDebate();
    }

    private void nextDebate() {
        stopNarration();
        boolean protect = history.getBoolean("protect", true);
        card = Deck.draw(Deck.OPTIONS[category], used, random, protect);
        if (protect) history.edit().putString("seen", Deck.encode(used)).apply();
        preview = true;
        turn = 0;
        deadline = 0;
        turnFinished = false;
        proVotes = 0;
        contraVotes = 0;
        ballotOpen = false;
        winner = NO_WINNER;
        judgeCount = Math.max(1, party.names.size() - 2 * size);
        drawPlayers();
        if (autoNarrate) playNarration();
    }

    private void drawPlayers() {
        debate = new Debate(party.draw(random, size), secret, random);
        revealed = false;
        render();
    }

    private ArrayList<String> jury() {
        ArrayList<String> names = new ArrayList<>();
        for (int i = 0; i < party.names.size(); i++) {
            if (!debate.contains(i)) names.add(party.names.get(i));
        }
        if (names.isEmpty()) names.add("Külső bíró");
        return names;
    }

    private String side(int id) {
        ArrayList<String> names = new ArrayList<>();
        for (int i = id; i < debate.slots.length; i += 2) names.add(party.names.get(debate.slots[i]));
        return TextUtils.join(" · ", names);
    }

    private void parchment(String label, String message) {
        LinearLayout paper = panel(page, 14);
        paper.setBackground(gradient(0xfffff1d6, 0xffe4c49b, 0xffaf815a));
        add(paper, text(label, 14, 0xff783626), 2);
        TextView quote = title(message, 22);
        quote.setTextColor(0xff361918);
        add(paper, quote, 8);
        add(paper, text("◆", 12, 0xff783626), 6);
    }

    private void renderPreview() {
        add(page, title("Ördög ügyvédje", 30), 0);
        parchment((party.rounds + 1) + ". vita  •  " + Deck.CARDS[card].category, Deck.CARDS[card].statement);
        LinearLayout roles = new LinearLayout(this);
        for (int i = 0; i < 2; i++) {
            LinearLayout team = new LinearLayout(this);
            team.setOrientation(LinearLayout.VERTICAL);
            team.setPadding(dp(6),dp(10),dp(6),dp(10));
            team.setBackground(shape(i == PRO ? 0xff153235 : 0xff401e24, i == PRO ? TEAL : CORAL, 12));
            add(team, text(i == PRO ? "PRO" : "KONTRA", 14, i == PRO ? TEAL : CORAL), 0);
            add(team, title(side(i), 20), 4);
            placeInRow(roles, team, i * 8);
        }
        add(page, roles, 14);
        add(page, text("Zsűri: " + TextUtils.join(", ", jury()), 15, MUTED), 10);
        LinearLayout actions = new LinearLayout(this);
        placeInRow(actions, button("Felolvasás", false, this::playNarration), 0);
        placeInRow(actions, button("Újrasorsolás", false, this::drawPlayers), 8);
        add(page, actions, 14);
        add(page, button(secret ? "Küldetések kiosztása" : size > 1 ? "Felkészülés" : "Vita indítása", true, () -> {
            if (!preview) return;
            stopNarration();
            party.accept(debate.slots);
            preview = false;
            render();
        }), 8);
        add(page, button("Új játék", false, this::confirmNewGame), 8);
    }

    private void renderSecret() {
        int i = debate.delivered;
        String name = party.names.get(debate.slots[i]);
        add(page, text("TITKOS KÜLDETÉS   •   " + (i+1) + " / " + debate.tasks.length, 14, ACCENT), 24);
        add(page, title(name, 32), 14);
        if (!revealed) {
            add(page, text("Add át neki a telefont! Csak ő láthatja a feladatot.", 18, MUTED), 16);
            add(page, button("Megnézem a küldetésem", true, () -> { revealed = true; render(); }), 36);
        } else {
            parchment("Csak neked", debate.tasks[i]);
            add(page, text("A saját felszólalásod alatt teljesítsd úgy, hogy mások ne vegyék észre!", 16, MUTED), 16);
            add(page, button("Elrejtem és továbblépek", true, () -> {
                if (!revealed || i != debate.delivered) return;
                revealed = false;
                debate.delivered++;
                render();
            }), 28);
        }
    }

    private void renderPrep() {
        add(page, title("Közös felkészülés", 29), 12);
        parchment(Deck.CARDS[card].category, Deck.CARDS[card].statement);
        add(page, text("PRO  ·  " + pro(), 17, TEAL), 16);
        add(page, text("KONTRA  ·  " + contra(), 17, CORAL), 10);
        add(page, text("Egyeztessetek a csapatotokkal! A fenti sorrendben, felváltva beszéltek.", 16, MUTED), 14);
        prepClock = title("1:00", 44);
        add(page, prepClock, 12);
        if (debate.prepEnd == 0) {
            add(page, button("Felkészülés indítása", true, () -> {
                debate.prepEnd = SystemClock.elapsedRealtime() + 60000;
                render();
            }), 12);
        } else refreshPrep();
        add(page, button("Készen állunk · Vita indítása", debate.prepEnd != 0, () -> {
            debate.preparing = false;
            render();
        }), 10);
    }

    private void refreshPrep() {
        long left = Math.max(0, debate.prepEnd - SystemClock.elapsedRealtime());
        long seconds = (left + 999) / 1000;
        prepClock.setText(String.format(Locale.ROOT, "%d:%02d", seconds/60, seconds%60));
        if (left > 0) handler.postDelayed(prepTick, 200);
        else prepClock.setTextColor(CORAL);
    }

    private void renderReview() {
        int i = debate.reviewed;
        add(page, text("KÜLDETÉSEK   •   " + (i+1) + " / " + debate.tasks.length, 14, ACCENT), 18);
        add(page, title(party.names.get(debate.slots[i]), 30), 12);
        if (!revealed) {
            add(page, text("Észrevettetek valamit? Mondjátok el a tippeteket, mielőtt felfeditek a feladatot!", 18, MUTED), 18);
            add(page, button("Küldetés felfedése", true, () -> { revealed = true; render(); }), 24);
        } else {
            parchment("A titkos feladat", debate.tasks[i]);
            add(page, text("A zsűri dönt. Csak az észrevétlenül teljesített feladatért jár pont.", 16, MUTED), 16);
            add(page, button("Sikerült észrevétlenül  ·  +1", true, () -> review(i, true)), 20);
            add(page, button("Lebukott vagy kimaradt  ·  0", false, () -> review(i, false)), 10);
        }
    }

    private void review(int i, boolean earned) {
        if (!revealed || i != debate.reviewed) return;
        revealed = false;
        debate.review(party, i, earned);
        render();
    }

    private void stopNarration() {
        if (narration != null) {
            narration.release();
            narration = null;
        }
    }

    private void playNarration() {
        if (card < 0) return;
        if (deadline != 0 && !turnFinished) {
            Toast.makeText(this, "Felolvasás a megszólalások között lehetséges.", Toast.LENGTH_SHORT).show();
            return;
        }
        stopNarration();
        try (AssetFileDescriptor asset = getAssets().openFd(Narration.asset(Deck.CARDS[card].statement))) {
            narration = new MediaPlayer();
            narration.setDataSource(asset.getFileDescriptor(), asset.getStartOffset(), asset.getLength());
            narration.setOnCompletionListener(player -> stopNarration());
            narration.setOnErrorListener((player, what, extra) -> { stopNarration(); return true; });
            narration.prepare();
            narration.start();
        } catch (Exception unavailable) {
            stopNarration();
            Toast.makeText(this, "Ehhez az állításhoz még nincs hanganyag.", Toast.LENGTH_SHORT).show();
        }
    }

    private String pro() { return side(PRO); }

    private String contra() { return side(CONTRA); }

    private void renderTurn() {
        Deck.Card current = Deck.CARDS[card];
        LinearLayout table = new LinearLayout(this);
        table.setOrientation(LinearLayout.VERTICAL);
        table.setBackgroundColor(BACKGROUND);
        table.setLayoutDirection(View.LAYOUT_DIRECTION_LTR);
        applyInsets(table, true);

        boolean proSpeaking = turn % 2 == 0;
        int displayedTurn = turn;
        topAction = button("", !proSpeaking, null);
        bottomAction = button("", proSpeaking, null);
        View.OnClickListener turnAction = view -> {
            if (turn != displayedTurn || !view.isAttachedToWindow()) {
                return;
            }
            if (deadline == 0) {
                startTimer();
            } else {
                // A manual handover keeps the next turn ready for a separate start.
                advance();
            }
        };
        topAction.setOnClickListener(turnAction);
        bottomAction.setOnClickListener(turnAction);

        LinearLayout top = playerSide("KONTRA", party.names.get(debate.speaker((turn / 2) * 2 + 1)), !proSpeaking, current.statement, topAction);
        top.setRotation(180f);
        placePlayerSide(table, top);

        LinearLayout clock = new LinearLayout(this);
        clock.setBackgroundColor(0xff070709);
        clock.setGravity(Gravity.CENTER_VERTICAL);
        topTimer = timerDisplay(180f);
        bottomTimer = timerDisplay(0f);
        clock.addView(topTimer, new LinearLayout.LayoutParams(0, -1, 1f));
        View divider = new View(this);
        divider.setBackgroundColor(BORDER);
        clock.addView(divider, new LinearLayout.LayoutParams(dp(1), dp(44)));
        clock.addView(bottomTimer, new LinearLayout.LayoutParams(0, -1, 1f));
        table.addView(clock, new LinearLayout.LayoutParams(-1, dp(72)));

        placePlayerSide(table, playerSide("PRO", party.names.get(debate.speaker((turn / 2) * 2)), proSpeaking, current.statement, bottomAction));
        setContentView(table);
        table.requestApplyInsets();
        updateActions();
        updateTimer();
    }

    private TextView timerDisplay(float rotation) {
        TextView display = text("0:30", 48, TEXT);
        display.setTypeface(Typeface.MONOSPACE, Typeface.BOLD);
        display.setRotation(rotation);
        display.setGravity(Gravity.CENTER);
        display.setMaxLines(1);
        display.setPadding(dp(6), 0, dp(6), 0);
        display.setAutoSizeTextTypeUniformWithConfiguration(18, 48, 1, TypedValue.COMPLEX_UNIT_SP);
        display.setAccessibilityLiveRegion(View.ACCESSIBILITY_LIVE_REGION_NONE);
        return display;
    }

    private LinearLayout playerSide(String role, String name, boolean active,
            String statement, Button control) {
        LinearLayout side = new LinearLayout(this);
        side.setOrientation(LinearLayout.VERTICAL);
        side.setPadding(dp(14), dp(8), dp(14), dp(8));
        boolean proSide = role.equals("PRO");
        int tint = proSide ? TEAL : CORAL;
        side.setBackground(gradient(BACKGROUND, proSide ? (active ? 0xff225054 : 0xff172427)
            : (active ? 0xff61252b : 0xff321a20), active ? tint : BORDER));
        if (active) {
            control.setTextColor(BACKGROUND);
            control.setBackground(new RippleDrawable(ColorStateList.valueOf(0x33000000), shape(tint,tint,13),null));
        }

        String position = (turn + 1) + "/" + (debate.turns(turnsPerPlayer));
        TextView header = text(role + "  ·  " + position + (active ? "  ·  Soron vagy" : ""), 13,
            tint);
        header.setGravity(Gravity.CENTER);
        add(side, header, 0);

        TextView player = title(name, 22);
        player.setGravity(Gravity.CENTER);
        player.setSingleLine(true);
        player.setEllipsize(TextUtils.TruncateAt.END);
        add(side, player, 0);

        TextView cardText = title(statement, 24);
        cardText.setGravity(Gravity.CENTER);
        cardText.setAutoSizeTextTypeUniformWithConfiguration(12, 24, 1, TypedValue.COMPLEX_UNIT_SP);
        LinearLayout.LayoutParams statementSpace = new LinearLayout.LayoutParams(-1, 0, 1f);
        statementSpace.topMargin = dp(4);
        statementSpace.bottomMargin = dp(4);
        side.addView(cardText, statementSpace);
        LinearLayout actions = new LinearLayout(this);
        Button listen = button("🔊", false, this::playNarration);
        listen.setContentDescription("Állítás felolvasása");
        actions.addView(listen, new LinearLayout.LayoutParams(dp(54), -2));
        placeInRow(actions, control, 8);
        add(side, actions, 0);
        return side;
    }

    private void placePlayerSide(LinearLayout table, View side) {
        LinearLayout.LayoutParams half = new LinearLayout.LayoutParams(-1, 0, 1f);
        half.setMargins(dp(10), dp(5), dp(10), dp(5));
        table.addView(side, half);
    }

    private void startTimer() {
        stopNarration();
        deadline = SystemClock.elapsedRealtime() + TURN_MS;
        updateActions();
        updateTimer();
    }

    private void updateActions() {
        boolean last = turn + 1 == debate.turns(turnsPerPlayer);
        String label = "Indítás · 30 mp";
        if (deadline != 0) {
            if (last) {
                label = "Vita lezárása";
            } else {
                label = turnFinished ? "Következő megszólalás" : "Szó átadása";
            }
        }
        topAction.setText(label);
        bottomAction.setText(label);
    }

    private void updateTimer() {
        long remaining = deadline == 0 ? TURN_MS : Math.max(0, deadline - SystemClock.elapsedRealtime());
        if (remaining == 0 && !turnFinished) {
            turnFinished = true;
            updateActions();
            if (tone != null) {
                tone.startTone(ToneGenerator.TONE_CDMA_ALERT_CALL_GUARD, 550);
            }
        }
        String display = String.format(Locale.ROOT, "0:%02d", (remaining + 999) / 1000);
        if (!display.contentEquals(bottomTimer.getText())) {
            topTimer.setText(display);
            bottomTimer.setText(display);
            int color = remaining <= 5_000 ? CORAL : TEXT;
            topTimer.setTextColor(color);
            bottomTimer.setTextColor(color);
        }
        if (deadline != 0 && !turnFinished) {
            handler.postDelayed(tick, 100);
        }
    }

    private void advance() {
        stopNarration();
        turn++;
        deadline = 0;
        turnFinished = false;
        render();
    }

    private void renderVoting() {
        int nextJudge = proVotes + contraVotes + 1;
        add(page, title("Titkos szavazás", 30), 0);
        add(page, text("Bíró " + nextJudge + " / " + judgeCount, 17, ACCENT), 8);
        add(page, title(jury().get(nextJudge - 1), 27), 8);
        if (ballotOpen) {
            add(page, text("Ki érvelt meggyőzőbben?", 17, MUTED), 12);
            addCandidateButtons(false);
        } else {
            String instruction = nextJudge == 1
                ? "A vita véget ért. Add át a telefont az első bírónak."
                : "Add át a telefont a következő bírónak.";
            add(page, text(instruction, 17, MUTED), 12);
            add(page, button("Szavazok", true, () -> {
                ballotOpen = true;
                render();
            }), 24);
        }
    }

    private void addCandidateButtons(boolean tieBreak) {
        Button proChoice = button("PRO · " + pro(), false, null);
        Button contraChoice = button("KONTRA · " + contra(), false, null);
        proChoice.setTextColor(TEAL);
        contraChoice.setTextColor(CORAL);
        proChoice.setBackground(shape(0xff123436, TEAL, 12));
        contraChoice.setBackground(shape(0xff421c22, CORAL, 12));
        proChoice.setOnClickListener(v -> chooseCandidate(v, PRO, tieBreak));
        contraChoice.setOnClickListener(v -> chooseCandidate(v, CONTRA, tieBreak));
        add(page, proChoice, 20);
        add(page, contraChoice, 8);
    }

    private void chooseCandidate(View view, int candidate, boolean tieBreak) {
        if (!view.isAttachedToWindow() || winner != NO_WINNER) {
            return;
        }
        if (tieBreak) {
            winner = candidate;
        } else {
            ballotOpen = false;
            if (candidate == PRO) {
                proVotes++;
            } else {
                contraVotes++;
            }
            if (proVotes + contraVotes == judgeCount && proVotes != contraVotes) {
                winner = proVotes > contraVotes ? PRO : CONTRA;
            }
        }
        if (winner != NO_WINNER) debate.credit(party, winner);
        render();
    }

    private void renderTieBreak() {
        add(page, title("Döntetlen", 37), 0);
        addVoteTotals();
        add(page, text("Add át a telefont a Főbírónak. Ő választja ki a győztest.", 17, MUTED), 16);
        addCandidateButtons(true);
    }

    private void addVoteTotals() {
        LinearLayout tally = panel(page, 16);
        add(tally, text("PRO · " + pro() + " · " + proVotes + " szavazat", 16, TEXT), 0);
        add(tally, text("KONTRA · " + contra() + " · " + contraVotes + " szavazat", 16, TEXT), 8);
    }

    private void renderResult() {
        add(page, title("A vita eredménye", 29), 0);
        String winnerName = winner == PRO ? pro() : contra();
        add(page, title(winnerName + (size == 1 ? " nyert · +1 pont" : " · +1 pont fejenként"), 25), 12);
        addVoteTotals();
        if (proVotes == contraVotes) {
            add(page, text("A Főbíró döntése alapján.", 16, MUTED), 10);
        }
        for (int i = 0; i < debate.bonus.length; i++) {
            if (debate.bonus[i]) add(page, text(party.names.get(debate.slots[i]) +
                "  ·  +1 küldetéspont", 16, ACCENT), 8);
        }
        parchment(Deck.CARDS[card].category, Deck.CARDS[card].statement);
        add(page, title("Ranglista", 23), 20);
        ArrayList<Integer> ranking = new ArrayList<>();
        for (int i = 0; i < party.names.size(); i++) ranking.add(i);
        ranking.sort((a, b) -> Integer.compare(party.scores[b], party.scores[a]));
        LinearLayout scores = panel(page, 8);
        for (int i : ranking) {
            add(scores, text(party.names.get(i) + "   " + party.scores[i] + " pont", 17, TEXT), 6);
        }
        add(page, button("Új vita", true, this::nextDebate), 24);
        add(page, button("Új játék", false, this::confirmNewGame), 8);
    }

    private void returnToSetup() {
        stopNarration();
        getWindow().clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        card = -1;
        party = null;
        debate = null;
        revealed = false;
        preview = false;
        deadline = 0;
        turnFinished = false;
        render();
    }
    private TextView text(String value, int size, int color) {
        TextView view = new TextView(this);
        view.setText(value);
        view.setGravity(Gravity.CENTER);
        view.setTextSize(size);
        view.setTextColor(color);
        return view;
    }

    private TextView title(String value, int size) {
        TextView view = text(value, size, TEXT);
        view.setTypeface(Typeface.create("serif", Typeface.NORMAL));
        return view;
    }

    private Button button(String label, boolean primary, Runnable click) {
        Button view = new Button(this);
        view.setText(label);
        view.setTextSize(15);
        view.setAllCaps(false);
        view.setMinHeight(dp(52));
        view.setPadding(dp(12), dp(11), dp(12), dp(11));
        styleButton(view, primary);
        if (click != null) {
            view.setOnClickListener(v -> { if (v.isAttachedToWindow()) click.run(); });
        }
        return view;
    }

    private void styleButton(Button view, boolean primary) {
        view.setTextColor(primary ? BACKGROUND : TEXT);
        view.setBackground(new RippleDrawable(
            ColorStateList.valueOf(primary ? 0x2419141D : 0x35FFFFFF),
            primary ? gradient(0xffffe4aa, 0xffdca466, ACCENT) : shape(PANEL, BORDER, 13),
            null
        ));
    }

    private LinearLayout panel(LinearLayout parent, int gap) {
        LinearLayout view = new LinearLayout(this);
        view.setOrientation(LinearLayout.VERTICAL);
        view.setPadding(dp(15), dp(12), dp(15), dp(12));
        view.setBackground(shape(PANEL, BORDER, 16));
        add(parent, view, gap);
        return view;
    }

    private GradientDrawable gradient(int start, int end, int edge) {
        GradientDrawable bg = new GradientDrawable(GradientDrawable.Orientation.TL_BR, new int[]{start,end});
        bg.setCornerRadius(dp(13));
        bg.setStroke(dp(1),edge);
        return bg;
    }

    private GradientDrawable shape(int color, int border, int radius) {
        GradientDrawable drawable = new GradientDrawable();
        drawable.setColor(color);
        drawable.setCornerRadius(dp(radius));
        drawable.setStroke(dp(1), border);
        return drawable;
    }

    private void add(LinearLayout parent, View child, int gap) {
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(-1, -2);
        params.topMargin = dp(gap);
        parent.addView(child, params);
    }

    private void placeInRow(LinearLayout parent, View child, int gap) {
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(0, -2, 1f);
        params.leftMargin = dp(gap);
        parent.addView(child, params);
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }
}

