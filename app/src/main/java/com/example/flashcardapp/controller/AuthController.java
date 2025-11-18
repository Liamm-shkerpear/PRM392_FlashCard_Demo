package com.example.flashcardapp.controller;


import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.example.flashcardapp.database.DatabaseHelper;
import com.example.flashcardapp.model.User;

public class AuthController {

    private final DatabaseHelper dbHelper;

    public AuthController(Context context) {
        this.dbHelper = new DatabaseHelper(context.getApplicationContext());
    }

    // Đăng ký: trả về true nếu tạo thành công, false nếu email đã tồn tại
    public boolean register(String name, String email, String password) {
        if (emailExists(email)) return false;

        SQLiteDatabase db = dbHelper.getWritableDatabase();
        db.execSQL("INSERT INTO User (name, email, password, loggedIn) VALUES (?, ?, ?, ?)",
                new Object[]{name, email, password, 0});
        return true;
    }

    // Kiểm tra email tồn tại
    public boolean emailExists(String email) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor c = db.rawQuery("SELECT id FROM User WHERE email = ? LIMIT 1", new String[]{email});
        boolean exists = c.moveToFirst();
        c.close();
        return exists;
    }

    // Đăng nhập: trả về User nếu thành công, null nếu sai thông tin
    public User login(String email, String password) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        Cursor c = db.rawQuery(
                "SELECT id, name, email, password, loggedIn FROM User WHERE email = ? AND password = ? LIMIT 1",
                new String[]{email, password});
        if (c.moveToFirst()) {
            int id = c.getInt(0);
            String name = c.getString(1);
            String em = c.getString(2);
            String pw = c.getString(3);
            boolean loggedIn = c.getInt(4) == 1;

            // set loggedIn = 1
            db.execSQL("UPDATE User SET loggedIn = 1 WHERE id = ?", new Object[]{id});
            c.close();

            return new User(id, name, em, pw, true);
        }
        c.close();
        return null;
    }

    public boolean updatePassword(String email, String newPassword) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        // kiểm tra tồn tại
        Cursor c = db.rawQuery("SELECT id FROM User WHERE email=? LIMIT 1", new String[]{email});
        boolean existed = c.moveToFirst();
        c.close();
        if (!existed) return false;

        db.execSQL("UPDATE User SET password=?, loggedIn=0 WHERE email=?",
                new Object[]{newPassword, email});
        return true;
    }


    public void logout(String email) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        db.execSQL("UPDATE User SET loggedIn = 0 WHERE email = ?", new Object[]{email});
    }
}

