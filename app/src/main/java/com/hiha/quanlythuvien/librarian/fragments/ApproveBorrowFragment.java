package com.hiha.quanlythuvien.librarian.fragments;

import android.app.AlertDialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.tabs.TabLayout;
import com.hiha.quanlythuvien.R;
import com.hiha.quanlythuvien.adapter.BorrowRecordAdapter;
import com.hiha.quanlythuvien.database.AppDatabase;
import com.hiha.quanlythuvien.entity.BorrowRecord;
import com.hiha.quanlythuvien.entity.Log;
import com.hiha.quanlythuvien.utils.Constants;
import com.hiha.quanlythuvien.utils.DateUtils;
import com.hiha.quanlythuvien.utils.SessionManager;

import java.util.List;

public class ApproveBorrowFragment extends Fragment {
    private AppDatabase db;
    private SessionManager session;
    private BorrowRecordAdapter adapter;
    private int currentTab = 0;
    private RecyclerView rvBorrows;
    private TextView tvNoRecords;

    private static final String[] TABS = {"PENDING", "APPROVED", "OVERDUE", "RETURNED"};

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_approve_borrow, container, false);

        db = AppDatabase.getInstance(requireContext());
        session = new SessionManager(requireContext());

        TabLayout tabLayout = view.findViewById(R.id.tabLayout);
        rvBorrows = view.findViewById(R.id.rvBorrows);
        tvNoRecords = view.findViewById(R.id.tvNoRecords);

        adapter = new BorrowRecordAdapter(requireContext(), true, record -> showActionDialog(record));
        rvBorrows.setLayoutManager(new LinearLayoutManager(requireContext()));
        rvBorrows.setAdapter(adapter);

        tabLayout.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(TabLayout.Tab tab) {
                currentTab = tab.getPosition();
                loadRecords();
            }
            @Override public void onTabUnselected(TabLayout.Tab tab) {}
            @Override public void onTabReselected(TabLayout.Tab tab) {}
        });

        return view;
    }

    @Override
    public void onResume() {
        super.onResume();
        loadRecords();
    }

    private void loadRecords() {
        String status = TABS[currentTab];
        AppDatabase.databaseWriteExecutor.execute(() -> {
            List<BorrowRecord> records;
            if (status.equals("OVERDUE")) {
                records = db.borrowRecordDao().getOverdueRecords(System.currentTimeMillis());
            } else {
                records = db.borrowRecordDao().getByStatus(status);
            }
            if (getActivity() != null) {
                requireActivity().runOnUiThread(() -> {
                    adapter.setRecords(records);
                    tvNoRecords.setVisibility(records.isEmpty() ? View.VISIBLE : View.GONE);
                });
            }
        });
    }

    private void showActionDialog(BorrowRecord record) {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            com.hiha.quanlythuvien.entity.User user = db.userDao().findById(record.getUserId());
            com.hiha.quanlythuvien.entity.Book book = db.bookDao().findById(record.getBookId());
            String userName = user != null ? user.getFullName() : "Unknown";
            String bookTitle = book != null ? book.getTitle() : "Unknown";

            if (getActivity() == null) return;
            requireActivity().runOnUiThread(() -> {
                AlertDialog.Builder builder = new AlertDialog.Builder(requireContext());
                builder.setTitle("Yêu cầu mượn sách");
                builder.setMessage("Người dùng: " + userName + "\nSách: " + bookTitle +
                        "\nNgày mượn: " + DateUtils.formatDate(record.getBorrowDate()) +
                        "\nHạn trả: " + DateUtils.formatDate(record.getDueDate()) +
                        (record.getStatus().equals("OVERDUE") ? "\nPhí phạt: " + record.getPenaltyFee() + " VNĐ" : ""));

                String status = record.getStatus();
                if (status.equals("PENDING")) {
                    builder.setPositiveButton("Duyệt", (d, w) -> approveRecord(record));
                    builder.setNegativeButton("Từ chối", (d, w) -> rejectRecord(record));
                    builder.setNeutralButton("Huỷ", null);
                } else if (status.equals("APPROVED") || status.equals("OVERDUE")) {
                    builder.setPositiveButton("Xác nhận trả", (d, w) -> showReturnDialog(record));
                    builder.setNegativeButton("Đóng", null);
                } else {
                    builder.setNegativeButton("Đóng", null);
                }
                builder.show();
            });
        });
    }

    private void approveRecord(BorrowRecord record) {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            record.setStatus("APPROVED");
            db.borrowRecordDao().update(record);
            db.bookDao().decreaseAvailable(record.getBookId());

            Log log = new Log();
            log.setUserId(session.getUserId());
            log.setAction("APPROVE_BORROW");
            log.setDescription("Duyệt mượn sách bookId=" + record.getBookId() + " cho userId=" + record.getUserId());
            log.setCreatedAt(System.currentTimeMillis());
            db.logDao().insert(log);

            if (getActivity() != null) {
                requireActivity().runOnUiThread(() -> {
                    Toast.makeText(requireContext(), "Đã duyệt yêu cầu mượn", Toast.LENGTH_SHORT).show();
                    loadRecords();
                });
            }
        });
    }

    private void rejectRecord(BorrowRecord record) {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            record.setStatus("REJECTED");
            db.borrowRecordDao().update(record);

            Log log = new Log();
            log.setUserId(session.getUserId());
            log.setAction("REJECT_BORROW");
            log.setDescription("Từ chối mượn sách bookId=" + record.getBookId() + " cho userId=" + record.getUserId());
            log.setCreatedAt(System.currentTimeMillis());
            db.logDao().insert(log);

            if (getActivity() != null) {
                requireActivity().runOnUiThread(() -> {
                    Toast.makeText(requireContext(), "Đã từ chối yêu cầu mượn", Toast.LENGTH_SHORT).show();
                    loadRecords();
                });
            }
        });
    }

    private void showReturnDialog(BorrowRecord record) {
        View dialogView = LayoutInflater.from(requireContext()).inflate(android.R.layout.simple_list_item_1, null);
        long now = System.currentTimeMillis();
        long overdueMs = DateUtils.daysOverdue(record.getDueDate());
        
        int penaltyPerDay = new SessionManager(requireContext()).getSystemPenaltyPerDay();
        long penalty = overdueMs > 0 ? overdueMs * penaltyPerDay : 0;

        AlertDialog.Builder builder = new AlertDialog.Builder(requireContext());
        builder.setTitle("Xác nhận trả sách");
        String msg = "Ngày trả: " + DateUtils.formatDate(now);
        if (penalty > 0) {
            msg += "\nQuá hạn " + overdueMs + " ngày\nPhí phạt: " + penalty + " VNĐ";
        }
        builder.setMessage(msg);
        final long finalPenalty = penalty;
        builder.setPositiveButton("Xác nhận trả", (d, w) -> {
            AppDatabase.databaseWriteExecutor.execute(() -> {
                record.setStatus("RETURNED");
                record.setReturnDate(now);
                record.setPenaltyFee(finalPenalty);
                db.borrowRecordDao().update(record);
                db.bookDao().increaseAvailable(record.getBookId());

                Log log = new Log();
                log.setUserId(session.getUserId());
                log.setAction("RETURN_BOOK");
                log.setDescription("Xác nhận trả sách bookId=" + record.getBookId() + " từ userId=" + record.getUserId() + ", phí phạt=" + finalPenalty);
                log.setCreatedAt(System.currentTimeMillis());
                db.logDao().insert(log);

                if (getActivity() != null) {
                    requireActivity().runOnUiThread(() -> {
                        Toast.makeText(requireContext(), "Đã xác nhận trả sách", Toast.LENGTH_SHORT).show();
                        loadRecords();
                    });
                }
            });
        });
        builder.setNegativeButton("Huỷ", null);
        builder.show();
    }
}
