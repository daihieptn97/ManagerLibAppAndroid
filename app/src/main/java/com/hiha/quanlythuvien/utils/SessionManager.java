package com.hiha.quanlythuvien.utils;

import android.content.Context;
import android.content.SharedPreferences;

public class SessionManager {
    private static final String PREF_NAME = "LibrarySession";
    private static final String KEY_USER_ID = "user_id";
    private static final String KEY_USER_NAME = "user_name";
    private static final String KEY_USER_EMAIL = "user_email";
    private static final String KEY_USER_ROLE = "user_role";
    private static final String KEY_IS_LOGGED_IN = "is_logged_in";

    private final SharedPreferences prefs;
    private final SharedPreferences.Editor editor;
    private final Context context;

    public SessionManager(Context context) {
        this.context = context;
        prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        editor = prefs.edit();
    }

    public void createSession(int userId, String name, String email, String role) {
        editor.putInt(KEY_USER_ID, userId);
        editor.putString(KEY_USER_NAME, name);
        editor.putString(KEY_USER_EMAIL, email);
        editor.putString(KEY_USER_ROLE, role);
        editor.putBoolean(KEY_IS_LOGGED_IN, true);
        editor.apply();
    }

    public boolean isLoggedIn() {
        return prefs.getBoolean(KEY_IS_LOGGED_IN, false);
    }

    public int getUserId() {
        return prefs.getInt(KEY_USER_ID, -1);
    }

    public String getUserName() {
        return prefs.getString(KEY_USER_NAME, "");
    }

    public String getUserEmail() {
        return prefs.getString(KEY_USER_EMAIL, "");
    }

    public String getUserRole() {
        return prefs.getString(KEY_USER_ROLE, "");
    }

    public boolean isAdmin() {
        return "ADMIN".equals(getUserRole());
    }

    public boolean isLibrarian() {
        return "LIBRARIAN".equals(getUserRole());
    }

    public boolean isReader() {
        return "READER".equals(getUserRole());
    }

    public int getSystemPenaltyPerDay() {
        SharedPreferences systemPrefs = context.getSharedPreferences(
                Constants.PREF_SYSTEM_SETTINGS, Context.MODE_PRIVATE);
        return systemPrefs.getInt(Constants.PREF_PENALTY_PER_DAY, 1000);
    }

    public int getSystemMaxBorrows() {
        SharedPreferences systemPrefs = context.getSharedPreferences(
                Constants.PREF_SYSTEM_SETTINGS, Context.MODE_PRIVATE);
        return systemPrefs.getInt(Constants.PREF_MAX_BORROWS, 5);
    }

    public int getSystemBorrowDays() {
        SharedPreferences systemPrefs = context.getSharedPreferences(
                Constants.PREF_SYSTEM_SETTINGS, Context.MODE_PRIVATE);
        return systemPrefs.getInt(Constants.PREF_BORROW_DAYS, 14);
    }

    public void logout() {
        editor.clear();
        editor.apply();
    }
}
