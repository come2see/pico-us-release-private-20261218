package io.github.come2see.releasefixture.privateapp;

import android.app.Activity;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.TreeSet;

/** A native 2D release fixture with no network, service, or runtime permission. */
public final class MainActivity extends Activity {
    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("HH:mm:ss");
    private static final int HISTORY_LIMIT = 30;
    private static final int HISTORY_LINES = 8;
    private static final String[] TABS = {"Counter", "History", "Settings"};

    private int count;
    private int step = BuildConfig.COUNTER_STEP;
    private final ArrayList<String> history = new ArrayList<>();
    private int page;

    private TextView status;
    private Button addButton;
    private TextView historyView;
    private Button undoButton;
    private Button clearButton;
    private RadioGroup stepGroup;
    private final Button[] tabs = new Button[TABS.length];
    private final LinearLayout[] pages = new LinearLayout[TABS.length];

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        count = savedInstanceState == null ? 0 : savedInstanceState.getInt("count", 0);
        if (savedInstanceState != null) {
            step = savedInstanceState.getInt("step", BuildConfig.COUNTER_STEP);
            page = savedInstanceState.getInt("page", 0);
            ArrayList<String> saved = savedInstanceState.getStringArrayList("history");
            if (saved != null) {
                history.addAll(saved);
            }
        }

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        int pad = dp(20);
        root.setPadding(pad, pad, pad, pad);
        root.setBackgroundColor(0xFFF4F7FA);
        root.setFitsSystemWindows(true);

        TextView title = new TextView(this);
        title.setText("Release Test · " + BuildConfig.FIXTURE_KIND);
        title.setTextColor(0xFF18324F);
        title.setTextSize(26);
        title.setGravity(Gravity.CENTER);
        root.addView(title);

        TextView version = new TextView(this);
        version.setText("Version " + BuildConfig.VERSION_NAME + " (" + BuildConfig.VERSION_CODE + ")");
        version.setTextSize(18);
        version.setGravity(Gravity.CENTER);
        root.addView(version);

        FrameLayout host = new FrameLayout(this);
        root.addView(host, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f));
        for (int i = 0; i < pages.length; i++) {
            pages[i] = column();
            host.addView(pages[i], new FrameLayout.LayoutParams(
                    FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT));
        }
        buildCounterPage();
        buildHistoryPage();
        buildSettingsPage();

        LinearLayout tabRow = new LinearLayout(this);
        tabRow.setOrientation(LinearLayout.HORIZONTAL);
        for (int i = 0; i < tabs.length; i++) {
            final int index = i;
            tabs[i] = new Button(this);
            tabs[i].setOnClickListener(v -> showPage(index));
            tabRow.addView(tabs[i], new LinearLayout.LayoutParams(0,
                    LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        }
        root.addView(tabRow);

        setContentView(root);
        showPage(page);
        render();
    }

    private void buildCounterPage() {
        status = text("Count: " + count, 22);
        status.setPadding(0, dp(16), 0, dp(16));
        pages[0].addView(status);

        addButton = new Button(this);
        addButton.setOnClickListener(v -> addCount());
        pages[0].addView(addButton);
    }

    private void buildHistoryPage() {
        historyView = text("", 15);
        historyView.setTypeface(Typeface.MONOSPACE, Typeface.NORMAL);
        historyView.setPadding(dp(12), dp(12), dp(12), dp(12));
        historyView.setBackgroundColor(0xFFE6EDF3);
        pages[1].addView(historyView, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f));

        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        undoButton = new Button(this);
        undoButton.setText("Undo");
        undoButton.setOnClickListener(v -> undoLast());
        row.addView(undoButton, new LinearLayout.LayoutParams(0,
                LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        clearButton = new Button(this);
        clearButton.setText("Clear");
        clearButton.setOnClickListener(v -> {
            history.clear();
            render();
        });
        row.addView(clearButton, new LinearLayout.LayoutParams(0,
                LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        pages[1].addView(row);
    }

    private void buildSettingsPage() {
        pages[2].addView(text("Count step", 18));

        stepGroup = new RadioGroup(this);
        TreeSet<Integer> options = new TreeSet<>();
        options.add(BuildConfig.COUNTER_STEP);
        options.add(1);
        options.add(2);
        options.add(5);
        for (int option : options) {
            RadioButton radio = new RadioButton(this);
            radio.setId(View.generateViewId());
            radio.setTag(option);
            radio.setText("Add " + option + " per tap");
            stepGroup.addView(radio);
            if (option == step) {
                stepGroup.check(radio.getId());
            }
        }
        stepGroup.setOnCheckedChangeListener((group, checkedId) -> {
            View checked = group.findViewById(checkedId);
            if (checked != null) {
                step = (Integer) checked.getTag();
                render();
            }
        });
        pages[2].addView(stepGroup);

        Button resetButton = new Button(this);
        resetButton.setText("Reset count");
        resetButton.setOnClickListener(v -> {
            count = 0;
            history.clear();
            render();
        });
        pages[2].addView(resetButton);
    }

    private void showPage(int index) {
        page = index;
        for (int i = 0; i < pages.length; i++) {
            pages[i].setVisibility(i == index ? View.VISIBLE : View.GONE);
            tabs[i].setText((i == index ? "● " : "") + TABS[i]);
        }
    }

    private void addCount() {
        count += step;
        history.add(0, LocalTime.now().format(TIME) + "|" + step + "|" + count);
        if (history.size() > HISTORY_LIMIT) {
            history.remove(history.size() - 1);
        }
        render();
    }

    private void undoLast() {
        if (history.isEmpty()) {
            return;
        }
        String[] parts = history.remove(0).split("\\|");
        count -= Integer.parseInt(parts[1]);
        render();
    }

    private void render() {
        status.setText("Count: " + count);
        addButton.setText("Add " + step);

        StringBuilder log = new StringBuilder();
        int shown = Math.min(history.size(), HISTORY_LINES);
        for (int i = 0; i < shown; i++) {
            String[] parts = history.get(i).split("\\|");
            log.append(parts[0]).append("  +").append(parts[1]).append("  → ").append(parts[2]).append('\n');
        }
        if (history.isEmpty()) {
            log.append("No counts yet.\nTap Add on the Counter page.");
        } else if (history.size() > shown) {
            log.append("… and ").append(history.size() - shown).append(" more");
        }
        historyView.setText(log.toString().trim());
        undoButton.setEnabled(!history.isEmpty());
        clearButton.setEnabled(!history.isEmpty());
    }

    private LinearLayout column() {
        LinearLayout column = new LinearLayout(this);
        column.setOrientation(LinearLayout.VERTICAL);
        column.setGravity(Gravity.CENTER);
        return column;
    }

    private TextView text(String value, float size) {
        TextView view = new TextView(this);
        view.setText(value);
        view.setTextSize(size);
        view.setGravity(Gravity.CENTER);
        return view;
    }

    private int dp(float value) {
        return (int) (value * getResources().getDisplayMetrics().density);
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        outState.putInt("count", count);
        outState.putInt("step", step);
        outState.putInt("page", page);
        outState.putStringArrayList("history", history);
        super.onSaveInstanceState(outState);
    }
}
