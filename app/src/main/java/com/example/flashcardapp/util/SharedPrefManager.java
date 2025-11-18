package com.example.flashcardapp.util;

import android.content.Context;
import android.content.SharedPreferences;

public class SharedPrefManager {
    private static final String PREF_NAME = "user_pref";
    private static final String KEY_EMAIL = "email";
    private static final String KEY_PASSWORD = "password";
    private static final String KEY_REMEMBER = "remember_me";
    private static final String KEY_USER_ID = "user_id"; // thêm key userId

    private final SharedPreferences prefs;

    public SharedPrefManager(Context context) {
        prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
    }

    // Lưu đầy đủ: email, password, và remember
    public void saveLogin(String email, String password) {
        prefs.edit()
                .putString(KEY_EMAIL, email)
                .putString(KEY_PASSWORD, password)
                .putBoolean(KEY_REMEMBER, true)
                .apply();
    }

    public void setRemembered(boolean value) {
        prefs.edit().putBoolean(KEY_REMEMBER, value).apply();
    }

    public boolean isRemembered() {
        return prefs.getBoolean(KEY_REMEMBER, false);
    }

    public String getEmail() { return prefs.getString(KEY_EMAIL, ""); }
    public String getPassword() { return prefs.getString(KEY_PASSWORD, ""); }

    // Lưu userId
    public void saveUserId(int userId) {
        prefs.edit().putInt(KEY_USER_ID, userId).apply();
    }

    // Lấy userId
    public int getUserId() {
        return prefs.getInt(KEY_USER_ID, -1); // -1 nếu chưa login
    }

    public void clear() {
        prefs.edit().clear().apply();
    }
}
