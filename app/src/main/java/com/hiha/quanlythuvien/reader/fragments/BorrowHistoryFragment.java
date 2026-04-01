package com.hiha.quanlythuvien.reader.fragments;

import android.app.AlertDialog;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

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

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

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
                showReturnDialog(record);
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

    AlertDialog dialog;

    private void showReturnDialog(BorrowRecord record) {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            Book book = db.bookDao().findById(record.getBookId());

            if (getActivity() != null) {
                requireActivity().runOnUiThread(() -> {
                    LayoutInflater inflater = LayoutInflater.from(requireContext());
                    View dialogView = inflater.inflate(R.layout.dialog_return_book, null);

                    // Get views from dialog
                    TextView tvBookTitle = dialogView.findViewById(R.id.tvBookTitle);
                    TextView tvAuthor = dialogView.findViewById(R.id.tvAuthor);
                    TextView tvBorrowDate = dialogView.findViewById(R.id.tvBorrowDate);
                    TextView tvDueDate = dialogView.findViewById(R.id.tvDueDate);
                    TextView tvStatus = dialogView.findViewById(R.id.tvStatus);
                    Button btnReturn = dialogView.findViewById(R.id.btnReturn);
                    Button btnCancel = dialogView.findViewById(R.id.btnCancel);

                    // Set data
                    if (book != null) {
                        tvBookTitle.setText(book.getTitle());
                        tvAuthor.setText("Tác giả: " + book.getAuthor());
                    }

                    SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy", new Locale("vi", "VN"));
                    tvBorrowDate.setText("Ngày mượn: " + dateFormat.format(new Date(record.getBorrowDate())));
                    tvDueDate.setText("Hạn trả: " + dateFormat.format(new Date(record.getDueDate())));
                    tvStatus.setText("Trạng thái: " + getStatusText(record.getStatus()));

                    // Set button listeners
                    btnReturn.setOnClickListener(v -> {
                        if (record.getStatus().equals("APPROVED")) {
                            returnBook(record);
                        } else {
                            Toast.makeText(requireContext(), "Chỉ có thể trả sách đang được mượn", Toast.LENGTH_SHORT).show();
                        }
                    });

                    btnCancel.setOnClickListener(v -> {
                        // Close dialog
                        dialog.dismiss();
                    });

                    // Create and show dialog
                    dialog = new AlertDialog.Builder(requireContext())
                            .setView(dialogView)
                            .setCancelable(true)
                            .create();

                    dialog.show();
                });
            }
        });
    }

    private void returnBook(BorrowRecord record) {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            long currentTimeMillis = System.currentTimeMillis();
            double penaltyFee = 0.0;

            // Calculate penalty if overdue
            if (currentTimeMillis > record.getDueDate()) {
                long daysOverdue = (currentTimeMillis - record.getDueDate()) / (1000 * 60 * 60 * 24);
                penaltyFee = daysOverdue * 10000; // 10,000 VND per day
            }

            // Update record status
            db.borrowRecordDao().markReturned(record.getRecordId(), currentTimeMillis, penaltyFee, currentTimeMillis);

            if (getActivity() != null) {
                requireActivity().runOnUiThread(() -> {
                    Toast.makeText(requireContext(), "Trả sách thành công!", Toast.LENGTH_SHORT).show();
                    loadTab(currentTab); // Refresh list
                    dialog.dismiss(); // 🔥 thêm dòng này
                });
            }
        });
    }

    private String getStatusText(String status) {
        switch (status) {
            case "APPROVED":
                return "Đang mượn";
            case "PENDING":
                return "Chờ duyệt";
            case "RETURNED":
                return "Đã trả";
            case "REJECTED":
                return "Từ chối";
            default:
                return status;
        }
    }
}
