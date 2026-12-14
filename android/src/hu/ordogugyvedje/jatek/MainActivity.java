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
    private EditText firstInput;
    private EditText secondInput;
    private EditText judgesInput;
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
    private String judges = "1";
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
            judges = state.getString("judges", "1");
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
        state.putString("judges", judges);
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
        super.onDestroy();
    }

    @Override
    public void onBackPressed() {
        if (card < 0) {
            super.onBackPressed();
        } else if (winner != NO_WINNER) {
            returnToSetup();
        } else if (turn == turnsPerPlayer * 2) {
            new AlertDialog.Builder(this)
                .setTitle("Megszakítjátok a szavazást?")
                .setMessage("Az eddig leadott szavazatok elvesznek.")
                .setNegativeButton("Folytatjuk", null)
                .setPositiveButton("Megszakítás", (dialog, which) -> returnToSetup())
                .show();
        } else {
            new AlertDialog.Builder(this)
                .setTitle("Befejezitek ezt a vitát?")
                .setNegativeButton("Folytatjuk", null)
                .setPositiveButton("Vita lezárása", (dialog, which) -> returnToSetup())
                .show();
        }
    }

    private void saveSetup() {
        if (card < 0 && firstInput != null) {
            first = firstInput.getText().toString().trim();
            second = secondInput.getText().toString().trim();
            judges = judgesInput.getText().toString().trim();
        }
    }

    private void render() {
        handler.removeCallbacks(tick);
        if (card >= 0 && turn < turnsPerPlayer * 2) {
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
        add(page, text("Főbíró, válaszd ki a két vitázót.", 17, MUTED), 7);

        LinearLayout players = panel(page, 24);
        firstInput = playerInput(players, "Első vitázó", first, 0);
        secondInput = playerInput(players, "Második vitázó", second, 12);
        add(players, text("Szavazó bírók száma", 16, TEXT), 16);
        add(players, text("A két vitázó nem szavaz.", 14, MUTED), 4);
        judgesInput = playerInput(players, "Bírók száma", judges, 4);
        judgesInput.setInputType(android.text.InputType.TYPE_CLASS_NUMBER);
        judgesInput.setFilters(new android.text.InputFilter[] { new android.text.InputFilter.LengthFilter(2) });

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
        add(page, button("Kártya és szerepek sorsolása", true, this::startDebate), 24);
    }

    private EditText playerInput(LinearLayout parent, String hint, String value, int gap) {
        EditText input = new EditText(this);
        input.setSingleLine(true);
        input.setTextColor(TEXT);
        input.setHintTextColor(MUTED);
        input.setTextSize(17);
        input.setInputType(android.text.InputType.TYPE_CLASS_TEXT | android.text.InputType.TYPE_TEXT_FLAG_CAP_WORDS);
        input.setFilters(new android.text.InputFilter[] { new android.text.InputFilter.LengthFilter(32) });
        input.setHint(hint);
        input.setText(value);
        add(parent, input, gap);
        return input;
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
        if (first.isEmpty()) {
            showNameError(firstInput, "Add meg az első vitázó nevét.");
            return;
        }
        if (second.isEmpty()) {
            showNameError(secondInput, "Add meg a második vitázó nevét.");
            return;
        }
        if (first.equalsIgnoreCase(second)) {
            showNameError(secondInput, "Adj meg két különböző nevet.");
            return;
        }
        try {
            judgeCount = Integer.parseInt(judges);
        } catch (NumberFormatException invalid) {
            judgeCount = 0;
        }
        if (judgeCount < 1 || judgeCount > 99) {
            showNameError(judgesInput, "Adj meg egy számot 1 és 99 között.");
            return;
        }

        InputMethodManager keyboard = getSystemService(InputMethodManager.class);
        keyboard.hideSoftInputFromWindow(firstInput.getWindowToken(), 0);
        card = Deck.draw(Deck.OPTIONS[category], used, random);
        firstIsPro = random.nextBoolean();
        turn = 0;
        deadline = 0;
        turnFinished = false;
        proVotes = 0;
        contraVotes = 0;
        ballotOpen = false;
        winner = NO_WINNER;
        render();
    }

    private void showNameError(EditText input, String message) {
        input.requestFocus();
        input.setError(message);
        getSystemService(InputMethodManager.class).showSoftInput(input, InputMethodManager.SHOW_IMPLICIT);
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
        add(side, control, 0);
        return side;
    }

    private void placePlayerSide(LinearLayout table, View side) {
        LinearLayout.LayoutParams half = new LinearLayout.LayoutParams(-1, 0, 1f);
        half.setMargins(dp(10), dp(5), dp(10), dp(5));
        table.addView(side, half);
    }

    private void startTimer() {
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
        turn++;
        deadline = 0;
        turnFinished = false;
        render();
    }

    private void renderVoting() {
        int nextJudge = proVotes + contraVotes + 1;
        add(page, title("Titkos szavazás", 37), 0);
        add(page, text("Bíró " + nextJudge + " / " + judgeCount, 17, ACCENT), 8);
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
        add(page, button("Új vita", true, this::returnToSetup), 24);
    }

    private void returnToSetup() {
        getWindow().clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        card = -1;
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
