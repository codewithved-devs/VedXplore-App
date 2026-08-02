package com.example.vedcreationapp;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class DBHelper extends SQLiteOpenHelper {

    public static final String DB_NAME = "UserData.db";
    public static final int DB_VERSION = 3; // incremented after changes
    public static final String TABLE_NAME = "users";

    public static final String COL_ID = "id";
    public static final String COL_FULLNAME = "fullname";
    public static final String COL_USERNAME = "username";
    public static final String COL_MOBILE = "mobile";
    public static final String COL_EMAIL = "email";
    public static final String COL_PASSWORD = "password";
    public static final String COL_PROFILE_IMAGE = "profile_image"; // BLOB for profile picture

    public DBHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String create = "CREATE TABLE " + TABLE_NAME + " ("
                + COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COL_FULLNAME + " TEXT, "
                + COL_USERNAME + " TEXT UNIQUE, "
                + COL_MOBILE + " TEXT UNIQUE, "
                + COL_EMAIL + " TEXT UNIQUE, "
                + COL_PASSWORD + " TEXT, "
                + COL_PROFILE_IMAGE + " BLOB)";
        db.execSQL(create);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_NAME);
        onCreate(db);
    }

    // ------------------ CREATE ------------------
    public boolean registerUser(String fullname, String username, String mobile, String email, String password, byte[] profileImage) {
        if (checkUserExists(username, mobile, email)) return false;

        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_FULLNAME, fullname);
        values.put(COL_USERNAME, username);
        values.put(COL_MOBILE, mobile);
        values.put(COL_EMAIL, email);
        values.put(COL_PASSWORD, password);
        if (profileImage != null) values.put(COL_PROFILE_IMAGE, profileImage);

        long res = db.insert(TABLE_NAME, null, values);
        db.close();
        return res != -1;
    }

    // ------------------ READ (Check if exists) ------------------
    public boolean checkUserExists(String username, String mobile, String email) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT 1 FROM " + TABLE_NAME +
                        " WHERE username = ? OR mobile = ? OR email = ?",
                new String[]{username, mobile, email});
        boolean exists = (cursor != null && cursor.getCount() > 0);
        if (cursor != null) cursor.close();
        db.close();
        return exists;
    }

    // ------------------ NEW METHOD for RegisterActivity ------------------
    public boolean isUserExists(String username, String email) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT 1 FROM " + TABLE_NAME +
                        " WHERE username = ? OR email = ?",
                new String[]{username, email});
        boolean exists = (cursor != null && cursor.getCount() > 0);
        if (cursor != null) cursor.close();
        db.close();
        return exists;
    }

    // ------------------ READ (Login) ------------------
    public boolean loginUser(String userIdentifier, String password) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT 1 FROM " + TABLE_NAME +
                        " WHERE (username = ? OR mobile = ? OR email = ?) AND password = ?",
                new String[]{userIdentifier, userIdentifier, userIdentifier, password});
        boolean ok = (cursor != null && cursor.getCount() > 0);
        if (cursor != null) cursor.close();
        db.close();
        return ok;
    }

    // ------------------ READ (Get Unique User) ------------------
    public Cursor getUniqueUser(String userIdentifier) {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery("SELECT * FROM " + TABLE_NAME +
                        " WHERE username = ? OR mobile = ? OR email = ?",
                new String[]{userIdentifier, userIdentifier, userIdentifier});
    }

    // ------------------ UPDATE ------------------
    public boolean updateUser(String oldUsername, String fullname, String newUsername, String mobile, String email, String password, byte[] profileImageBytes) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_FULLNAME, fullname);
        values.put(COL_USERNAME, newUsername);
        values.put(COL_MOBILE, mobile);
        values.put(COL_EMAIL, email);
        values.put(COL_PASSWORD, password);
        if (profileImageBytes != null) values.put(COL_PROFILE_IMAGE, profileImageBytes);

        int rows = db.update(TABLE_NAME, values, "username = ?", new String[]{oldUsername});
        db.close();
        return rows > 0;
    }

    // ------------------ DELETE ------------------
    public boolean deleteUser(String username) {
        SQLiteDatabase db = this.getWritableDatabase();
        int rows = db.delete(TABLE_NAME, "username = ?", new String[]{username});
        db.close();
        return rows > 0;
    }
}
