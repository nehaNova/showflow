package com.example.showflow2;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class DatabaseHelper extends SQLiteOpenHelper {

    // --- Unified Database Info ---
    private static final String DATABASE_NAME = "ShowFlow.db";
    private static final int DATABASE_VERSION = 1;
    private static DatabaseHelper sInstance;

    // --- Table 1: Users (from Project 1) ---
    private static final String TABLE_USERS = "users";
    private static final String KEY_USER_ID = "id";
    private static final String KEY_USERNAME = "username";
    private static final String KEY_EMAIL = "email";
    private static final String KEY_PASSWORD = "password";

    // --- Table 2: Bookings (from Project 2) ---
    public static final String TABLE_BOOKINGS = "bookings";
    public static final String KEY_BOOKING_INTERNAL_ID = "id";
    public static final String KEY_BOOKING_ID = "booking_id";
    public static final String KEY_EVENT_NAME = "event_name";
    public static final String KEY_DATE_TIME = "date_time";
    public static final String KEY_LOCATION = "location";
    public static final String KEY_TICKETS_INFO = "tickets_info";
    public static final String KEY_TOTAL_AMOUNT = "total_amount";


    public static synchronized DatabaseHelper getInstance(Context context) {
        if (sInstance == null) {
            sInstance = new DatabaseHelper(context.getApplicationContext());
        }
        return sInstance;
    }

    private DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        // Create Users Table
        String CREATE_USERS_TABLE = "CREATE TABLE " + TABLE_USERS + "("
                + KEY_USER_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
                + KEY_USERNAME + " TEXT UNIQUE,"
                + KEY_EMAIL + " TEXT UNIQUE,"
                + KEY_PASSWORD + " TEXT" + ")";
        db.execSQL(CREATE_USERS_TABLE);

        // Create Bookings Table
        String CREATE_BOOKINGS_TABLE = "CREATE TABLE " + TABLE_BOOKINGS + "("
                + KEY_BOOKING_INTERNAL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
                + KEY_BOOKING_ID + " TEXT,"
                + KEY_EVENT_NAME + " TEXT,"
                + KEY_DATE_TIME + " TEXT,"
                + KEY_LOCATION + " TEXT,"
                + KEY_TICKETS_INFO + " TEXT,"
                + KEY_TOTAL_AMOUNT + " REAL" + ")";
        db.execSQL(CREATE_BOOKINGS_TABLE);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        if (oldVersion != newVersion) {
            db.execSQL("DROP TABLE IF EXISTS " + TABLE_USERS);
            db.execSQL("DROP TABLE IF EXISTS " + TABLE_BOOKINGS);
            onCreate(db);
        }
    }

    // --- Methods for User Management (from Project 1) ---

    public boolean addUser(String username, String email, String password) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(KEY_USERNAME, username);
        values.put(KEY_EMAIL, email);
        values.put(KEY_PASSWORD, password); // In a real app, hash this password!
        long result = db.insert(TABLE_USERS, null, values);
        return result != -1;
    }

    public boolean checkUser(String email, String password, boolean isLogin) {
        SQLiteDatabase db = this.getReadableDatabase();
        String[] columns = {KEY_USER_ID};
        String selection = KEY_EMAIL + " = ?" + " AND " + KEY_PASSWORD + " = ?";
        String[] selectionArgs = {email, password};
        Cursor cursor = db.query(TABLE_USERS, columns, selection, selectionArgs, null, null, null);
        int count = cursor.getCount();
        cursor.close();
        return count > 0;
    }

    public boolean checkUser(String email, String username) {
        SQLiteDatabase db = this.getReadableDatabase();
        String[] columns = {KEY_USER_ID};
        String selection = KEY_EMAIL + " = ? OR " + KEY_USERNAME + " = ?";
        String[] selectionArgs = {email, username};
        Cursor cursor = db.query(TABLE_USERS, columns, selection, selectionArgs, null, null, null);
        int count = cursor.getCount();
        cursor.close();
        return count > 0;
    }
}