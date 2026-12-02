package com.example.electricityunittracker;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "ElectricityTracker.db";
    private static final int DATABASE_VERSION = 1;

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {

        db.execSQL(
                "CREATE TABLE bills (" +
                        "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                        "date TEXT, " +
                        "previous_reading REAL, " +
                        "current_reading REAL, " +
                        "units REAL, " +
                        "rate REAL, " +
                        "fixed_charges REAL, " +
                        "total_bill REAL)"
        );
    }

    @Override
    public void onUpgrade(
            SQLiteDatabase db,
            int oldVersion,
            int newVersion) {

        db.execSQL("DROP TABLE IF EXISTS bills");

        onCreate(db);
    }

// Save Electricity Bill

    public boolean saveBill(
            String date,
            double previous,
            double current,
            double units,
            double rate,
            double fixed,
            double total) {

        SQLiteDatabase db = getWritableDatabase();

        ContentValues values = new ContentValues();

        values.put("date", date);
        values.put("previous_reading", previous);
        values.put("current_reading", current);
        values.put("units", units);
        values.put("rate", rate);
        values.put("fixed_charges", fixed);
        values.put("total_bill", total);

        long result = db.insert("bills", null, values);

        return result != -1;
    }

// Get Bill History

    public ArrayList<String> getBillHistory() {

        ArrayList<String> history = new ArrayList<>();

        SQLiteDatabase db = getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT * FROM bills ORDER BY id DESC",
                null
        );

        if (cursor.moveToFirst()) {

            do {

                String date = cursor.getString(
                        cursor.getColumnIndexOrThrow("date")
                );

                double previous = cursor.getDouble(
                        cursor.getColumnIndexOrThrow("previous_reading")
                );

                double current = cursor.getDouble(
                        cursor.getColumnIndexOrThrow("current_reading")
                );

                double units = cursor.getDouble(
                        cursor.getColumnIndexOrThrow("units")
                );

                double total = cursor.getDouble(
                        cursor.getColumnIndexOrThrow("total_bill")
                );

                String item =
                        "Date: " + date +
                                "\nPrevious Reading: " + previous +
                                "\nCurrent Reading: " + current +
                                "\nUnits Consumed: " + units +
                                "\nTotal Bill: ₹" + String.format("%.2f", total);

                history.add(item);

            } while (cursor.moveToNext());
        }

        cursor.close();

        return history;
    }
}
