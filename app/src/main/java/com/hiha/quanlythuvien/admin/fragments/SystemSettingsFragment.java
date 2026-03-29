package com.hiha.quanlythuvien.admin.fragments;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.fragment.app.Fragment;

import com.hiha.quanlythuvien.R;
import com.hiha.quanlythuvien.database.AppDatabase;
import com.hiha.quanlythuvien.entity.Log;
import com.hiha.quanlythuvien.utils.Constants;
import com.hiha.quanlythuvien.utils.SessionManager;

public class SystemSettingsFragment extends Fragment {
    private SessionManager session;
    private AppDatabase db;
    private EditText etLibraryName, etOpenTime, etCloseTime, etBorrowDays, etMaxBorrows, etPenaltyPerDay;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_system_settings, container, false);

        session = new SessionManager(requireContext());
        db = AppDatabase.getInstance(requireContext());

        etLibraryName = view.findViewById(R.id.etLibraryName);
        etOpenTime = view.findViewById(R.id.etOpenTime);
        etCloseTime = view.findViewById(R.id.etCloseTime);
        etBorrowDays = view.findViewById(R.id.etBorrowDays);
        etMaxBorrows = view.findViewById(R.id.etMaxBorrows);
        etPenaltyPerDay = view.findViewById(R.id.etPenaltyPerDay);
        Button btnSave = view.findViewById(R.id.btnSaveSettings);

        loadSettings();

        btnSave.setOnClickListener(v -> saveSettings());

        return view;
    }

    private void loadSettings() {
        SharedPreferences prefs = requireContext().getSharedPreferences(
                Constants.PREF_SYSTEM_SETTINGS, android.content.Context.MODE_PRIVATE);
        etLibraryName.setText(prefs.getString(Constants.PREF_LIBRARY_NAME, "Thư viện"));
        etOpenTime.setText(prefs.getString(Constants.PREF_OPEN_TIME, "08:00"));
        etCloseTime.setText(prefs.getString(Constants.PREF_CLOSE_TIME, "17:00"));
        etBorrowDays.setText(String.valueOf(prefs.getInt(Constants.PREF_BORROW_DAYS, 14)));
        etMaxBorrows.setText(String.valueOf(prefs.getInt(Constants.PREF_MAX_BORROWS, 5)));
        etPenaltyPerDay.setText(String.valueOf(prefs.getInt(Constants.PREF_PENALTY_PER_DAY, 1000)));
    }

    private void saveSettings() {
        String libraryName = etLibraryName.getText().toString().trim();
        String openTime = etOpenTime.getText().toString().trim();
        String closeTime = etCloseTime.getText().toString().trim();
        String borrowDaysStr = etBorrowDays.getText().toString().trim();
        String maxBorrowsStr = etMaxBorrows.getText().toString().trim();
        String penaltyStr = etPenaltyPerDay.getText().toString().trim();

        if (libraryName.isEmpty()) { etLibraryName.setError("Không được để trống"); return; }
        int borrowDays, maxBorrows, penalty;
        try {
            borrowDays = Integer.parseInt(borrowDaysStr);
            maxBorrows = Integer.parseInt(maxBorrowsStr);
            penalty = Integer.parseInt(penaltyStr);
        } catch (NumberFormatException e) {
            Toast.makeText(requireContext(), "Vui lòng nhập số hợp lệ", Toast.LENGTH_SHORT).show();
            return;
        }

        SharedPreferences prefs = requireContext().getSharedPreferences(
                Constants.PREF_SYSTEM_SETTINGS, android.content.Context.MODE_PRIVATE);
        prefs.edit()
                .putString(Constants.PREF_LIBRARY_NAME, libraryName)
                .putString(Constants.PREF_OPEN_TIME, openTime)
                .putString(Constants.PREF_CLOSE_TIME, closeTime)
                .putInt(Constants.PREF_BORROW_DAYS, borrowDays)
                .putInt(Constants.PREF_MAX_BORROWS, maxBorrows)
                .putInt(Constants.PREF_PENALTY_PER_DAY, penalty)
                .apply();

        AppDatabase.databaseWriteExecutor.execute(() -> {
            Log log = new Log();
            log.setUserId(session.getUserId());
            log.setAction("UPDATE_SETTINGS");
            log.setDescription("Cập nhật cài đặt hệ thống");
            log.setCreatedAt(System.currentTimeMillis());
            db.logDao().insert(log);
        });

        Toast.makeText(requireContext(), "Đã lưu cài đặt", Toast.LENGTH_SHORT).show();
    }
}
