package com.eduerp.app.ui;

import android.content.Context;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import java.text.NumberFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

/** Fonts, colours, icons and small helpers. */
public final class Ui {
    private Ui() {}
    public static final int INK = 0xFF161A35, MUTED = 0xFF737A99, BRAND = 0xFF5B4CF0, WHITE = Color.WHITE, DANGER = 0xFFC81E3C, OK = 0xFF0B8A5C;
    private static final Map<String, Typeface> fonts = new HashMap<>();

    public static int dp(Context c, float v) { return Math.round(v * c.getResources().getDisplayMetrics().density); }

    public static Typeface font(Context c, String weight) {
        Typeface t = fonts.get(weight);
        if (t == null) { t = Typeface.createFromAsset(c.getAssets(), "fonts/" + weight + ".ttf"); fonts.put(weight, t); }
        return t;
    }
    /** Applies the app font to every TextView; android:tag="bold|extrabold" picks the weight. */
    public static void applyFont(View v) {
        if (v instanceof TextView) {
            Object tag = v.getTag();
            String w = "bold".equals(tag) || "extrabold".equals(tag) ? (String) tag : "regular";
            ((TextView) v).setTypeface(font(v.getContext(), w));
        }
        if (v instanceof ViewGroup) {
            ViewGroup g = (ViewGroup) v;
            for (int i = 0; i < g.getChildCount(); i++) applyFont(g.getChildAt(i));
        }
    }
    public static int drawable(Context c, String icon) {
        int id = c.getResources().getIdentifier("ic_" + icon.replace('-', '_'), "drawable", c.getPackageName());
        return id != 0 ? id : c.getResources().getIdentifier("ic_page", "drawable", c.getPackageName());
    }
    public static void icon(ImageView v, String name) { v.setImageResource(drawable(v.getContext(), name)); }

    /** {light tint, deeper tint, accent text} */
    public static int[] tone(String name) {
        switch (name) {
            case "purple": return new int[]{0xFFEEE8FF, 0xFFDED3FF, 0xFF6D45E0};
            case "green": return new int[]{0xFFDDF6EA, 0xFFC3EEDA, 0xFF0B8A5C};
            case "orange": return new int[]{0xFFFFEFD9, 0xFFFFE0B5, 0xFFB96200};
            case "pink": return new int[]{0xFFFFE6EF, 0xFFFFD1E1, 0xFFC92D69};
            case "red": return new int[]{0xFFFFE4E6, 0xFFFECDD3, 0xFFC81E3C};
            default: return new int[]{0xFFE4EEFF, 0xFFCFE0FF, 0xFF2F6BEA};
        }
    }
    public static String toneOf(String status) {
        switch (status) {
            case "Active": case "Paid": case "Present": case "Approved": case "Verified": case "Good": case "Submitted": case "Reviewed": case "Published": case "Read": return "green";
            case "Pending": case "Pending approval": case "Late": case "Draft": return "orange";
            case "Low": case "Absent": case "Overdue": case "Rejected": case "Disabled": case "Conflict": case "Not entered": return "red";
            case "New": case "Unread": return "purple";
            default: return "blue";
        }
    }
    public static GradientDrawable round(int color, float radiusPx) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color); d.setCornerRadius(radiusPx);
        return d;
    }
    public static GradientDrawable gradient(int from, int to, float radiusPx) {
        GradientDrawable d = new GradientDrawable(GradientDrawable.Orientation.TL_BR, new int[]{from, to});
        d.setCornerRadius(radiusPx);
        return d;
    }
    public static TextView text(Context c, String s, float sp, int color, String weight) {
        TextView t = new TextView(c);
        t.setText(s); t.setTextSize(sp); t.setTextColor(color); t.setIncludeFontPadding(false);
        t.setTypeface(font(c, weight));
        return t;
    }
    public static LinearLayout box(Context c, boolean horizontal) {
        LinearLayout l = new LinearLayout(c);
        l.setOrientation(horizontal ? LinearLayout.HORIZONTAL : LinearLayout.VERTICAL);
        l.setClipChildren(false); l.setClipToPadding(false);
        return l;
    }
    public static LinearLayout.LayoutParams lp(int w, int h) { return new LinearLayout.LayoutParams(w, h); }
    public static LinearLayout.LayoutParams weight() { return new LinearLayout.LayoutParams(0, -2, 1f); }

    public static String inr(int n) { return "₹" + NumberFormat.getIntegerInstance(new Locale("en", "IN")).format(n); }
    public static String date(String iso) {
        if (iso == null || iso.isEmpty()) return "—";
        try {
            return new SimpleDateFormat("dd MMM yyyy", Locale.ENGLISH).format(new SimpleDateFormat("yyyy-MM-dd", Locale.ENGLISH).parse(iso));
        } catch (ParseException e) { return iso; }
    }
}
