package com.example.calculator.DB;

import android.content.ContentValues;
import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.graphics.PointF;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.util.ArrayList;

public class DatabaseHelper extends SQLiteOpenHelper {
    private static final String DB_NAME = "chart";
    private static final String TABLE_NAME = "chart";
    private static final String COLUMN_X = "x";
    private static final String COLUMN_Y = "y";

    private final Context context;

    public DatabaseHelper(@Nullable Context context, int version) {
        super(context, DB_NAME, null, version);
        this.context = context;
    }

    @Override
    public void onCreate(@NonNull SQLiteDatabase db) {
        db.execSQL("CREATE TABLE " + TABLE_NAME + " (" +
                COLUMN_X + " REAL, " +
                COLUMN_Y + " REAL)");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) { }

    public void addPoints(@NonNull PointF[] points) {
        try (var db = getWritableDatabase()) {
            db.beginTransaction();  // ← начало транзакции
            try {
                var content = new ContentValues();
                for (var point : points) {
                    content.clear();
                    content.put(COLUMN_X, point.x);
                    content.put(COLUMN_Y, point.y);
                    db.insert(TABLE_NAME, null, content);
                }
                db.setTransactionSuccessful();  // ← подтверждение
            } finally {
                db.endTransaction();  // ← завершение
            }
        }
    }

    public PointF[] getPoints(){
        try (var db = getReadableDatabase();
             var cursor = db.query(TABLE_NAME,
                     null, null,
                     null, null,
                     null, null)) {
            var result = new ArrayList<PointF>();
            var xIndex = cursor.getColumnIndex(COLUMN_X);
            var yIndex = cursor.getColumnIndex(COLUMN_Y);

            while (cursor.moveToNext()) {
                var x = cursor.getFloat(xIndex);
                var y = cursor.getFloat(yIndex);

                result.add(new PointF(x, y));
            }

            return result.toArray(new PointF[0]);
        }
    }

    public void clearPoints(){
        try (var db = getWritableDatabase()) {
            db.delete(TABLE_NAME, null, null);
        }
    }
}
