package com.example.calculator.ViewModels;

import android.graphics.PointF;

import androidx.annotation.NonNull;
import androidx.lifecycle.ViewModel;

import java.util.ArrayList;

public class ChartModel extends ViewModel {
    private float minX, maxX = 0;
    private float step = 1;

    public void setMinX(float value) {
        if (value > maxX)
            throw new IllegalStateException("minX должен быть меньше или равен maxX");

        minX = value;
    }

    public float getMinX() { return minX; }

    public float getMaxX() { return maxX; }

    public float getStep() { return step; }

    public void setMaxX(float value) {
        if (value < minX)
            throw new IllegalStateException("maxX должен быть больше или равен minX");

        maxX = value;
    }

    public void setStep(float value) {
        if (value <= 0)
            throw new IllegalArgumentException("step должен быть больше 0");

        step = value;
    }

    public PointF[] getChartPoints(){
        ArrayList<PointF> points = new ArrayList<>();

        for (float x = minX; x <= maxX; x += step) {
            points.add(new PointF(x, (float)solveFunc(x)));
        }

        return points.toArray(new PointF[0]);
    }

    public PointF[] getExtremes(@NonNull PointF[] chart) {
        if (chart.length < 2) return new PointF[0];

        var extremes = new ArrayList<PointF>();

        for (int i = 1; i < chart.length - 1; i++) {
            float prev = chart[i-1].y;
            float curr = chart[i].y;
            float next = chart[i+1].y;

            // Максимум
            if (curr > prev && curr > next) {
                extremes.add(chart[i]);
            }
            // Минимум
            else if (curr < prev && curr < next) {
                extremes.add(chart[i]);
            }
        }

        return extremes.toArray(new PointF[0]);
    }

    private static double solveFunc(float x) {
        return Math.tan(x / 2.0) * Math.cos(3.0 * x);
    }
}
