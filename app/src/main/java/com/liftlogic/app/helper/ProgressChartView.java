package com.liftlogic.app.helper;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.util.AttributeSet;
import android.util.TypedValue;
import android.view.View;

import androidx.core.content.res.ResourcesCompat;

import com.liftlogic.app.R;

import java.util.ArrayList;

public class ProgressChartView extends View {

    private ArrayList<Double> results = new ArrayList<>();
    private ArrayList<String> dates = new ArrayList<>();
    private double max;
    private double min;
    private Paint linePaint;
    private Paint gridPaint;
    private Paint textPaint;
    private float density;
    private float space;

    public ProgressChartView(Context context, AttributeSet attrs) {
        super(context, attrs);
        density = getResources().getDisplayMetrics().density;
        space = 48 * density;

        linePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        linePaint.setColor(context.getColor(R.color.volt));
        linePaint.setStrokeWidth(2.25f * density);
        linePaint.setStrokeCap(Paint.Cap.ROUND);

        gridPaint = new Paint();
        gridPaint.setColor(context.getColor(R.color.outline));
        gridPaint.setStrokeWidth(density);

        textPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        textPaint.setColor(context.getColor(R.color.text_secondary));
        textPaint.setTypeface(ResourcesCompat.getFont(context, R.font.geist_regular));
        textPaint.setTextSize(TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_SP, 12, getResources().getDisplayMetrics()));
    }

    public void setData(ArrayList<Double> results, ArrayList<String> dates) {
        this.results = results;
        this.dates = dates;
        max = 0;
        min = Double.MAX_VALUE;
        for (double result : results) {
            if (result > max) {
                max = result;
            }
            if (result < min) {
                min = result;
            }
        }
        invalidate();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        if (results.isEmpty()) {
            canvas.drawText(getContext().getString(R.string.no_results), space, getHeight() / 2f, textPaint);
            return;
        }
        drawGrid(canvas);
        for (int i = 0; i < results.size(); i++) {
            float x = findX(i);
            float y = findY(results.get(i));
            canvas.drawCircle(x, y, 4 * density, linePaint);
            if (i > 0) {
                canvas.drawLine(findX(i - 1), findY(results.get(i - 1)), x, y, linePaint);
            }
        }
        drawLabels(canvas);
    }

    private void drawGrid(Canvas canvas) {
        float height = getHeight() - 2 * space;
        for (int i = 0; i < 3; i++) {
            float y = space + height * i / 2;
            canvas.drawLine(space, y, getWidth(), y, gridPaint);
        }
    }

    private void drawLabels(Canvas canvas) {
        canvas.drawText(String.valueOf(max), 0, findY(max), textPaint);
        canvas.drawText(String.valueOf(min), 0, findY(min), textPaint);

        int last = dates.size() - 1;
        canvas.drawText(dates.get(0), space, getHeight(), textPaint);
        if (last > 0) {
            float textWidth = textPaint.measureText(dates.get(last));
            canvas.drawText(dates.get(last), getWidth() - textWidth, getHeight(), textPaint);
        }
    }

    private float findX(int position) {
        if (results.size() == 1) {
            return space;
        }
        float width = getWidth() - 1.5f * space;
        return space + width * position / (results.size() - 1);
    }

    private float findY(double result) {
        if (max == min) {
            return getHeight() / 2f;
        }
        float height = getHeight() - 2 * space;
        double part = (result - min) / (max - min);
        return (float) (getHeight() - space - height * part);
    }
}
