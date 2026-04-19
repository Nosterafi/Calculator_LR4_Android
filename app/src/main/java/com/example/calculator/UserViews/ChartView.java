package com.example.calculator.UserViews;

import android.content.Context;
import android.content.res.Resources;
import android.content.res.TypedArray;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Point;
import android.graphics.PointF;
import android.util.AttributeSet;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;

import com.example.calculator.R;

import org.jetbrains.annotations.NotNull;

public class ChartView extends View {
    // Единичный отрезок = 3 клетки
    private Paint gridPaint;
    private Paint chartPaint;
    private Paint axisPaint;
    private Paint textPaint;
    private Paint pointsPaint;

    private Point centerPos;
    private int cageSize;
    private int unitsPerCage;
    private int breakThreshold;
    private PointF[] curChart;
    private PointF[] singlePoints;

    public ChartView(Context context) {
        super(context);
        init(null);
    }

    public ChartView(Context context, AttributeSet attrs) {
        super(context, attrs);
        init(attrs);
    }

    public ChartView(Context context, AttributeSet attrs, int defStyle) {
        super(context, attrs, defStyle);
        init(attrs);
    }

    public void setChart(@NonNull PointF[] points){
        curChart = points.clone();
        invalidate();
    }

    public void markPoints(@NonNull PointF[] points){
        singlePoints = points.clone();
        invalidate();
    }

    private void init(AttributeSet attrs) {
        try (TypedArray a = getContext().obtainStyledAttributes(attrs, R.styleable.ChartView)){
            var res = getResources();
            setPaints(res, a);

            cageSize = res.getInteger(R.integer.chart_cage_size);
            unitsPerCage = res.getInteger(R.integer.chart_units_per_cage);

            var defaultThreshold = res.getInteger(R.integer.chart_default_break_threshold);
            breakThreshold = a.getInt(R.styleable.ChartView_breakThreshold, defaultThreshold);
        }
    }

    private void setPaints(@NonNull Resources res, @NonNull TypedArray a){
        var gridCol = ContextCompat.getColor(getContext(), R.color.chart_grid_color);
        var axisCol = ContextCompat.getColor(getContext(), R.color.chart_axis_color);
        var defaultChartCol = ContextCompat.getColor(getContext(), R.color.chart_default_chart_color);
        var defaultPointsCol = ContextCompat.getColor(getContext(), R.color.chart_default_points_color);
        var defaultLabelsSize = res.getInteger(R.integer.chart_labels_size);

        gridPaint = new Paint();
        gridPaint.setColor(gridCol);
        gridPaint.setStrokeWidth(res.getInteger(R.integer.chart_grid_stroke_width));

        axisPaint = new Paint();
        axisPaint.setColor(axisCol);
        axisPaint.setStrokeWidth(res.getInteger(R.integer.chart_axis_stroke_width));

        chartPaint = new Paint();
        chartPaint.setColor(a.getColor(R.styleable.ChartView_chartColor, defaultChartCol));
        chartPaint.setStrokeWidth(res.getInteger(R.integer.chart_chart_stroke_width));

        pointsPaint = new Paint();
        pointsPaint.setColor(a.getColor(R.styleable.ChartView_pointsColor, defaultPointsCol));
        pointsPaint.setStrokeWidth(res.getInteger(R.integer.chart_points_stroke_width));

        textPaint = new Paint();
        textPaint.setColor(axisCol);
        textPaint.setTextSize(a.getInteger(R.styleable.ChartView_labelsSize, defaultLabelsSize));
        textPaint.setTextAlign(Paint.Align.CENTER);
    }

    @Override
    protected void onLayout(boolean changed, int left, int top, int right, int bottom){
        super.onLayout(changed, left, top, right, bottom);

        var centerX = getWidth() / cageSize * cageSize / 2;
        var centerY = getHeight() / cageSize * cageSize / 2;
        centerPos = new Point(centerX, centerY);
    }

    @Override
    protected void onDraw(@NonNull Canvas canvas) {
        super.onDraw(canvas);
        drawGrid(canvas);
        drawAxis(canvas);
        drawChart(canvas);
        drawSinglePoints(canvas);
    }

    private void drawChart(@NotNull Canvas canvas){
        if (centerPos == null) {
            this.post(() -> drawChart(canvas));
            return;
        }

        if (curChart == null) return;

        if (curChart.length == 1){
            var viewPoint = toViewCoordinates(curChart[0]);
            canvas.drawPoint(viewPoint.x, viewPoint.y, chartPaint);
            return;
        }

        var lastP = curChart[0];
        for (var point : curChart){
            var dist = Math.hypot(lastP.x - point.x, lastP.y - point.y);

            if (dist <= breakThreshold){
                var viewPoint = toViewCoordinates(point);
                var lastViewPoint = toViewCoordinates(lastP);
                canvas.drawLine(viewPoint.x, viewPoint.y,
                        lastViewPoint.x, lastViewPoint.y,
                        chartPaint);
            }

            lastP = point;
        }
    }

    private void drawSinglePoints(@NonNull Canvas canvas){
        if (centerPos == null) {
            this.post(() -> drawSinglePoints(canvas));
            return;
        }

        if (singlePoints == null) return;

        for (var point : singlePoints){
            var viewPos = toViewCoordinates(point);
            canvas.drawPoint(viewPos.x, viewPos.y, pointsPaint);
        }
    }

    private void drawGrid(@NonNull Canvas canvas){
        for (int i = 0; i < getWidth(); i += cageSize){
            canvas.drawLine(i, 0, i, getHeight(), gridPaint);
        }

        for (int i = 0; i < super.getHeight(); i += cageSize){
            canvas.drawLine(0, i, getWidth(), i, gridPaint);
        }
    }

    private void drawAxis(@NonNull Canvas canvas){
        canvas.drawLine(0, centerPos.y, getWidth(), centerPos.y, axisPaint);
        canvas.drawLine(centerPos.x, 0, centerPos.x, getHeight(), axisPaint);
        drawAxisLabels(canvas);
    }

    private void drawAxisLabels(@NonNull Canvas canvas) {
        var dirs = new int[]{1, -1};
        var step = cageSize * unitsPerCage;

        for (int dir : dirs) {
            for (int x = centerPos.x + step * dir; x > 0 && x <= getWidth(); x += step * dir){
                var value = (int)toPlaneCoordinates(new PointF(x, 0)).x;
                canvas.drawText(String.valueOf(value), x, centerPos.y + 60, textPaint);
            }
        }

        for (int dir : dirs) {
            for (int y = centerPos.y + step * dir; y > 0 && y <= getHeight(); y += step * dir) {
                var value = (int)toPlaneCoordinates(new PointF(0, y)).y;
                canvas.drawText(String.valueOf(value), centerPos.x - 30, y + 15, textPaint);
            }
        }

        canvas.drawText("0", centerPos.x - 20, centerPos.y + 40, textPaint);
    }

    @NonNull
    private PointF toPlaneCoordinates(@NonNull PointF viewPoint){
        return new PointF((viewPoint.x - centerPos.x) / (float)cageSize,
                -(viewPoint.y - centerPos.y) / (float)cageSize);
    }

    @NonNull
    private PointF toViewCoordinates(@NonNull PointF planePoint){
        var newX = planePoint.x * cageSize + centerPos.x;
        var newY = centerPos.y - planePoint.y * cageSize;
        return new PointF(newX, newY);
    }
}