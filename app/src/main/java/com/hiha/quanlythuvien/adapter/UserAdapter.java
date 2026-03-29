package com.hiha.quanlythuvien.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.hiha.quanlythuvien.R;
import com.hiha.quanlythuvien.entity.User;

import java.util.ArrayList;
import java.util.List;

public class UserAdapter extends RecyclerView.Adapter<UserAdapter.ViewHolder> {
    private List<User> users = new ArrayList<>();
    private OnUserClickListener listener;

    public interface OnUserClickListener {
        void onUserClick(User user);
    }

    public UserAdapter(OnUserClickListener listener) {
        this.listener = listener;
    }

    public UserAdapter(android.content.Context context, OnUserClickListener listener) {
        this.listener = listener;
    }

    public void setUsers(List<User> users) {
        this.users = users;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_user, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        User user = users.get(position);
        holder.tvFullName.setText(user.getFullName());
        holder.tvEmail.setText(user.getEmail());

        // Avatar initial
        String initials = user.getFullName().isEmpty() ? "?" :
                String.valueOf(user.getFullName().charAt(0)).toUpperCase();
        holder.tvAvatar.setText(initials);

        // Role display
        switch (user.getRole()) {
            case "ADMIN": holder.tvRole.setText("Quản trị viên"); break;
            case "LIBRARIAN": holder.tvRole.setText("Thủ thư"); break;
            default: holder.tvRole.setText("Độc giả"); break;
        }

        // Status display
        if ("ACTIVE".equals(user.getStatus())) {
            holder.tvUserStatus.setText("Hoạt động");
            holder.tvUserStatus.setTextColor(holder.itemView.getContext().getColor(R.color.status_approved));
        } else if ("LOCKED".equals(user.getStatus())) {
            holder.tvUserStatus.setText("Bị khóa");
            holder.tvUserStatus.setTextColor(holder.itemView.getContext().getColor(R.color.status_rejected));
        } else {
            holder.tvUserStatus.setText("Vô hiệu");
            holder.tvUserStatus.setTextColor(holder.itemView.getContext().getColor(R.color.gray));
        }

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) listener.onUserClick(user);
        });

        holder.ivMore.setOnClickListener(v -> {
            if (listener != null) listener.onUserClick(user);
        });
    }

    @Override
    public int getItemCount() { return users.size(); }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvAvatar, tvFullName, tvEmail, tvRole, tvUserStatus;
        ImageView ivMore;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvAvatar = itemView.findViewById(R.id.tvAvatar);
            tvFullName = itemView.findViewById(R.id.tvFullName);
            tvEmail = itemView.findViewById(R.id.tvEmail);
            tvRole = itemView.findViewById(R.id.tvRole);
            tvUserStatus = itemView.findViewById(R.id.tvUserStatus);
            ivMore = itemView.findViewById(R.id.ivMore);
        }
    }
}
