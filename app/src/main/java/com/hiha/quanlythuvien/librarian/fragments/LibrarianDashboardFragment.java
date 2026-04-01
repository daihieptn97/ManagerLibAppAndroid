package com.hiha.quanlythuvien.librarian.fragments;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.hiha.quanlythuvien.LoginActivity;
import com.hiha.quanlythuvien.R;
import com.hiha.quanlythuvien.adapter.BorrowRecordAdapter;
import com.hiha.quanlythuvien.adapter.BorrowRecordItem;
import com.hiha.quanlythuvien.database.AppDatabase;
import com.hiha.quanlythuvien.entity.Book;
import com.hiha.quanlythuvien.entity.BorrowRecord;
import com.hiha.quanlythuvien.entity.User;
import com.hiha.quanlythuvien.utils.SessionManager;

import java.util.ArrayList;
import java.util.List;

public class LibrarianDashboardFragment extends Fragment {
    private AppDatabase db;
    private SessionManager session;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_librarian_dashboard, container, false);

        db = AppDatabase.getInstance(requireContext());
        session = new SessionManager(requireContext());

        TextView tvLibrarianName = view.findViewById(R.id.tvLibrarianName);
        TextView tvTotalBooks = view.findViewById(R.id.tvTotalBooks);
        TextView tvPendingBorrows = view.findViewById(R.id.tvPendingBorrows);
        TextView tvActiveBorrows = view.findViewById(R.id.tvActiveBorrows);
        TextView tvOverdueBorrows = view.findViewById(R.id.tvOverdueBorrows);
        TextView tvTotalReaders = view.findViewById(R.id.tvTotalReaders);
        RecyclerView rvPendingRequests = view.findViewById(R.id.rvPendingRequests);
        TextView tvNoPending = view.findViewById(R.id.tvNoPending);
        TextView tvViewAll = view.findViewById(R.id.tvViewAll);

        tvLibrarianName.setText(session.getUserName());

//        BorrowRecordAdapter adapter = new BorrowRecordAdapter(true, record -> {
//            // Navigate to approve tab
//        });
        BorrowRecordAdapter adapter = new BorrowRecordAdapter(requireContext(),true, record -> {
            // Navigate to approve tab
        });
//        adapter = new BorrowRecordAdapter(requireContext(), true, record -> showActionDialog(record));

        rvPendingRequests.setLayoutManager(new LinearLayoutManager(requireContext()));
        rvPendingRequests.setAdapter(adapter);

        tvViewAll.setOnClickListener(v -> {
            // Switch to approve borrow tab - handled by parent activity bottom nav
        });

        AppDatabase.databaseWriteExecutor.execute(() -> {
            int totalBooks = db.bookDao().count();
            int pending = db.borrowRecordDao().countPending();
            int active = db.borrowRecordDao().countApproved();
            List<BorrowRecord> overdueList = db.borrowRecordDao().getOverdueRecords(System.currentTimeMillis());
            int totalReaders = db.userDao().countByRole("READER");
            List<BorrowRecord> pendingList = db.borrowRecordDao().getPendingRequests();


            List<BorrowRecord> pendingItems = new ArrayList<>();
            for (BorrowRecord r : pendingList) {
                Book book = db.bookDao().findById(r.getBookId());
                User user = db.userDao().findById(r.getUserId());
                pendingItems.add(new BorrowRecord(user.getUserId(), book.getBookId(), r.getDueDate()));
            }

            if (getActivity() != null) {
                requireActivity().runOnUiThread(() -> {
                    tvTotalBooks.setText(String.valueOf(totalBooks));
                    tvPendingBorrows.setText(String.valueOf(pending));
                    tvActiveBorrows.setText(String.valueOf(active));
                    tvOverdueBorrows.setText(String.valueOf(overdueList.size()));
                    tvTotalReaders.setText(String.valueOf(totalReaders));

                    adapter.setRecords(pendingItems);
                    if (pendingItems.isEmpty()) {
                        tvNoPending.setVisibility(View.VISIBLE);
                    } else {
                        tvNoPending.setVisibility(View.GONE);
                    }
                });
            }
        });

        return view;
    }
}
