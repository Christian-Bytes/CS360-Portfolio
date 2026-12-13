/*
 * InventoryDatabase.java
 * The SQLite database for the app. It makes two tables, users for the
 * logins and items for the auto parts, and has the methods the screens
 * use to add, read, update, and delete rows.
 *
 * Christian Drew
 * CS 360 Project Three
 * December 2026
 */
package com.example.christiandrewinventoryapp;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.List;

public class InventoryDatabase extends SQLiteOpenHelper {

    // Database file name and version. Bump the version if the tables change.
    private static final String DATABASE_NAME = "inventory.db";
    private static final int DATABASE_VERSION = 1;

    // Users table and its columns
    private static final String TABLE_USERS = "users";
    private static final String COL_USER_ID = "_id";
    private static final String COL_USERNAME = "username";
    private static final String COL_PASSWORD_HASH = "password_hash";

    // Items table and its columns
    private static final String TABLE_ITEMS = "items";
    private static final String COL_ITEM_ID = "_id";
    private static final String COL_NAME = "name";
    private static final String COL_PART_NUMBER = "part_number";
    private static final String COL_LOCATION = "location";
    private static final String COL_QUANTITY = "quantity";

    // Sets up the helper. The file is only made the first time it is opened.
    public InventoryDatabase(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    // Makes both tables the first time the app runs. The items table starts
    // empty on purpose so the user fills it in.
    @Override
    public void onCreate(SQLiteDatabase db) {
        // UNIQUE on username stops two accounts with the same name
        db.execSQL("CREATE TABLE " + TABLE_USERS + " ("
                + COL_USER_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COL_USERNAME + " TEXT NOT NULL UNIQUE, "
                + COL_PASSWORD_HASH + " TEXT NOT NULL)");

        db.execSQL("CREATE TABLE " + TABLE_ITEMS + " ("
                + COL_ITEM_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COL_NAME + " TEXT NOT NULL, "
                + COL_PART_NUMBER + " TEXT NOT NULL, "
                + COL_LOCATION + " TEXT NOT NULL, "
                + COL_QUANTITY + " INTEGER NOT NULL DEFAULT 0)");
    }

    // Drops the old tables and starts over if the version number goes up
    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_USERS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_ITEMS);
        onCreate(db);
    }

    // ---------- Users ----------

    // Turns the password into a SHA-256 hash so the real password is never
    // saved in the database. This is kept simple for the class. A real app
    // would also add a salt and use a slower hash.
    public static String hashPassword(String password) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hashBytes = digest.digest(password.getBytes(StandardCharsets.UTF_8));

            // Change each byte to two hex characters so it saves as text
            StringBuilder hex = new StringBuilder();
            for (byte b : hashBytes) {
                hex.append(String.format("%02x", b));
            }
            return hex.toString();
        } catch (NoSuchAlgorithmException e) {
            // Every Android phone has SHA-256, so this should never happen
            throw new IllegalStateException("SHA-256 is not available", e);
        }
    }

    // Checks if a username is already in the users table
    public boolean userExists(String username) {
        return getPasswordHash(username) != null;
    }

    // Saves a new user with the hashed password. Returns true if it worked.
    public boolean addUser(String username, String password) {
        ContentValues values = new ContentValues();
        values.put(COL_USERNAME, username);
        values.put(COL_PASSWORD_HASH, hashPassword(password));

        // insert() gives back -1 if the row could not be added
        long newId = getWritableDatabase().insert(TABLE_USERS, null, values);
        return newId != -1;
    }

    // Gets the saved hash for a username, or null if there is no account.
    // The ? keeps whatever the user typed from being run as SQL.
    public String getPasswordHash(String username) {
        String sql = "SELECT " + COL_PASSWORD_HASH + " FROM " + TABLE_USERS
                + " WHERE " + COL_USERNAME + " = ?";
        try (Cursor cursor = getReadableDatabase().rawQuery(sql, new String[]{username})) {
            if (cursor.moveToFirst()) {
                return cursor.getString(0);
            }
        }
        return null;
    }

    // Checks the username and password against the users table
    public boolean checkLogin(String username, String password) {
        String savedHash = getPasswordHash(username);
        return savedHash != null && savedHash.equals(hashPassword(password));
    }

    // ---------- Items ----------

    // Create: adds a new part and returns its new row id (-1 if it failed)
    public long addItem(String name, String partNumber, String location, int quantity) {
        ContentValues values = new ContentValues();
        values.put(COL_NAME, name);
        values.put(COL_PART_NUMBER, partNumber);
        values.put(COL_LOCATION, location);
        values.put(COL_QUANTITY, quantity);
        return getWritableDatabase().insert(TABLE_ITEMS, null, values);
    }

    // Read: gets every part, sorted by name, for the grid
    public List<InventoryItem> getAllItems() {
        List<InventoryItem> items = new ArrayList<>();
        String sql = "SELECT " + COL_ITEM_ID + ", " + COL_NAME + ", " + COL_PART_NUMBER + ", "
                + COL_LOCATION + ", " + COL_QUANTITY + " FROM " + TABLE_ITEMS
                + " ORDER BY " + COL_NAME + " COLLATE NOCASE";

        try (Cursor cursor = getReadableDatabase().rawQuery(sql, null)) {
            // Column order matches the SELECT above: 0 id, 1 name, 2 part #, 3 location, 4 qty
            while (cursor.moveToNext()) {
                items.add(new InventoryItem(
                        cursor.getLong(0),
                        cursor.getString(1),
                        cursor.getString(2),
                        cursor.getString(3),
                        cursor.getInt(4)));
            }
        }
        return items;
    }

    // Update: saves a new quantity for one part. Returns true if a row changed.
    public boolean updateQuantity(long itemId, int quantity) {
        ContentValues values = new ContentValues();
        values.put(COL_QUANTITY, quantity);
        int rows = getWritableDatabase().update(TABLE_ITEMS, values,
                COL_ITEM_ID + " = ?", new String[]{String.valueOf(itemId)});
        return rows > 0;
    }

    // Delete: removes one part. Returns true if a row was removed.
    public boolean deleteItem(long itemId) {
        int rows = getWritableDatabase().delete(TABLE_ITEMS,
                COL_ITEM_ID + " = ?", new String[]{String.valueOf(itemId)});
        return rows > 0;
    }
}
