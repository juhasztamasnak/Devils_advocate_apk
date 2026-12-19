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
    private static final int BACKGROUND = Color.rgb(25, 20, 29);
    private static final int PANEL = Color.rgb(44, 35, 49);
    private static final int BORDER = Color.rgb(92, 75, 96);
    private static final int TEXT = Color.rgb(255, 246, 245);
    private static final int MUTED = Color.rgb(223, 202, 221);
    private static final int ACCENT = Color.rgb(244, 182, 144);
    private static final long TURN_MS = 30_000;
    private static final int NO_WINNER = -1;
    private static final int PRO = 0;
    private static final int CONTRA = 1;

    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Random random = new Random();
    private ArrayList<Integer> used = new ArrayList<>();
    private final Runnable tick = this::updateTimer;
    private ScrollView scroll;
    private LinearLayout page;
    private EditText rosterInput;
    private String roster = "";
    private Party party;
    private int proIndex, contraIndex;
    private boolean preview, autoNarrate;
    private MediaPlayer narration;


    private TextView topTimer;
    private TextView bottomTimer;
    private Button topAction;
    private Button bottomAction;
    private ToneGenerator tone;

    private String first = "";
    private String second = "";
    private int category;
    private int turnsPerPlayer = 2;
    private boolean firstIsPro;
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
        getWindow().setStatusBarColor(BACKGROUND);
        getWindow().setNavigationBarColor(BACKGROUND);
        if (android.os.Build.VERSION.SDK_INT >= 30) {
            getWindow().setDecorFitsSystemWindows(false);
        }
        setVolumeControlStream(AudioManager.STREAM_MUSIC);
        if (state != null) {
            first = state.getString("first", "");
            second = state.getString("second", "");
            category = state.getInt("category");
            turnsPerPlayer = state.getInt("turns", 2);
            firstIsPro = state.getBoolean("firstIsPro");
            card = state.getInt("card", -1);
            turn = state.getInt("turn");
            deadline = state.getLong("deadline");
            turnFinished = state.getBoolean("turnFinished");
            used = state.getIntegerArrayList("used");
            roster = state.getString("roster", "");
            party = (Party) state.getSerializable("party");
            proIndex = state.getInt("proIndex");
            contraIndex = state.getInt("contraIndex");
            preview = state.getBoolean("preview");
            autoNarrate = state.getBoolean("autoNarrate");
            if (used == null) used = new ArrayList<>();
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
        state.putString("first", first);
        state.putString("second", second);
        state.putInt("category", category);
        state.putInt("turns", turnsPerPlayer);
        state.putBoolean("firstIsPro", firstIsPro);
        state.putInt("card", card);
        state.putInt("turn", turn);
        state.putLong("deadline", deadline);
        state.putBoolean("turnFinished", turnFinished);
        state.putIntegerArrayList("used", new ArrayList<>(used));
        state.putString("roster", roster);
        state.putSerializable("party", party);
        state.putInt("proIndex", proIndex);
        state.putInt("contraIndex", contraIndex);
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

    private void saveSetup() {
        if (card < 0 && rosterInput != null) roster = rosterInput.getText().toString();
    }

    private void confirmNewGame() {
        new AlertDialog.Builder(this)
            .setTitle("Új játékot indítotok?")
            .setMessage("A jelenlegi játék pontjai és sorsolási előzményei elvesznek.")
            .setNegativeButton("Folytatjuk", null)
            .setPositiveButton("Új játék", (dialog, which) -> returnToSetup())
            .show();
    }

    private void render() {
        handler.removeCallbacks(tick);
        if (card >= 0 && !preview && turn < turnsPerPlayer * 2) {
            getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
            renderTurn();
            return;
        }
        getWindow().clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        scroll.setBackgroundColor(BACKGROUND);
        applyInsets(scroll, false);
        page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        page.setPadding(dp(24), dp(28), dp(24), dp(24));
        page.setFocusableInTouchMode(true);
        scroll.addView(page);
        setContentView(scroll);
        if (card < 0) {
            renderSetup();
        } else if (preview) {
            renderPreview();
        } else if (winner != NO_WINNER) {
            renderResult();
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
        add(page, title("Ördög ügyvédje", 38), 0);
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
        add(players, text("A két vitázó kivételével mindenki szavaz. Két játékosnál külső bíró szükséges.", 14, MUTED), 8);
        add(page, text("Vita hossza", 16, TEXT), 20);

        Button shortOption = button("Rövid · 2 kör", turnsPerPlayer == 2, null);
        Button longOption = button("Hosszú · 3 kör", turnsPerPlayer == 3, null);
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
        if (names.size() < 2 || names.size() > 20) {
            rosterInput.setError("2–20 játékos szükséges.");
            return;
        }
        getSystemService(InputMethodManager.class).hideSoftInputFromWindow(rosterInput.getWindowToken(), 0);
        party = new Party(names);
        used.clear();
        nextDebate();
    }

    private void nextDebate() {
        stopNarration();
        card = Deck.draw(Deck.OPTIONS[category], used, random);
        preview = true;
        turn = 0;
        deadline = 0;
        turnFinished = false;
        proVotes = 0;
        contraVotes = 0;
        ballotOpen = false;
        winner = NO_WINNER;
        judgeCount = Math.max(1, party.names.size() - 2);
        drawPlayers();
        if (autoNarrate) playNarration();
    }

    private void drawPlayers() {
        int[] pair = party.draw(random);
        proIndex = pair[0]; contraIndex = pair[1];
        first = party.names.get(proIndex); second = party.names.get(contraIndex);
        firstIsPro = true;
        render();
    }

    private ArrayList<String> jury() {
        ArrayList<String> names = new ArrayList<>();
        for (int i = 0; i < party.names.size(); i++) {
            if (i != proIndex && i != contraIndex) names.add(party.names.get(i));
        }
        if (names.isEmpty()) names.add("Külső bíró");
        return names;
    }

    private void renderPreview() {
        add(page, title((party.rounds + 1) + ". vita", 37), 0);
        LinearLayout roles = panel(page, 18);
        add(roles, text("PRO", 15, Color.rgb(135, 192, 255)), 0);
        add(roles, title(pro(), 28), 4);
        add(roles, text("KONTRA", 15, Color.rgb(255, 145, 145)), 16);
        add(roles, title(contra(), 28), 4);
        add(roles, text("Zsűri: " + TextUtils.join(", ", jury()), 15, MUTED), 14);
        LinearLayout statement = panel(page, 18);
        add(statement, text(Deck.CARDS[card].category, 14, ACCENT), 0);
        add(statement, title(Deck.CARDS[card].statement, 25), 6);
        add(statement, button("Felolvasás", false, this::playNarration), 12);
        add(page, button("Vita indítása", true, () -> {
            if (!preview) return;
            stopNarration();
            party.accept(proIndex, contraIndex);
            preview = false;
            render();
        }), 20);
        add(page, button("Szerepek újrasorsolása", false, this::drawPlayers), 8);
        add(page, button("Új játék", false, this::confirmNewGame), 8);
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

    private String pro() {
        return firstIsPro ? first : second;
    }

    private String contra() {
        return firstIsPro ? second : first;
    }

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

        LinearLayout top = playerSide("KONTRA", contra(), !proSpeaking, current.statement, topAction);
        top.setRotation(180f);
        placePlayerSide(table, top);

        LinearLayout clock = new LinearLayout(this);
        clock.setBackgroundColor(PANEL);
        clock.setGravity(Gravity.CENTER_VERTICAL);
        topTimer = timerDisplay(180f);
        bottomTimer = timerDisplay(0f);
        clock.addView(topTimer, new LinearLayout.LayoutParams(0, -1, 1f));
        View divider = new View(this);
        divider.setBackgroundColor(BORDER);
        clock.addView(divider, new LinearLayout.LayoutParams(dp(1), dp(44)));
        clock.addView(bottomTimer, new LinearLayout.LayoutParams(0, -1, 1f));
        table.addView(clock, new LinearLayout.LayoutParams(-1, dp(72)));

        placePlayerSide(table, playerSide("PRO", pro(), proSpeaking, current.statement, bottomAction));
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
        side.setBackground(shape(BACKGROUND, active ? ACCENT : BORDER, 16));

        String position = (turn + 1) + "/" + (turnsPerPlayer * 2);
        TextView header = text(role + "  ·  " + position + (active ? "  ·  Soron vagy" : ""), 13,
            active ? ACCENT : MUTED);
        header.setGravity(Gravity.CENTER);
        add(side, header, 0);

        TextView player = text(name, 16, TEXT);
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
        boolean last = turn + 1 == turnsPerPlayer * 2;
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
            int color = remaining <= 5_000 ? ACCENT : TEXT;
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
        add(page, title("Titkos szavazás", 37), 0);
        add(page, text("Bíró " + nextJudge + " / " + judgeCount, 17, ACCENT), 8);
        add(page, text(jury().get(nextJudge - 1), 22, TEXT), 8);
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
        if (winner != NO_WINNER) party.scores[winner == PRO ? proIndex : contraIndex]++;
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
        add(page, title("A vita eredménye", 37), 0);
        String winnerName = winner == PRO ? pro() : contra();
        add(page, title(winnerName + " nyert · +1 pont", 25), 12);
        addVoteTotals();
        if (proVotes == contraVotes) {
            add(page, text("A Főbíró döntése alapján.", 16, MUTED), 10);
        }
        LinearLayout recap = panel(page, 24);
        add(recap, text(Deck.CARDS[card].category, 14, ACCENT), 0);
        add(recap, title(Deck.CARDS[card].statement, 25), 6);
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
        preview = false;
        used.clear();
        deadline = 0;
        turnFinished = false;
        render();
    }
    private TextView text(String value, int size, int color) {
        TextView view = new TextView(this);
        view.setText(value);
        view.setTextSize(size);
        view.setTextColor(color);
        return view;
    }

    private TextView title(String value, int size) {
        TextView view = text(value, size, TEXT);
        view.setTypeface(Typeface.create("serif", Typeface.BOLD));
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
            view.setOnClickListener(v -> click.run());
        }
        return view;
    }

    private void styleButton(Button view, boolean primary) {
        view.setTextColor(primary ? BACKGROUND : TEXT);
        view.setBackground(new RippleDrawable(
            ColorStateList.valueOf(primary ? 0x2419141D : 0x35FFFFFF),
            shape(primary ? ACCENT : PANEL, primary ? ACCENT : BORDER, 13),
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
