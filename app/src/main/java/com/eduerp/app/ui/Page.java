package com.eduerp.app.ui;

import android.animation.ObjectAnimator;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.View;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.HorizontalScrollView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import com.eduerp.app.MainActivity;
import com.eduerp.app.R;
import com.eduerp.app.data.Session;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/** Builds a screen from the XML component layouts, top to bottom. */
public class Page {
    public final MainActivity act;
    public final LinearLayout root;

    public Page(MainActivity act, LinearLayout root) { this.act = act; this.root = root; }

    public int dp(float v) { return Ui.dp(act, v); }

    public View inflate(int layout, android.view.ViewGroup parent) {
        View v = act.getLayoutInflater().inflate(layout, parent, false);
        Ui.applyFont(v);
        return v;
    }
    public <V extends View> V add(V v, int topMarginDp) {
        LinearLayout.LayoutParams lp = v.getLayoutParams() instanceof LinearLayout.LayoutParams
                ? (LinearLayout.LayoutParams) v.getLayoutParams() : new LinearLayout.LayoutParams(-1, -2);
        lp.topMargin = dp(topMarginDp);
        root.addView(v, lp);
        return v;
    }
    private void click(View v, final String screen, final String arg) {
        v.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View x) { act.go(screen, arg); }
        });
    }
    private static void click(View v, final Runnable r) {
        v.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View x) { r.run(); }
        });
    }
    private void floating(View v, int delay) {
        final ObjectAnimator a = ObjectAnimator.ofFloat(v, "translationY", 0, -dp(7), 0);
        a.setDuration(4000); a.setStartDelay(delay); a.setRepeatCount(ObjectAnimator.INFINITE);
        // run only while the icon is on screen, so old animations do not pile up
        v.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener() {
            @Override public void onViewAttachedToWindow(View x) { a.start(); }
            @Override public void onViewDetachedFromWindow(View x) { a.cancel(); }
        });
    }

    /* ---------- headers ---------- */
    public void banner(String title, String sub, String icon, String tone) { banner(title, sub, icon, tone, null); }
    public void banner(String title, String sub, String icon, String tone, String badge) {
        View v = inflate(R.layout.view_banner, root);
        int[] t = Ui.tone(tone);
        v.setBackground(Ui.gradient(t[1], t[0], dp(28)));
        ((TextView) v.findViewById(R.id.title)).setText(title);
        ((TextView) v.findViewById(R.id.sub)).setText(sub);
        Ui.icon((ImageView) v.findViewById(R.id.icon), icon);
        if (badge != null) {
            TextView b = (TextView) v.findViewById(R.id.badge);
            int[] bt = Ui.tone(Ui.toneOf(badge));
            b.setText(badge); b.setTextColor(bt[2]); b.setBackground(Ui.round(Ui.WHITE, dp(30))); b.setVisibility(View.VISIBLE);
        }
        add(v, 0);
    }
    public void hero(String title, String sub, String icon, String yearLabel, Runnable onYear) {
        View v = inflate(R.layout.view_hero, root);
        ((TextView) v.findViewById(R.id.title)).setText(title);
        ((TextView) v.findViewById(R.id.sub)).setText(sub);
        ImageView i = (ImageView) v.findViewById(R.id.icon);
        Ui.icon(i, icon); floating(i, 0);
        TextView y = (TextView) v.findViewById(R.id.year);
        y.setText(yearLabel); click(y, onYear);
        add(v, 0);
    }
    public void stage() {
        FrameLayout f = new FrameLayout(act);
        View circle = new View(act);
        circle.setBackground(Ui.gradient(Ui.WHITE, 0xFFDCD8FF, dp(120)));
        circle.setElevation(dp(6));
        f.addView(circle, new FrameLayout.LayoutParams(dp(210), dp(210), Gravity.CENTER));
        stageIcon(f, "school", 160, Gravity.CENTER, 0, 0, 0);
        stageIcon(f, "cap", 66, Gravity.TOP | Gravity.LEFT, 6, 26, 800);
        stageIcon(f, "books", 58, Gravity.TOP | Gravity.RIGHT, 10, 18, 1600);
        stageIcon(f, "trophy", 62, Gravity.BOTTOM | Gravity.RIGHT, 14, 10, 2400);
        stageIcon(f, "pencil", 52, Gravity.BOTTOM | Gravity.LEFT, 22, 16, 1200);
        root.addView(f, new LinearLayout.LayoutParams(-1, dp(250)));
    }
    private void stageIcon(FrameLayout f, String name, int size, int gravity, int mx, int my, int delay) {
        ImageView i = new ImageView(act);
        Ui.icon(i, name); i.setElevation(dp(8)); i.setOutlineProvider(null);
        FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(dp(size), dp(size), gravity);
        lp.setMargins(dp(mx), dp(my), dp(mx), dp(my));
        f.addView(i, lp);
        floating(i, delay);
    }
    public void lead(String title, String sub) {
        TextView t = Ui.text(act, title, 23, Ui.INK, "extrabold"); t.setGravity(Gravity.CENTER); add(t, 8);
        TextView s = Ui.text(act, sub, 12, Ui.MUTED, "regular"); s.setGravity(Gravity.CENTER); add(s, 8);
        root.addView(new View(act), new LinearLayout.LayoutParams(-1, dp(16)));
    }
    public void bigState(String icon, String title, String text) {
        ImageView i = new ImageView(act); Ui.icon(i, icon);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(dp(120), dp(120));
        lp.gravity = Gravity.CENTER_HORIZONTAL; i.setLayoutParams(lp);
        add(i, 30);
        TextView t = Ui.text(act, title, 19, Ui.INK, "extrabold"); t.setGravity(Gravity.CENTER); add(t, 16);
        TextView s = Ui.text(act, text, 12, Ui.MUTED, "regular"); s.setGravity(Gravity.CENTER); add(s, 8);
    }
    public void section(String title) { section(title, null, null); }
    public void section(String title, String action, Runnable r) {
        LinearLayout l = Ui.box(act, true);
        l.addView(Ui.text(act, title, 16, Ui.INK, "extrabold"), Ui.weight());
        if (action != null) {
            TextView a = Ui.text(act, action, 12, Ui.BRAND, "extrabold");
            a.setPadding(dp(8), dp(4), 0, dp(4)); click(a, r); l.addView(a);
        }
        add(l, 24);
        root.addView(new View(act), new LinearLayout.LayoutParams(-1, dp(12)));
    }

    /* ---------- grids ---------- */
    private LinearLayout gridRow(int top) {
        LinearLayout l = Ui.box(act, true);
        l.setBaselineAligned(false);
        add(l, top);
        return l;
    }
    /** items: {icon, value, label, tone, screen or null} */
    public void stats(List<String[]> items) {
        for (int i = 0; i < items.size(); i += 2) {
            LinearLayout row = gridRow(i == 0 ? 14 : 12);
            for (int j = 0; j < 2; j++) {
                if (i + j >= items.size()) { row.addView(new View(act), Ui.weight()); continue; }
                String[] s = items.get(i + j);
                View v = inflate(R.layout.view_stat, row);
                Ui.icon((ImageView) v.findViewById(R.id.icon), s[0]);
                v.findViewById(R.id.pad).setBackground(Ui.round(Ui.tone(s[3])[0], dp(16)));
                ((TextView) v.findViewById(R.id.value)).setText(s[1]);
                ((TextView) v.findViewById(R.id.label)).setText(s[2]);
                if (s.length > 4 && s[4] != null) click(v, s[4], null);
                if (j == 1) ((LinearLayout.LayoutParams) v.getLayoutParams()).leftMargin = dp(12);
                row.addView(v);
            }
        }
        root.addView(new View(act), new LinearLayout.LayoutParams(-1, dp(14)));
    }
    /** items: {icon, title, tone, screen, arg} */
    public void tiles(List<String[]> items) {
        for (int i = 0; i < items.size(); i += 2) {
            LinearLayout row = gridRow(12);
            for (int j = 0; j < 2; j++) {
                if (i + j >= items.size()) { row.addView(new View(act), Ui.weight()); continue; }
                final String[] s = items.get(i + j);
                View v = inflate(R.layout.view_tile, row);
                Ui.icon((ImageView) v.findViewById(R.id.icon), s[0]);
                v.findViewById(R.id.pad).setBackground(Ui.gradient(Ui.WHITE, Ui.tone(s[2])[1], dp(40)));
                ((TextView) v.findViewById(R.id.title)).setText(s[1]);
                if (s[3].startsWith("role:")) {
                    click(v, new Runnable() { @Override public void run() { act.chooseRole(s[3].substring(5)); } });
                } else click(v, s[3], s.length > 4 ? s[4] : null);
                if (j == 1) ((LinearLayout.LayoutParams) v.getLayoutParams()).leftMargin = dp(12);
                row.addView(v);
            }
        }
    }
    /** items: {screen, icon, title} */
    public void quick(List<String[]> items) {
        String[] tones = {"blue", "green", "purple", "pink", "orange"};
        LinearLayout row = gridRow(0);
        row.setGravity(Gravity.TOP);
        int i = 0;
        for (String[] s : items) {
            View v = inflate(R.layout.view_quick, row);
            View pad = v.findViewById(R.id.pad);
            pad.setBackground(Ui.gradient(Ui.WHITE, Ui.tone(tones[i++ % 5])[1], dp(22)));
            if (items.size() > 4) { pad.getLayoutParams().width = dp(56); pad.getLayoutParams().height = dp(56); }
            Ui.icon((ImageView) v.findViewById(R.id.icon), s[1]);
            ((TextView) v.findViewById(R.id.title)).setText(s[2]);
            click(v, s[0], null);
            row.addView(v);
        }
        for (; i < 4; i++) row.addView(new View(act), Ui.weight());
    }
    public void choose(String icon, String title, String sub, String tone, Runnable r) {
        View v = inflate(R.layout.view_choose, root);
        v.setBackground(Ui.gradient(Ui.tone(tone)[0], Ui.WHITE, dp(24)));
        Ui.icon((ImageView) v.findViewById(R.id.icon), icon);
        ((TextView) v.findViewById(R.id.title)).setText(title);
        ((TextView) v.findViewById(R.id.sub)).setText(sub);
        click(v, r);
        add(v, 12);
    }

    /* ---------- rows and lists ---------- */
    public View rowView(final Row r, android.view.ViewGroup parent) {
        View v = inflate(R.layout.view_row, parent);
        v.findViewById(R.id.pad).setBackground(Ui.round(Ui.tone(r.tone)[0], dp(16)));
        Ui.icon((ImageView) v.findViewById(R.id.icon), r.icon);
        ((TextView) v.findViewById(R.id.title)).setText(r.title);
        ((TextView) v.findViewById(R.id.sub)).setText(r.sub);
        TextView tag = (TextView) v.findViewById(R.id.tag);
        if (r.tag.isEmpty()) tag.setVisibility(View.GONE);
        else {
            int[] t = Ui.tone(r.tagTone != null ? r.tagTone : Ui.toneOf(r.tag));
            tag.setText(r.tag); tag.setTextColor(t[2]); tag.setBackground(Ui.round(t[0], dp(30)));
        }
        if (r.click != null) click(v, r.click);
        else if (r.screen != null) click(v, r.screen, r.arg);
        return v;
    }
    public View row(Row r) { return add(rowView(r, root), 10); }
    public void rows(List<Row> rows) { for (Row r : rows) row(r); }
    public void rows(List<Row> rows, String emptyText) { if (rows.isEmpty()) empty(emptyText); else rows(rows); }

    public void empty(String text) { empty(text, "inbox"); }
    public void empty(String text, String icon) { add(emptyView(text, icon), 14); }
    private View emptyView(String text, String icon) {
        LinearLayout l = Ui.box(act, false);
        l.setGravity(Gravity.CENTER_HORIZONTAL); l.setPadding(0, dp(16), 0, dp(16));
        ImageView i = new ImageView(act); Ui.icon(i, icon);
        l.addView(i, Ui.lp(dp(70), dp(70)));
        TextView t = Ui.text(act, text, 12, Ui.MUTED, "regular"); t.setGravity(Gravity.CENTER); t.setPadding(0, dp(8), 0, 0);
        l.addView(t);
        return l;
    }

    /** List with search box, status filter chips and A-Z sort. */
    public void list(final List<Row> data, String hint, boolean filters, String emptyText) {
        if (data.isEmpty()) { empty(emptyText); return; }
        final String[] filter = {"All"};
        final String[] query = {""};
        final boolean[] sorted = {false, false};           // {sorted, descending}
        final LinearLayout box = Ui.box(act, false);
        final TextView count = Ui.text(act, "", 11, Ui.MUTED, "regular");

        final Runnable refresh = new Runnable() {
            @Override public void run() {
                List<Row> shown = new ArrayList<>();
                for (Row r : data) {
                    boolean match = (r.title + " " + r.sub + " " + r.tag).toLowerCase(Locale.ENGLISH).contains(query[0]);
                    if (match && (filter[0].equals("All") || r.tag.equals(filter[0]))) shown.add(r);
                }
                if (sorted[0]) Collections.sort(shown, new Comparator<Row>() {
                    @Override public int compare(Row a, Row b) { return (sorted[1] ? -1 : 1) * a.title.compareToIgnoreCase(b.title); }
                });
                box.removeAllViews();
                for (Row r : shown) {
                    View v = rowView(r, box);
                    LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
                    lp.topMargin = dp(10);
                    box.addView(v, lp);
                }
                if (shown.isEmpty()) box.addView(emptyView("No search results", "search"));
                count.setText(shown.size() + " records");
            }
        };

        Set<String> tags = new LinkedHashSet<>();
        for (Row r : data) if (!r.tag.isEmpty()) tags.add(r.tag);
        if (filters && tags.size() > 1) {
            List<String> names = new ArrayList<>(); names.add("All"); names.addAll(tags);
            final List<TextView> pills = new ArrayList<>();
            LinearLayout strip = strip();
            for (final String n : names) {
                final TextView p = pill(n, n.equals("All"));
                p.setOnClickListener(new View.OnClickListener() {
                    @Override public void onClick(View v) {
                        filter[0] = n;
                        for (TextView o : pills) style(o, o == p);
                        refresh.run();
                    }
                });
                pills.add(p); strip.addView(p);
            }
        }
        View search = inflate(R.layout.view_search, root);
        EditText input = (EditText) search.findViewById(R.id.search);
        input.setHint(hint);
        input.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int a, int b, int c) {}
            @Override public void onTextChanged(CharSequence s, int a, int b, int c) {}
            @Override public void afterTextChanged(Editable s) { query[0] = s.toString().toLowerCase(Locale.ENGLISH); refresh.run(); }
        });
        add(search, 12);
        LinearLayout bar = Ui.box(act, true);
        bar.addView(count, Ui.weight());
        final TextView sort = Ui.text(act, "Sort A–Z ⇅", 11, Ui.BRAND, "extrabold");
        sort.setPadding(dp(8), dp(6), 0, dp(6));
        click(sort, new Runnable() {
            @Override public void run() {
                sorted[1] = sorted[0] && !sorted[1]; sorted[0] = true;
                sort.setText(sorted[1] ? "Sort A–Z ⇅" : "Sort Z–A ⇅");
                refresh.run();
            }
        });
        bar.addView(sort);
        add(bar, 6);
        add(box, 0);
        refresh.run();
    }

    /* ---------- chips and tabs ---------- */
    private LinearLayout strip() {
        HorizontalScrollView h = new HorizontalScrollView(act);
        h.setHorizontalScrollBarEnabled(false); h.setClipToPadding(false);
        LinearLayout l = Ui.box(act, true);
        l.setPadding(dp(2), dp(3), dp(2), dp(5));
        h.addView(l);
        add(h, 10);
        return l;
    }
    private TextView pill(String label, boolean on) {
        TextView p = Ui.text(act, label, 11, Ui.MUTED, "bold");
        p.setPadding(dp(14), dp(10), dp(14), dp(10));
        LinearLayout.LayoutParams lp = Ui.lp(-2, -2); lp.rightMargin = dp(8); p.setLayoutParams(lp);
        style(p, on);
        return p;
    }
    private void style(TextView p, boolean on) {
        p.setTextColor(on ? Ui.WHITE : Ui.MUTED);
        p.setBackground(Ui.round(on ? Ui.BRAND : Ui.WHITE, dp(30)));
        p.setElevation(dp(2));
    }
    /** Returns the selected name; selecting another one redraws the screen. */
    public String tabs(final String key, List<String> names) {
        String current = Session.ui.containsKey(key) ? Session.ui.get(key) : names.get(0);
        LinearLayout l = strip();
        for (final String n : names) {
            TextView p = pill(n, n.equals(current));
            click(p, new Runnable() { @Override public void run() { Session.ui.put(key, n); act.refresh(); } });
            l.addView(p);
        }
        return current;
    }

    /* ---------- cards ---------- */
    public LinearLayout card() {
        LinearLayout l = Ui.box(act, false);
        l.setPadding(dp(18), dp(14), dp(18), dp(14));
        l.setBackgroundResource(R.drawable.bg_card);
        l.setElevation(dp(3));
        add(l, 12);
        return l;
    }
    public void paragraph(String text) {
        TextView t = Ui.text(act, text, 13, Ui.INK, "regular");
        t.setLineSpacing(0, 1.4f);
        card().addView(t);
    }
    /** pairs: label, value, label, value ... */
    public void kv(String... pairs) { keyValues(card(), pairs); }
    public void keyValues(LinearLayout into, String... pairs) {
        for (int i = 0; i + 1 < pairs.length; i += 2) {
            LinearLayout l = Ui.box(act, true);
            l.setPadding(0, dp(10), 0, dp(10));
            l.addView(Ui.text(act, pairs[i], 12, Ui.MUTED, "regular"));
            TextView v = Ui.text(act, pairs[i + 1] == null ? "—" : pairs[i + 1], 12, Ui.INK, "bold");
            v.setGravity(Gravity.RIGHT);
            LinearLayout.LayoutParams lp = Ui.weight(); lp.leftMargin = dp(14);
            l.addView(v, lp);
            into.addView(l);
            if (i + 2 < pairs.length) {
                View line = new View(act); line.setBackgroundColor(0xFFECEEF8);
                into.addView(line, Ui.lp(-1, dp(1)));
            }
        }
    }
    /** items: {label, percent, right text (optional)} */
    public void bars(String[][] items) {
        LinearLayout c = card();
        for (String[] b : items) {
            LinearLayout top = Ui.box(act, true);
            top.setPadding(0, dp(7), 0, dp(7));
            top.addView(Ui.text(act, b[0], 12, Ui.INK, "bold"), Ui.weight());
            top.addView(Ui.text(act, b.length > 2 ? b[2] : b[1] + "%", 12, Ui.INK, "bold"));
            c.addView(top);
            int pct = Math.min(100, Integer.parseInt(b[1]));
            LinearLayout track = Ui.box(act, true);
            track.setBackground(Ui.round(0xFFECEEF8, dp(9)));
            View fill = new View(act);
            fill.setBackground(Ui.gradient(0xFF4F46E5, 0xFFA366F7, dp(9)));
            track.setWeightSum(100);
            track.addView(fill, new LinearLayout.LayoutParams(0, -1, pct));
            c.addView(track, Ui.lp(-1, dp(9)));
        }
    }
    public void ring(int percent, String title, String body) {
        LinearLayout c = card();
        c.setOrientation(LinearLayout.HORIZONTAL);
        c.setGravity(Gravity.CENTER_VERTICAL);
        c.addView(new RingView(act, percent), Ui.lp(dp(104), dp(104)));
        LinearLayout t = Ui.box(act, false);
        t.addView(Ui.text(act, title, 13, Ui.INK, "extrabold"));
        TextView b = Ui.text(act, body, 11, Ui.MUTED, "regular"); b.setPadding(0, dp(8), 0, 0); b.setLineSpacing(0, 1.4f);
        t.addView(b);
        LinearLayout.LayoutParams lp = Ui.weight(); lp.leftMargin = dp(18);
        c.addView(t, lp);
    }
    public void note(String text) { note(text, "purple"); }
    public void note(String text, String tone) {
        TextView t = Ui.text(act, text, 12, Ui.tone(tone)[2], "bold");
        t.setLineSpacing(0, 1.3f);
        t.setPadding(dp(14), dp(12), dp(14), dp(12));
        t.setBackground(Ui.round(Ui.tone(tone)[0], dp(18)));
        add(t, 12);
    }
    public void hint(String text) {
        TextView t = Ui.text(act, text, 11, Ui.MUTED, "regular");
        t.setGravity(Gravity.CENTER); add(t, 10);
    }
    public void link(String text, final String screen) {
        TextView t = Ui.text(act, text, 12, Ui.BRAND, "extrabold");
        t.setGravity(Gravity.CENTER); t.setPadding(0, dp(10), 0, dp(10));
        click(t, screen, null); add(t, 6);
    }

    /* ---------- buttons ---------- */
    public TextView buttonView(String label, String style, final Runnable r) {
        TextView b = Ui.text(act, label, 13, style.equals("light") ? Ui.BRAND : Ui.WHITE, "extrabold");
        b.setGravity(Gravity.CENTER); b.setMinHeight(dp(52)); b.setPadding(dp(8), dp(8), dp(8), dp(8));
        if (style.equals("light")) b.setBackground(Ui.round(Ui.WHITE, dp(18)));
        else if (style.equals("ok")) b.setBackground(Ui.round(Ui.OK, dp(18)));
        else if (style.equals("danger")) b.setBackground(Ui.round(Ui.DANGER, dp(18)));
        else b.setBackgroundResource(R.drawable.bg_button);
        b.setElevation(dp(3));
        click(b, r);
        return b;
    }
    public void button(String label, Runnable r) { add(buttonView(label, "", r), 16); }
    public void lightButton(String label, Runnable r) { add(buttonView(label, "light", r), 12); }
    public void button(String label, final String screen) { button(label, screen, null); }
    public void button(String label, final String screen, final String arg) { button(label, nav(screen, arg)); }
    public void lightButton(String label, String screen) { lightButton(label, nav(screen, null)); }
    public Runnable nav(final String screen, final String arg) {
        return new Runnable() { @Override public void run() { act.go(screen, arg); } };
    }
    /** Two buttons side by side. */
    public LinearLayout pair(TextView a, TextView b) {
        LinearLayout l = Ui.box(act, true);
        l.addView(a, Ui.weight());
        LinearLayout.LayoutParams lp = Ui.weight(); lp.leftMargin = dp(10);
        l.addView(b, lp);
        return add(l, 14);
    }
}
