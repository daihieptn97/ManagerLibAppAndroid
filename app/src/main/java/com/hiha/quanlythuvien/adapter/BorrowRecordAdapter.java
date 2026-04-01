package com.hiha.quanlythuvien.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.hiha.quanlythuvien.R;
import com.hiha.quanlythuvien.database.AppDatabase;
import com.hiha.quanlythuvien.entity.Book;
import com.hiha.quanlythuvien.entity.BorrowRecord;
import com.hiha.quanlythuvien.entity.User;
import com.hiha.quanlythuvien.utils.DateUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class BorrowRecordAdapter extends RecyclerView.Adapter<BorrowRecordAdapter.ViewHolder> {
    private List<BorrowRecord> records = new ArrayList<>();
    private final boolean showUserName;
    private OnRecordClickListener listener;
    private final AppDatabase db;

    public interface OnRecordClickListener {
        void onRecordClick(BorrowRecord record);
    }

    public BorrowRecordAdapter(Context context, boolean showUserName, OnRecordClickListener listener) {
        this.showUserName = showUserName;
        this.listener = listener;
        this.db = AppDatabase.getInstance(context);
    }

    public void setRecords(List<BorrowRecord> records) {
        this.records = records;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_borrow_record, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        BorrowRecord record = records.get(position);
        Context ctx = holder.itemView.getContext();

        // Get book info cached from db (run on same thread - UI thread adapter binding)
//        Book book = db.bookDao().findById(record.getBookId());
//        if (book != null) {
//            holder.tvBookTitle.setText(book.getTitle());
//        } else {
//            holder.tvBookTitle.setText("Sách #" + record.getBookId());
//        }


        // Use coroutines for cleaner async handling
        new Thread(() -> {
            Book book = db.bookDao().findById(record.getBookId());

            holder.itemView.post(() -> {
                if (book != null) {
                    holder.tvBookTitle.setText(book.getTitle());
                } else {
                    holder.tvBookTitle.setText("Sách #" + record.getBookId());
                }
            });


            if (showUserName) {
                User user = db.userDao().findById(record.getUserId());
                if (user != null) {
                    holder.tvUserName.setText("Độc giả: " + user.getFullName());
                    holder.tvUserName.setVisibility(View.VISIBLE);
                } else {
                    holder.tvUserName.setVisibility(View.GONE);
                }
            } else {
                holder.tvUserName.setVisibility(View.GONE);
            }

        }).start();

        if (record == null) {
            holder.itemView.setVisibility(View.GONE);
            return;
        }
        holder.itemView.setVisibility(View.VISIBLE);


        if (record != null) {

            holder.tvBorrowDate.setText("Mượn: " + DateUtils.formatDate(record.getBorrowDate()));
            holder.tvDueDate.setText("Hạn: " + DateUtils.formatDate(record.getDueDate()));

            String status = record.getStatus();
            holder.tvStatus.setText(getStatusText(status));
            holder.tvStatus.setTextColor(getStatusColor(ctx, status));

            if (record.getPenaltyFee() > 0) {
                holder.tvPenalty.setVisibility(View.VISIBLE);
                holder.tvPenalty.setText(String.format(Locale.getDefault(), "Phí phạt: %,.0f VND", record.getPenaltyFee()));
            } else {
                holder.tvPenalty.setVisibility(View.GONE);
            }

            holder.itemView.setOnClickListener(v -> {
                if (listener != null) listener.onRecordClick(record);
            });
        }
    }

    private String getStatusText(String status) {
        switch (status) {
            case "PENDING":
                return "Chờ Duyệt";
            case "APPROVED":
                return "Đã Duyệt";
            case "RETURNED":
                return "Đã Trả";
            case "REJECTED":
                return "Bị Từ Chối";
            case "OVERDUE":
                return "Quá Hạn";
            default:
                return status;
        }
    }

    private int getStatusColor(Context ctx, String status) {
        switch (status) {
            case "PENDING":
                return ctx.getColor(R.color.status_pending);
            case "APPROVED":
                return ctx.getColor(R.color.status_approved);
            case "RETURNED":
                return ctx.getColor(R.color.status_returned);
            case "REJECTED":
                return ctx.getColor(R.color.status_rejected);
            case "OVERDUE":
                return ctx.getColor(R.color.status_overdue);
            default:
                return ctx.getColor(R.color.text_secondary);
        }
    }

    @Override
    public int getItemCount() {
        return records.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvBookTitle, tvUserName, tvBorrowDate, tvDueDate, tvStatus, tvPenalty;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvBookTitle = itemView.findViewById(R.id.tvBookTitle);
            tvUserName = itemView.findViewById(R.id.tvUserName);
            tvBorrowDate = itemView.findViewById(R.id.tvBorrowDate);
            tvDueDate = itemView.findViewById(R.id.tvDueDate);
            tvStatus = itemView.findViewById(R.id.tvStatus);
            tvPenalty = itemView.findViewById(R.id.tvPenalty);
        }
    }
}
