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
import java.util.Collections;

/**
 * Our own View: a line chart of the best result in every workout.
 * The old workouts are on the left, the new ones are on the right.
 *
 */
public class ProgressChartView extends View {

    private ArrayList<Double> results = new ArrayList<>();
    private ArrayList<String> dates = new ArrayList<>();
    private Paint linePaint;
    private Paint gridPaint;
    private Paint textPaint;
    /** How many pixels are in one dp on this phone. */
    private float density;
    /** Free space around the line, the text is drawn there. */
    private float space;

    /** Android calls this constructor when it reads the XML layout. */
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
        // sp and not dp: the text grows with the font size of the phone.
        textPaint.setTextSize(TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_SP, 12, getResources().getDisplayMetrics()));
    }

    /** Every result has its date at the same place in the other list. */
    public void setData(ArrayList<Double> results, ArrayList<String> dates) {
        this.results = results;
        this.dates = dates;
        // Asks Android to call onDraw again.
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

    /** Three thin lines: at the biggest result, in the middle and at the smallest result. */
    private void drawGrid(Canvas canvas) {
        float height = getHeight() - 2 * space;
        for (int i = 0; i < 3; i++) {
            float y = space + height * i / 2;
            canvas.drawLine(space, y, getWidth(), y, gridPaint);
        }
    }

    /** Writes the biggest and the smallest result on the left, and two dates below. */
    private void drawLabels(Canvas canvas) {
        double max = Collections.max(results);
        double min = Collections.min(results);
        canvas.drawText(String.valueOf(max), 0, findY(max), textPaint);
        canvas.drawText(String.valueOf(min), 0, findY(min), textPaint);

        int last = dates.size() - 1;
        canvas.drawText(dates.get(0), space, getHeight(), textPaint);
        if (last > 0) {
            float textWidth = textPaint.measureText(dates.get(last));
            canvas.drawText(dates.get(last), getWidth() - textWidth, getHeight(), textPaint);
        }
    }

    /** The points stand at equal distances from left to right. */
    private float findX(int position) {
        if (results.size() == 1) {
            return space;
        }
        float width = getWidth() - 1.5f * space;
        return space + width * position / (results.size() - 1);
    }

    /** The biggest result is at the top. On the screen y grows down, so we subtract. */
    private float findY(double result) {
        double max = Collections.max(results);
        double min = Collections.min(results);
        // All the results are equal: a flat line in the middle, without dividing by 0.
        if (max == min) {
            return getHeight() / 2f;
        }
        float height = getHeight() - 2 * space;
        double part = (result - min) / (max - min);
        return (float) (getHeight() - space - height * part);
    }
}
