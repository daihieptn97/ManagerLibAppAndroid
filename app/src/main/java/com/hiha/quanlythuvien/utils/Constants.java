package com.hiha.quanlythuvien.utils;

public class Constants {
    // Roles
    public static final String ROLE_ADMIN = "ADMIN";
    public static final String ROLE_LIBRARIAN = "LIBRARIAN";
    public static final String ROLE_READER = "READER";

    // User status
    public static final String STATUS_ACTIVE = "ACTIVE";
    public static final String STATUS_INACTIVE = "INACTIVE";
    public static final String STATUS_LOCKED = "LOCKED";

    // Borrow record status
    public static final String BORROW_PENDING = "PENDING";
    public static final String BORROW_APPROVED = "APPROVED";
    public static final String BORROW_RETURNED = "RETURNED";
    public static final String BORROW_REJECTED = "REJECTED";
    public static final String BORROW_OVERDUE = "OVERDUE";

    // Intent extras
    public static final String EXTRA_BOOK_ID = "EXTRA_BOOK_ID";
    public static final String EXTRA_RECORD_ID = "EXTRA_RECORD_ID";
    public static final String EXTRA_USER_ID = "EXTRA_USER_ID";

    // Default borrow duration (days)
    public static final int DEFAULT_BORROW_DAYS = 14;

    // Max books per reader
    public static final int MAX_BORROW_LIMIT = 3;

    // SharedPreferences keys for system settings
    public static final String PREF_SYSTEM_SETTINGS = "SystemSettings";
    public static final String KEY_BORROW_DAYS = "borrow_days";
    public static final String KEY_PENALTY_PER_DAY = "penalty_per_day";
    public static final String KEY_MAX_BORROW = "max_borrow";
    public static final String KEY_LIBRARY_NAME = "library_name";
    public static final String KEY_OPEN_TIME = "open_time";
    public static final String KEY_CLOSE_TIME = "close_time";

    // Aliases using PREF_ prefix (used by SessionManager, SystemSettingsFragment)
    public static final String PREF_LIBRARY_NAME = KEY_LIBRARY_NAME;
    public static final String PREF_OPEN_TIME = KEY_OPEN_TIME;
    public static final String PREF_CLOSE_TIME = KEY_CLOSE_TIME;
    public static final String PREF_BORROW_DAYS = KEY_BORROW_DAYS;
    public static final String PREF_MAX_BORROWS = KEY_MAX_BORROW;
    public static final String PREF_PENALTY_PER_DAY = KEY_PENALTY_PER_DAY;
}
