package com.unicorniosoftware.uniinvent;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.util.AttributeSet;
import android.view.View;
import java.util.ArrayList;
import java.util.List;

public class BarChartView extends View {
    private final Paint barPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint textPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint axisPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final List<Double> values = new ArrayList<>();
    private final List<String> labels = new ArrayList<>();

    public BarChartView(Context context) { super(context); init(); }
    public BarChartView(Context context, AttributeSet attrs) { super(context, attrs); init(); }

    private void init() {
        barPaint.setColor(0xFF4C8DFF);
        textPaint.setColor(0xFFD2D2D2);
        textPaint.setTextSize(24f);
        textPaint.setTextAlign(Paint.Align.CENTER);
        axisPaint.setColor(0xFF444444);
        axisPaint.setStrokeWidth(2f);
    }

    public void setData(List<String> lbls, List<Double> vals) {
        labels.clear(); values.clear();
        if (lbls != null) labels.addAll(lbls);
        if (vals != null) values.addAll(vals);
        invalidate();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        if (values.isEmpty()) return;
        int w = getWidth();
        int h = getHeight();
        float pad = 24f;
        float bottom = h - 40f;
        double max = 0;
        for (double v : values) if (v > max) max = v;
        if (max == 0) max = 1;
        int n = values.size();
        float slot = (w - 2 * pad) / n;
        float barW = slot * 0.6f;
        for (int i = 0; i < n; i++) {
            double v = values.get(i);
            float bh = (float) (v / max * (bottom - pad));
            float left = pad + i * slot + (slot - barW) / 2f;
            float top = bottom - bh;
            RectF r = new RectF(left, top, left + barW, bottom);
            canvas.drawRoundRect(r, 8f, 8f, barPaint);
            if (i < labels.size()) {
                canvas.drawText(labels.get(i), left + barW / 2f, bottom + 28f, textPaint);
            }
        }
        canvas.drawLine(pad, bottom, w - pad, bottom, axisPaint);
    }
}
