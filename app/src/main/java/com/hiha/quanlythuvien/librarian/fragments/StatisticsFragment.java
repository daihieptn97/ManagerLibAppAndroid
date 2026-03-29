package com.hiha.quanlythuvien.librarian.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.fragment.app.Fragment;

import com.hiha.quanlythuvien.R;
import com.hiha.quanlythuvien.database.AppDatabase;

public class StatisticsFragment extends Fragment {
    private AppDatabase db;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_statistics, container, false);

        db = AppDatabase.getInstance(requireContext());

        TextView tvTotalBooks = view.findViewById(R.id.tvStatTotalBooks);
        TextView tvTotalVolumes = view.findViewById(R.id.tvStatTotalVolumes);
        TextView tvBorrowedCount = view.findViewById(R.id.tvStatBorrowed);
        TextView tvReturnedCount = view.findViewById(R.id.tvStatReturned);
        TextView tvOverdueCount = view.findViewById(R.id.tvStatOverdue);
        TextView tvTotalPenalty = view.findViewById(R.id.tvTotalPenalty);
//        TextView tvPendingCount = view.findViewById(R.id.tvPendingCount);
//        TextView tvRejectedCount = view.findViewById(R.id.tvRejectedCount);

        AppDatabase.databaseWriteExecutor.execute(() -> {
            int totalBooks = db.bookDao().count();
            int totalVolumes = db.bookDao().totalQuantity();
            int borrowed = db.borrowRecordDao().countApproved();
            int returned = db.borrowRecordDao().countByStatus("RETURNED");
            int overdue = db.borrowRecordDao().getOverdueRecords(System.currentTimeMillis()).size();
            double totalPenalty = db.borrowRecordDao().totalPenaltyCollected();
            int pending = db.borrowRecordDao().countPending();
            int rejected = db.borrowRecordDao().countByStatus("REJECTED");

            if (getActivity() != null) {
                requireActivity().runOnUiThread(() -> {
                    tvTotalBooks.setText(String.valueOf(totalBooks));
                    tvTotalVolumes.setText(String.valueOf(totalVolumes));
                    tvBorrowedCount.setText(String.valueOf(borrowed));
                    tvReturnedCount.setText(String.valueOf(returned));
                    tvOverdueCount.setText(String.valueOf(overdue));
                    tvTotalPenalty.setText(totalPenalty + " VNĐ");
//                    tvPendingCount.setText(String.valueOf(pending));
//                    tvRejectedCount.setText(String.valueOf(rejected));
                });
            }
        });

        return view;
    }
}
