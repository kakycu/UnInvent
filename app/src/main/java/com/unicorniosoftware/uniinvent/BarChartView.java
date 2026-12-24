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
import java.util.Locale;

public class BarChartView extends View {
    private final Paint barPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint textPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint amountPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint axisPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final List<Double> values = new ArrayList<>();
    private final List<String> labels = new ArrayList<>();

    public BarChartView(Context context) { super(context); init(); }
    public BarChartView(Context context, AttributeSet attrs) { super(context, attrs); init(); }

    private void init() {
        boolean dark = Ui.isDark(getContext());
        // Barras con color propio en cada tema: verde Bootstrap en oscuro, azul en claro.
        barPaint.setColor(dark ? 0xFF198754 : 0xFF3B82F6);
        textPaint.setColor(dark ? 0xFFD2D2D2 : Ui.DIM);
        textPaint.setTextAlign(Paint.Align.CENTER);
        amountPaint.setColor(dark ? 0xFFFFFFFF : Ui.TEXT);
        amountPaint.setTextAlign(Paint.Align.CENTER);
        amountPaint.setTypeface(android.graphics.Typeface.DEFAULT_BOLD);
        axisPaint.setColor(dark ? 0xFF444444 : Ui.LINE);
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
        float density = getResources().getDisplayMetrics().density;
        int n = values.size();
        float pad = 12f * density;
        boolean compact = n > 14;
        float labelSize = compact ? 8f * density : 12f * density;
        float amountSize = compact ? 7f * density : 10f * density;
        boolean dark = Ui.isDark(getContext());
        textPaint.setTextSize(labelSize);
        amountPaint.setTextSize(amountSize);
        amountPaint.setColor(compact || dark ? 0xFFFFFFFF : Ui.TEXT);

        float bottom = h - (labelSize + 6f * density);
        double max = 0;
        for (double v : values) if (v > max) max = v;
        if (max == 0) max = 1;

        float slot = (w - 2 * pad) / n;
        float barW = slot * 0.62f;
        for (int i = 0; i < n; i++) {
            double v = values.get(i);
            float bh = (float) (v / max * (bottom - pad - amountSize - 4f * density));
            if (bh < 2f * density) bh = 2f * density;
            float left = pad + i * slot + (slot - barW) / 2f;
            float top = bottom - bh;
            RectF r = new RectF(left, top, left + barW, bottom);
            canvas.drawRoundRect(r, 6f, 6f, barPaint);

            String amt = String.format(Locale.US, "%.0f", v);
            if (compact) {
                // monto vertical centrado en la barra
                canvas.save();
                canvas.rotate(-90f, left + barW / 2f, top + bh / 2f);
                canvas.drawText(amt, left + barW / 2f, top + bh / 2f + amountSize / 3f, amountPaint);
                canvas.restore();
            } else {
                float textY = Math.max(amountSize, top - 3f * density);
                canvas.drawText(amt, left + barW / 2f, textY, amountPaint);
            }

            if (i < labels.size()) {
                String lbl = labels.get(i);
                if (compact) {
                    canvas.save();
                    canvas.rotate(-90f, left + barW / 2f, bottom + labelSize);
                    canvas.drawText(lbl, left + barW / 2f, bottom + labelSize + labelSize / 3f, textPaint);
                    canvas.restore();
                } else {
                    canvas.drawText(lbl, left + barW / 2f, bottom + labelSize + 2f * density, textPaint);
                }
            }
        }
        canvas.drawLine(pad, bottom, w - pad, bottom, axisPaint);
    }
}
