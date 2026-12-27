package com.eduerp.app.screens;

import android.view.Gravity;
import android.view.View;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import android.widget.TextView;
import com.eduerp.app.ui.Page;
import com.eduerp.app.ui.Ui;

/** Calendar, register and timetable grids. */
final class Grid {
    private Grid() {}
    interface CellClick { void on(int row, int column); }

    /** cellDp = 0 shares the width equally, otherwise the grid scrolls sideways. First row is the header. */
    static void table(Page p, String[][] cells, String[][] tones, final CellClick click, int cellDp) {
        LinearLayout card = p.card();
        card.setPadding(p.dp(8), p.dp(8), p.dp(8), p.dp(8));
        LinearLayout table = Ui.box(p.act, false);
        for (int r = 0; r < cells.length; r++) {
            LinearLayout row = Ui.box(p.act, true);
            for (int c = 0; c < cells[r].length; c++) {
                String text = cells[r][c] == null ? "" : cells[r][c];
                String tone = tones[r][c];
                TextView t = Ui.text(p.act, text, 10, tone != null ? Ui.tone(tone)[2] : Ui.MUTED, "bold");
                t.setGravity(Gravity.CENTER);
                t.setPadding(p.dp(2), p.dp(4), p.dp(2), p.dp(4));
                if (r > 0 && !text.isEmpty()) t.setBackground(Ui.round(tone != null ? Ui.tone(tone)[0] : 0xFFF4F5FC, p.dp(11)));
                if (click != null && r > 0 && c > 0) {
                    final int rr = r, cc = c;
                    t.setOnClickListener(new View.OnClickListener() { @Override public void onClick(View v) { click.on(rr, cc); } });
                }
                LinearLayout.LayoutParams lp = cellDp == 0 ? new LinearLayout.LayoutParams(0, p.dp(r == 0 ? 24 : 42), 1f)
                        : Ui.lp(p.dp(c == 0 ? 56 : cellDp), p.dp(r == 0 ? 28 : 46));
                lp.setMargins(p.dp(2), p.dp(2), p.dp(2), p.dp(2));
                row.addView(t, lp);
            }
            table.addView(row);
        }
        if (cellDp == 0) card.addView(table, Ui.lp(-1, -2));
        else {
            HorizontalScrollView h = new HorizontalScrollView(p.act);
            h.addView(table);
            card.addView(h, Ui.lp(-1, -2));
        }
    }
}
