package com.example.embun.ui.calendar;

import android.content.Context;
import android.content.res.Configuration;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.util.AttributeSet;
import android.util.TypedValue;
import android.view.MotionEvent;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;

import com.example.embun.R;
import com.example.embun.util.MoodPalette;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

/**
 * Monthly mood heatmap. Renders a 7-column × N-row grid for the supplied
 * YearMonth, painting each date's mood as a small colored dot. Today gets a
 * subtle outline circle. Empty dates are rendered as plain numbers (no
 * "missed" treatment — per Embun's "no streak shame" principle).
 *
 * Header row showing day names is rendered by the parent layout, not this view.
 */
public class CalendarHeatmapView extends View {

    public interface OnDateClickListener {
        void onDateClicked(LocalDate date);
    }

    private static final int COLUMNS = 7;

    private YearMonth yearMonth = YearMonth.now();
    private Map<LocalDate, String> moodByDate = Collections.emptyMap();
    @Nullable
    private OnDateClickListener listener;

    private final Paint textPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint textPaintMuted = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint dotPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint todayOutline = new Paint(Paint.ANTI_ALIAS_FLAG);

    private float cellSize;
    private float dotRadius;
    private final RectF cellRect = new RectF();

    public CalendarHeatmapView(Context context) {
        this(context, null);
    }

    public CalendarHeatmapView(Context context, @Nullable AttributeSet attrs) {
        this(context, attrs, 0);
    }

    public CalendarHeatmapView(Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        initPaints();
    }

    private void initPaints() {
        textPaint.setColor(ContextCompat.getColor(getContext(), R.color.embun_text_primary));
        textPaint.setTextAlign(Paint.Align.CENTER);
        textPaint.setTextSize(spToPx(14));
        textPaint.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.NORMAL));

        textPaintMuted.setColor(ContextCompat.getColor(getContext(), R.color.embun_text_tertiary));
        textPaintMuted.setTextAlign(Paint.Align.CENTER);
        textPaintMuted.setTextSize(spToPx(14));

        dotPaint.setStyle(Paint.Style.FILL);

        todayOutline.setStyle(Paint.Style.STROKE);
        todayOutline.setStrokeWidth(dpToPx(1.5f));
        todayOutline.setColor(ContextCompat.getColor(getContext(), R.color.embun_accent_primary));
    }

    public void setYearMonth(YearMonth ym) {
        this.yearMonth = ym;
        requestLayout();
        invalidate();
    }

    public YearMonth getYearMonth() {
        return yearMonth;
    }

    public void setMoodData(Map<LocalDate, String> data) {
        this.moodByDate = data == null ? Collections.emptyMap() : new HashMap<>(data);
        invalidate();
    }

    public void setOnDateClickListener(@Nullable OnDateClickListener listener) {
        this.listener = listener;
    }

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        int width = MeasureSpec.getSize(widthMeasureSpec);
        int rows = rowCount();
        cellSize = width / (float) COLUMNS;
        dotRadius = cellSize * 0.18f;
        int height = (int) Math.ceil(cellSize * rows);
        setMeasuredDimension(width, height);
    }

    @Override
    protected void onDraw(@NonNull Canvas canvas) {
        super.onDraw(canvas);
        LocalDate firstOfMonth = yearMonth.atDay(1);
        int leadOffset = firstOfMonth.getDayOfWeek().getValue() - DayOfWeek.MONDAY.getValue();
        if (leadOffset < 0) leadOffset += 7;
        int daysInMonth = yearMonth.lengthOfMonth();
        LocalDate today = LocalDate.now();

        for (int day = 1; day <= daysInMonth; day++) {
            int index = leadOffset + (day - 1);
            int col = index % COLUMNS;
            int row = index / COLUMNS;
            float cx = col * cellSize + cellSize / 2f;
            float cy = row * cellSize + cellSize / 2f;

            LocalDate date = yearMonth.atDay(day);
            String mood = moodByDate.get(date);

            // Today outline
            if (date.equals(today)) {
                float r = cellSize * 0.42f;
                canvas.drawCircle(cx, cy, r, todayOutline);
            }

            // Mood dot (slightly below the number)
            if (mood != null) {
                dotPaint.setColor(ContextCompat.getColor(getContext(), MoodPalette.colorOf(mood)));
                canvas.drawCircle(cx, cy + cellSize * 0.25f, dotRadius, dotPaint);
            }

            // Day number — full color if today or has entry, muted otherwise
            Paint p = (mood != null || date.equals(today)) ? textPaint : textPaintMuted;
            float textY = cy - (p.descent() + p.ascent()) / 2f - cellSize * 0.08f;
            canvas.drawText(String.valueOf(day), cx, textY, p);
        }
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        if (event.getAction() != MotionEvent.ACTION_UP) {
            return super.onTouchEvent(event);
        }
        int col = (int) (event.getX() / cellSize);
        int row = (int) (event.getY() / cellSize);
        if (col < 0 || col >= COLUMNS || row < 0 || row >= rowCount()) return false;

        int leadOffset = yearMonth.atDay(1).getDayOfWeek().getValue() - DayOfWeek.MONDAY.getValue();
        if (leadOffset < 0) leadOffset += 7;
        int dayIndex = row * COLUMNS + col - leadOffset + 1;
        if (dayIndex < 1 || dayIndex > yearMonth.lengthOfMonth()) return false;

        LocalDate clicked = yearMonth.atDay(dayIndex);
        if (listener != null) listener.onDateClicked(clicked);
        return true;
    }

    private int rowCount() {
        int leadOffset = yearMonth.atDay(1).getDayOfWeek().getValue() - DayOfWeek.MONDAY.getValue();
        if (leadOffset < 0) leadOffset += 7;
        int totalCells = leadOffset + yearMonth.lengthOfMonth();
        return (int) Math.ceil(totalCells / (float) COLUMNS);
    }

    private float spToPx(float sp) {
        return TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_SP, sp, getResources().getDisplayMetrics());
    }

    private float dpToPx(float dp) {
        return TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, dp, getResources().getDisplayMetrics());
    }

    @Override
    protected void onConfigurationChanged(Configuration newConfig) {
        super.onConfigurationChanged(newConfig);
        // Re-resolve theme colors on light/dark switch.
        initPaints();
        invalidate();
    }
}
