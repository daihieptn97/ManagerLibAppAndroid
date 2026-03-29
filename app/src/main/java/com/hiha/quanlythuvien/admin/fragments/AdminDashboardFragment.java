package com.hiha.quanlythuvien.admin.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.fragment.app.Fragment;

import com.hiha.quanlythuvien.R;
import com.hiha.quanlythuvien.database.AppDatabase;
import com.hiha.quanlythuvien.utils.SessionManager;

public class AdminDashboardFragment extends Fragment {
    private AppDatabase db;
    private SessionManager session;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_admin_dashboard, container, false);

        db = AppDatabase.getInstance(requireContext());
        session = new SessionManager(requireContext());

        TextView tvAdminName = view.findViewById(R.id.tvAdminName);
        TextView tvTotalUsers = view.findViewById(R.id.tvTotalUsers);
        TextView tvTotalBooks = view.findViewById(R.id.tvTotalBooks);
        TextView tvActiveBorrows = view.findViewById(R.id.tvActiveBorrows);
        TextView tvOverdueBorrows = view.findViewById(R.id.tvOverdueBorrows);
        TextView tvPenaltyCollected = view.findViewById(R.id.tvPenaltyCollected);
        TextView tvTotalLogs = view.findViewById(R.id.tvTotalLogs);
        TextView tvReaderCount = view.findViewById(R.id.tvReaderCount);
        TextView tvLibrarianCount = view.findViewById(R.id.tvLibrarianCount);
        TextView tvAdminCount = view.findViewById(R.id.tvAdminCount);

        tvAdminName.setText(session.getUserName());

        AppDatabase.databaseWriteExecutor.execute(() -> {
            int totalUsers = db.userDao().count();
            int totalBooks = db.bookDao().count();
            int active = db.borrowRecordDao().countApproved();
            int overdue = db.borrowRecordDao().getOverdueRecords(System.currentTimeMillis()).size();
            long penalty = (long) db.borrowRecordDao().totalPenaltyCollected();
            int totalLogs = db.logDao().countAll();
            int readers = db.userDao().countByRole("READER");
            int librarians = db.userDao().countByRole("LIBRARIAN");
            int admins = db.userDao().countByRole("ADMIN");

            if (getActivity() != null) {
                requireActivity().runOnUiThread(() -> {
                    tvTotalUsers.setText(String.valueOf(totalUsers));
                    tvTotalBooks.setText(String.valueOf(totalBooks));
                    tvActiveBorrows.setText(String.valueOf(active));
                    tvOverdueBorrows.setText(String.valueOf(overdue));
                    tvPenaltyCollected.setText(String.valueOf(penalty));
                    tvTotalLogs.setText(String.valueOf(totalLogs));
                    tvReaderCount.setText(String.valueOf(readers));
                    tvLibrarianCount.setText(String.valueOf(librarians));
                    tvAdminCount.setText(String.valueOf(admins));
                });
            }
        });

        return view;
    }
}
