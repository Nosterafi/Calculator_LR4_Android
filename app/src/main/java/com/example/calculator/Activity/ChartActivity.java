package com.example.calculator.Activity;

import android.graphics.PointF;
import android.os.Bundle;
import android.view.View;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.lifecycle.ViewModelProvider;

import com.example.calculator.DB.DatabaseHelper;
import com.example.calculator.R;
import com.example.calculator.UserViews.ChartView;
import com.example.calculator.ViewModels.ChartModel;

import java.util.ArrayList;

public class ChartActivity extends AppCompatActivity {
    private ChartModel model;
    private DatabaseHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.chart_activity);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        dbHelper = new DatabaseHelper(this, 1);
        model = new ViewModelProvider(this).get(ChartModel.class);

        //Область определения
        if (model.getMinX() == 0 && model.getMaxX() == 0){
            model.setMinX(-15);
            model.setMaxX(15);
        }

        //Шаг для перебора аргументов
        if (model.getStep() == 1) model.setStep(0.01f);

        //Отрисовка
        drawChart();
        drawExtremes();
    }

    public void closeActivity(View view){
        finish();
    }

    //Метод для отрисовки графика
    private void drawChart() {
        var chartView = (ChartView)findViewById(R.id.chartView);

        //Очищение базы данных от старых данных.
        dbHelper.clearPoints();

        //Получение и запись точек графика в базу данных.
        var points = model.getChartPoints();
        dbHelper.addPoints(points);

        //Получение точек из базы данных.
        points = dbHelper.getPoints();
        chartView.setChart(points);
    }

    //Метод для отрисовки экстремумов
    private void drawExtremes() {
        var chartView = (ChartView)findViewById(R.id.chartView);

        //Получение точек из базы данных.
        var chart = dbHelper.getPoints();

        var extremes = model.getExtremes(chart);
        chartView.markPoints(extremes);
    }
}