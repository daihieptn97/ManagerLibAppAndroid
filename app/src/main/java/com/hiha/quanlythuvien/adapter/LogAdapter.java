package com.hiha.quanlythuvien.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.hiha.quanlythuvien.R;
import com.hiha.quanlythuvien.entity.Log;
import com.hiha.quanlythuvien.utils.DateUtils;

import java.util.ArrayList;
import java.util.List;

public class LogAdapter extends RecyclerView.Adapter<LogAdapter.ViewHolder> {
    private List<Log> logs = new ArrayList<>();

    public LogAdapter() {}

    public LogAdapter(android.content.Context context) {}

    public void setLogs(List<Log> logs) {
        this.logs = logs;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_log, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Log log = logs.get(position);
        holder.tvAction.setText(log.getAction());
        holder.tvLogDescription.setText(log.getDescription());
        holder.tvLogTime.setText(DateUtils.formatDateTime(log.getCreatedAt()));
    }

    @Override
    public int getItemCount() { return logs.size(); }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvAction, tvLogDescription, tvLogTime;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvAction = itemView.findViewById(R.id.tvAction);
            tvLogDescription = itemView.findViewById(R.id.tvLogDescription);
            tvLogTime = itemView.findViewById(R.id.tvLogTime);
        }
    }
}
