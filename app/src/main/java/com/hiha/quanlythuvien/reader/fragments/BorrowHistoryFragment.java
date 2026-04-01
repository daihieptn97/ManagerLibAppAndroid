package com.hiha.quanlythuvien.reader.fragments;

import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.tabs.TabLayout;
import com.hiha.quanlythuvien.R;
import com.hiha.quanlythuvien.adapter.BorrowRecordAdapter;
import com.hiha.quanlythuvien.adapter.BorrowRecordItem;
import com.hiha.quanlythuvien.database.AppDatabase;
import com.hiha.quanlythuvien.entity.Book;
import com.hiha.quanlythuvien.entity.BorrowRecord;
import com.hiha.quanlythuvien.utils.SessionManager;

import java.util.ArrayList;
import java.util.List;

public class BorrowHistoryFragment extends Fragment {
    private AppDatabase db;
    private SessionManager session;
    private BorrowRecordAdapter adapter;
    private TextView tvEmpty;
    private int currentTab = 0;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_borrow_history, container, false);

        db = AppDatabase.getInstance(requireContext());
        session = new SessionManager(requireContext());

        RecyclerView rvBorrows = view.findViewById(R.id.rvBorrows);
        TabLayout tabLayout = view.findViewById(R.id.tabLayout);
        tvEmpty = view.findViewById(R.id.tvEmpty);

        adapter = new BorrowRecordAdapter(requireContext(), true, new BorrowRecordAdapter.OnRecordClickListener() {
            @Override
            public void onRecordClick(BorrowRecord record) {

            }
        });

        rvBorrows.setLayoutManager(new LinearLayoutManager(requireContext()));
        rvBorrows.setAdapter(adapter);

        loadTab(0);

        tabLayout.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(TabLayout.Tab tab) {
                currentTab = tab.getPosition();
                loadTab(currentTab);
            }

            @Override
            public void onTabUnselected(TabLayout.Tab tab) {
            }

            @Override
            public void onTabReselected(TabLayout.Tab tab) {
            }
        });

        return view;
    }



    private void loadTab(int tab) {
        int userId = session.getUserId();
        AppDatabase.databaseWriteExecutor.execute(() -> {
            List<BorrowRecord> records;
            switch (tab) {
                case 0: // Đang mượn (APPROVED)
                    records = db.borrowRecordDao().getByUserAndStatus(userId, "APPROVED");
                    break;
                case 1: // Chờ duyệt (PENDING)
                    records = db.borrowRecordDao().getByUserAndStatus(userId, "PENDING");
                    break;
                case 2: // Đã trả (RETURNED + REJECTED)
                    records = db.borrowRecordDao().getByUserAndStatus(userId, "RETURNED");
                    List<BorrowRecord> rejected = db.borrowRecordDao().getByUserAndStatus(userId, "REJECTED");
                    records.addAll(rejected);
                    break;
                default:
                    records = new ArrayList<>();
            }

            Log.d("DEBUG123", "loadTab: " + records.size());

            if (getActivity() != null) {
                requireActivity().runOnUiThread(() -> {
                    adapter.setRecords(records);
                    if (records.isEmpty()) {
                        tvEmpty.setVisibility(View.VISIBLE);
                    } else {

                        tvEmpty.setVisibility(View.GONE);
                    }
                });
            }
        });
    }
}
