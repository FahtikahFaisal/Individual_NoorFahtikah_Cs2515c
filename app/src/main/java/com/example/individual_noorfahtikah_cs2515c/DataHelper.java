package com.example.individual_noorfahtikah_cs2515c;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.util.Log;

import java.util.ArrayList;
import java.util.List;

/** SQLite (local/offline) database for saved bill estimates. */
public class DataHelper extends SQLiteOpenHelper {

    // Database Name & Version
    private static final String DATABASE_NAME = "electricitybill.db";
    private static final int DATABASE_VERSION = 1;

    // Table & Columns
    public static final String TABLE_BILL = "bill";
    public static final String COL_ID = "id";
    public static final String COL_MONTH = "month";
    public static final String COL_MONTH_INDEX = "month_index";
    public static final String COL_UNITS = "units";
    public static final String COL_REBATE = "rebate";
    public static final String COL_TOTAL = "total_charges";
    public static final String COL_FINAL = "final_cost";

    public DataHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    // Create Table
    @Override
    public void onCreate(SQLiteDatabase db) {
        String sql = "CREATE TABLE " + TABLE_BILL + " ("
                + COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COL_MONTH + " TEXT NOT NULL, "
                + COL_MONTH_INDEX + " INTEGER NOT NULL, "
                + COL_UNITS + " INTEGER NOT NULL, "
                + COL_REBATE + " INTEGER NOT NULL, "
                + COL_TOTAL + " REAL NOT NULL, "
                + COL_FINAL + " REAL NOT NULL);";
        Log.d("Data", "onCreate: " + sql);
        db.execSQL(sql);
    }

    // Upgrade database version if database exists
    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_BILL);
        onCreate(db);
    }

    private ContentValues toValues(BillRecord r) {
        ContentValues v = new ContentValues();
        v.put(COL_MONTH, r.getMonth());
        v.put(COL_MONTH_INDEX, r.getMonthIndex());
        v.put(COL_UNITS, r.getUnits());
        v.put(COL_REBATE, r.getRebate());
        v.put(COL_TOTAL, r.getTotalCharges());
        v.put(COL_FINAL, r.getFinalCost());
        return v;
    }

    private BillRecord fromCursor(Cursor c) {
        return new BillRecord(
                c.getLong(c.getColumnIndexOrThrow(COL_ID)),
                c.getString(c.getColumnIndexOrThrow(COL_MONTH)),
                c.getInt(c.getColumnIndexOrThrow(COL_MONTH_INDEX)),
                c.getInt(c.getColumnIndexOrThrow(COL_UNITS)),
                c.getInt(c.getColumnIndexOrThrow(COL_REBATE)),
                c.getDouble(c.getColumnIndexOrThrow(COL_TOTAL)),
                c.getDouble(c.getColumnIndexOrThrow(COL_FINAL)));
    }

    // CREATE
    public long insertBill(BillRecord r) {
        SQLiteDatabase db = getWritableDatabase();
        return db.insert(TABLE_BILL, null, toValues(r));
    }

    // READ all - sorted by month (Jan -> Dec), newest first within the same month
    public List<BillRecord> getAllBills() {
        List<BillRecord> list = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        Cursor c = db.query(TABLE_BILL, null, null, null, null, null,
                COL_MONTH_INDEX + " ASC, " + COL_ID + " DESC");
        while (c.moveToNext()) {
            list.add(fromCursor(c));
        }
        c.close();
        return list;
    }

    // READ one
    public BillRecord getBill(long id) {
        SQLiteDatabase db = getReadableDatabase();
        Cursor c = db.query(TABLE_BILL, null, COL_ID + " = ?",
                new String[]{String.valueOf(id)}, null, null, null);
        BillRecord r = null;
        if (c.moveToFirst()) {
            r = fromCursor(c);
        }
        c.close();
        return r;
    }

    // UPDATE
    public int updateBill(BillRecord r) {
        SQLiteDatabase db = getWritableDatabase();
        return db.update(TABLE_BILL, toValues(r), COL_ID + " = ?",
                new String[]{String.valueOf(r.getId())});
    }

    // DELETE
    public int deleteBill(long id) {
        SQLiteDatabase db = getWritableDatabase();
        return db.delete(TABLE_BILL, COL_ID + " = ?", new String[]{String.valueOf(id)});
    }
}