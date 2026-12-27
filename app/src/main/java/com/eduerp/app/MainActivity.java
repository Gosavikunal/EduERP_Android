package com.eduerp.app;

import android.app.Activity;
import android.content.Intent;
import android.database.Cursor;
import android.net.Uri;
import android.os.Bundle;
import android.provider.OpenableColumns;
import android.view.Gravity;
import android.view.View;
import android.view.animation.AlphaAnimation;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import com.eduerp.app.data.Models;
import com.eduerp.app.data.Session;
import com.eduerp.app.screens.Registry;
import com.eduerp.app.ui.Page;
import com.eduerp.app.ui.Screen;
import com.eduerp.app.ui.Ui;
import java.util.ArrayDeque;
import java.util.Deque;

/** Single activity: top bar, screen content, bottom navigation, drawer and confirm sheet. */
public class MainActivity extends Activity {
    public interface FilePicked { void onFile(String fileName); }

    private static final int PICK_FILE = 7;
    private final Deque<String[]> stack = new ArrayDeque<>();
    private String page = "splash", arg = null;
    private FilePicked filePicked;
    private ScrollView scroll;
    private LinearLayout content;
    private TextView toastView;
    private final Runnable hideToast = new Runnable() { @Override public void run() { toastView.setVisibility(View.GONE); } };

    @Override protected void onCreate(Bundle saved) {
        super.onCreate(saved);
        setContentView(R.layout.activity_main);
        Ui.applyFont(findViewById(android.R.id.content));
        scroll = (ScrollView) findViewById(R.id.scroll);
        content = (LinearLayout) findViewById(R.id.content);
        toastView = (TextView) findViewById(R.id.toast);
        findViewById(R.id.shade).setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { closeOverlays(); }
        });
        findViewById(R.id.sheet_cancel).setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { closeOverlays(); }
        });
        render(true);
    }

    /* ---------- navigation ---------- */
    public String currentArg() { return arg; }

    public void go(String target, String targetArg) {
        closeOverlays();
        if (target.equals(page) && (targetArg == null ? arg == null : targetArg.equals(arg))) return;
        if (target.equals("dashboard")) stack.clear(); else stack.push(new String[]{page, arg});
        show(target, targetArg);
    }
    /** Open a screen without adding the current one to history. */
    public void replace(String target, String targetArg) { closeOverlays(); show(target, targetArg); }
    public void clearHistory() { stack.clear(); }
    public boolean inHistory(String id) { for (String[] s : stack) if (s[0].equals(id)) return true; return false; }
    private void show(String target, String targetArg) {
        page = target; arg = targetArg; Session.ui.clear();
        render(true);
    }
    public void back() {
        closeOverlays();
        if (stack.isEmpty()) {
            if (page.equals("dashboard") || page.equals("splash") || page.equals("welcome")) finish();
            else show(Session.loggedIn ? "dashboard" : "welcome", null);
            return;
        }
        String[] previous = stack.pop();
        show(previous[0], previous[1]);
    }
    public void refresh() { render(false); }
    @Override public void onBackPressed() {
        if (findViewById(R.id.shade).getVisibility() == View.VISIBLE) closeOverlays(); else back();
    }

    public void chooseInstitution(String inst) { Session.inst = inst; go("institution", null); }
    public void chooseRole(String role) { Session.role = role; Session.loggedIn = true; stack.clear(); replace("dashboard", null); }
    public void logout() { Session.loggedIn = false; stack.clear(); replace("welcome", null); }

    private void render(boolean fresh) {
        final int y = scroll.getScrollY();
        content.removeAllViews();
        Screen screen = Registry.get(page);
        if (screen == null) screen = Registry.get("access-denied");
        else if (!screen.open && !Session.loggedIn) screen = Registry.get("session-expired");
        else if (!screen.allowed()) screen = Registry.get("access-denied");
        screen.build(new Page(this, content), arg);
        chrome();
        scroll.post(new Runnable() { @Override public void run() { scroll.scrollTo(0, 0); } });
        if (fresh) {
            AlphaAnimation a = new AlphaAnimation(0f, 1f); a.setDuration(220); content.startAnimation(a);
        } else scroll.post(new Runnable() { @Override public void run() { scroll.scrollTo(0, y); } });
    }

    private void chrome() {
        final Screen screen = Registry.get(page);
        boolean open = !Session.loggedIn || (screen != null && screen.open);
        boolean home = page.equals("dashboard");
        View top = findViewById(R.id.top), left = findViewById(R.id.btn_left), bell = findViewById(R.id.btn_bell), right = findViewById(R.id.btn_right);
        ImageView leftImg = (ImageView) findViewById(R.id.img_left), rightImg = (ImageView) findViewById(R.id.img_right);
        TextView title = (TextView) findViewById(R.id.title), sub = (TextView) findViewById(R.id.subtitle);
        top.setVisibility(page.equals("splash") ? View.GONE : View.VISIBLE);
        bell.setVisibility(open ? View.GONE : View.VISIBLE);
        right.setVisibility(open ? View.GONE : View.VISIBLE);

        final boolean showBack = !home && !(open && stack.isEmpty());
        if (showBack) { leftImg.setImageResource(R.drawable.nav_back); leftImg.clearColorFilter(); }
        else if (home) { leftImg.setImageResource(R.drawable.nav_menu); leftImg.clearColorFilter(); }
        else { Ui.icon(leftImg, "cap"); leftImg.clearColorFilter(); }
        left.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { if (showBack) back(); else if (Session.loggedIn && page.equals("dashboard")) openDrawer(); }
        });

        if (open) { title.setText("EduERP"); sub.setText(page.equals("welcome") ? "School & College ERP" : Session.instName()); }
        else if (home) { title.setText(Session.instName()); sub.setText(Session.year + " · " + Session.role); }
        else { title.setText(screen == null ? "EduERP" : screen.title()); sub.setText(Session.instName() + " · " + Session.role); }

        boolean unread = false;
        for (Models.Notice n : Session.notices()) if (!n.read) unread = true;
        findViewById(R.id.dot).setVisibility(unread ? View.VISIBLE : View.GONE);
        bell.setOnClickListener(new View.OnClickListener() { @Override public void onClick(View v) { go("notifications", null); } });
        if (home) { Ui.icon(rightImg, Session.roleIcon(Session.role)); rightImg.clearColorFilter(); }
        else { rightImg.setImageResource(R.drawable.nav_menu); rightImg.clearColorFilter(); }
        right.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { if (page.equals("dashboard")) go("profile", null); else openDrawer(); }
        });
        bottomNav(open);
    }

    private void bottomNav(boolean hidden) {
        LinearLayout tabs = (LinearLayout) findViewById(R.id.tabs);
        tabs.removeAllViews();
        tabs.setVisibility(hidden ? View.GONE : View.VISIBLE);
        if (hidden) return;
        int i = 0;
        for (final String[] t : Registry.bottomTabs()) {          // {label, icon, screen}
            View v = getLayoutInflater().inflate(R.layout.view_navitem, tabs, false);
            Ui.applyFont(v);
            ImageView icon = (ImageView) v.findViewById(R.id.icon);
            TextView label = (TextView) v.findViewById(R.id.title);
            Ui.icon(icon, t[1]); label.setText(t[0]);
            boolean active = t[2].equals(page);
            if (active) label.setTextColor(Ui.BRAND);
            if (i == 2) {                                         // raised centre button
                View pad = v.findViewById(R.id.pad);
                pad.getLayoutParams().width = Ui.dp(this, 62);
                pad.getLayoutParams().height = Ui.dp(this, 62);
                pad.setBackgroundResource(R.drawable.bg_fab);
                pad.setElevation(Ui.dp(this, 6));
                ((LinearLayout.LayoutParams) pad.getLayoutParams()).topMargin = -Ui.dp(this, 30);
                icon.getLayoutParams().width = Ui.dp(this, 36);
                icon.getLayoutParams().height = Ui.dp(this, 36);
            } else {
                icon.setAlpha(active ? 1f : 0.75f);
                if (active) { icon.setScaleX(1.15f); icon.setScaleY(1.15f); }
            }
            v.setOnClickListener(new View.OnClickListener() { @Override public void onClick(View x) { go(t[2], null); } });
            tabs.addView(v);
            i++;
        }
    }

    /* ---------- drawer, confirm sheet, toast ---------- */
    private void openDrawer() {
        LinearLayout list = (LinearLayout) findViewById(R.id.drawer_list);
        list.removeAllViews();
        LinearLayout profile = Ui.box(this, true);
        profile.setGravity(Gravity.CENTER_VERTICAL);
        profile.setPadding(Ui.dp(this, 14), Ui.dp(this, 16), Ui.dp(this, 14), Ui.dp(this, 16));
        profile.setBackgroundResource(R.drawable.bg_grad);
        ImageView face = new ImageView(this); Ui.icon(face, Session.roleIcon(Session.role));
        profile.addView(face, Ui.lp(Ui.dp(this, 56), Ui.dp(this, 56)));
        LinearLayout who = Ui.box(this, false); who.setPadding(Ui.dp(this, 12), 0, 0, 0);
        who.addView(Ui.text(this, Session.personName(), 15, Ui.WHITE, "extrabold"));
        TextView s = Ui.text(this, Session.role + " · " + Session.instName() + "\n" + Session.year, 10, Ui.WHITE, "regular");
        s.setPadding(0, Ui.dp(this, 6), 0, 0);
        who.addView(s);
        profile.addView(who, Ui.weight());
        list.addView(profile);
        for (final String[] m : Registry.drawerItems()) {          // {id, title, icon}
            LinearLayout row = Ui.box(this, true);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setPadding(Ui.dp(this, 10), Ui.dp(this, 10), Ui.dp(this, 10), Ui.dp(this, 10));
            if (m[0].equals(page)) row.setBackground(Ui.round(0xFFEEECFF, Ui.dp(this, 16)));
            ImageView i = new ImageView(this); Ui.icon(i, m[2]);
            row.addView(i, Ui.lp(Ui.dp(this, 32), Ui.dp(this, 32)));
            TextView t = Ui.text(this, m[1], 13, Ui.INK, "bold"); t.setPadding(Ui.dp(this, 12), 0, 0, 0);
            row.addView(t);
            row.setOnClickListener(new View.OnClickListener() { @Override public void onClick(View v) { go(m[0], null); } });
            list.addView(row, Ui.lp(-1, -2));
        }
        TextView out = Ui.text(this, "Logout / Switch portal", 12, Ui.BRAND, "extrabold");
        out.setGravity(Gravity.CENTER);
        out.setBackground(Ui.round(0xFFEEECFF, Ui.dp(this, 16)));
        out.setOnClickListener(new View.OnClickListener() { @Override public void onClick(View v) { logout(); } });
        LinearLayout.LayoutParams lp = Ui.lp(-1, Ui.dp(this, 48)); lp.topMargin = Ui.dp(this, 14);
        list.addView(out, lp);
        findViewById(R.id.shade).setVisibility(View.VISIBLE);
        View drawer = findViewById(R.id.drawer);
        drawer.setVisibility(View.VISIBLE);
        drawer.setTranslationX(-Ui.dp(this, 310));
        drawer.animate().translationX(0).setDuration(220).start();
    }
    public void confirm(String title, String text, String yes, final Runnable action) {
        ((TextView) findViewById(R.id.sheet_title)).setText(title);
        ((TextView) findViewById(R.id.sheet_text)).setText(text);
        TextView ok = (TextView) findViewById(R.id.sheet_ok);
        ok.setText(yes);
        ok.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { closeOverlays(); action.run(); }
        });
        findViewById(R.id.shade).setVisibility(View.VISIBLE);
        findViewById(R.id.sheet).setVisibility(View.VISIBLE);
    }
    public void closeOverlays() {
        findViewById(R.id.shade).setVisibility(View.GONE);
        findViewById(R.id.drawer).setVisibility(View.GONE);
        findViewById(R.id.sheet).setVisibility(View.GONE);
    }
    public void toast(String text) {
        toastView.removeCallbacks(hideToast);
        toastView.setText(text);
        toastView.setVisibility(View.VISIBLE);
        toastView.postDelayed(hideToast, 2400);
    }

    /* ---------- file chooser ---------- */
    public void pickFile(FilePicked callback) {
        filePicked = callback;
        Intent i = new Intent(Intent.ACTION_GET_CONTENT).setType("*/*").addCategory(Intent.CATEGORY_OPENABLE);
        startActivityForResult(Intent.createChooser(i, "Choose file"), PICK_FILE);
    }
    @Override protected void onActivityResult(int request, int result, Intent data) {
        if (request != PICK_FILE || result != RESULT_OK || data == null || data.getData() == null || filePicked == null) return;
        Uri uri = data.getData();
        String name = "file";
        long size = 0;
        try (Cursor c = getContentResolver().query(uri, null, null, null, null)) {
            if (c != null && c.moveToFirst()) {
                int n = c.getColumnIndex(OpenableColumns.DISPLAY_NAME), s = c.getColumnIndex(OpenableColumns.SIZE);
                if (n >= 0) name = c.getString(n);
                if (s >= 0) size = c.getLong(s);
            }
        }
        if (size > 5 * 1024 * 1024) toast("File must be 5 MB or smaller"); else filePicked.onFile(name);
    }
}
