package com.eduerp.app.ui;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.view.View;

/** Circular percentage indicator. */
public class RingView extends View {
    private final int percent;
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);

    public RingView(Context c, int percent) { super(c); this.percent = percent; }

    @Override protected void onDraw(Canvas canvas) {
        float stroke = Ui.dp(getContext(), 13), size = Math.min(getWidth(), getHeight());
        RectF r = new RectF(stroke / 2, stroke / 2, size - stroke / 2, size - stroke / 2);
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(stroke);
        paint.setColor(0xFFE9EAF7);
        canvas.drawArc(r, 0, 360, false, paint);
        paint.setColor(Ui.BRAND);
        canvas.drawArc(r, -90, percent * 3.6f, false, paint);
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(Ui.INK);
        paint.setTextSize(Ui.dp(getContext(), 18));
        paint.setTextAlign(Paint.Align.CENTER);
        paint.setTypeface(Ui.font(getContext(), "extrabold"));
        canvas.drawText(percent + "%", size / 2, size / 2 + Ui.dp(getContext(), 6), paint);
    }
}
