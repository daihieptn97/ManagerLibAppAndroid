package com.hiha.quanlythuvien.admin.fragments;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.TextView;

import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.hiha.quanlythuvien.R;
import com.hiha.quanlythuvien.adapter.LogAdapter;
import com.hiha.quanlythuvien.database.AppDatabase;
import com.hiha.quanlythuvien.entity.Log;

import java.util.List;

public class LogsFragment extends Fragment {
    private AppDatabase db;
    private LogAdapter adapter;
    private EditText etSearch;
    private TextView tvLogCount;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_logs, container, false);

        db = AppDatabase.getInstance(requireContext());

        etSearch = view.findViewById(R.id.etSearchLogs);
        tvLogCount = view.findViewById(R.id.tvLogCount);
        RecyclerView rvLogs = view.findViewById(R.id.rvLogs);

        adapter = new LogAdapter(requireContext());
        rvLogs.setLayoutManager(new LinearLayoutManager(requireContext()));
        rvLogs.setAdapter(adapter);

        etSearch.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                loadLogs(s.toString().trim());
            }
            @Override public void afterTextChanged(Editable s) {}
        });

        return view;
    }

    @Override
    public void onResume() {
        super.onResume();
        loadLogs("");
    }

    private void loadLogs(String query) {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            List<Log> logs;
            if (query.isEmpty()) {
                logs = db.logDao().getAll();
            } else {
                logs = db.logDao().getByAction(query);
            }
            if (getActivity() != null) {
                requireActivity().runOnUiThread(() -> {
                    adapter.setLogs(logs);
                    tvLogCount.setText(logs.size() + " hoạt động");
                });
            }
        });
    }
}
