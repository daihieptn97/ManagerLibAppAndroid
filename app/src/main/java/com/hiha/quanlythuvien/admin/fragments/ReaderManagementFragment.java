package com.hiha.quanlythuvien.admin.fragments;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.chip.Chip;
import com.hiha.quanlythuvien.R;
import com.hiha.quanlythuvien.adapter.UserAdapter;
import com.hiha.quanlythuvien.database.AppDatabase;
import com.hiha.quanlythuvien.entity.Log;
import com.hiha.quanlythuvien.entity.User;
import com.hiha.quanlythuvien.utils.SessionManager;

import java.util.ArrayList;
import java.util.List;

public class ReaderManagementFragment extends Fragment {

    private AppDatabase db;
    private SessionManager session;
    private UserAdapter adapter;
    private EditText etSearch;
    private TextView tvReaderCount;
    // null = all (READER + LIBRARIAN), "READER" or "LIBRARIAN"
    private String currentRoleFilter = null;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_reader_management, container, false);

        db = AppDatabase.getInstance(requireContext());
        session = new SessionManager(requireContext());

        etSearch = view.findViewById(R.id.etSearchReaders);
        tvReaderCount = view.findViewById(R.id.tvReaderCount);

        RecyclerView rvReaders = view.findViewById(R.id.rvReaders);
        Chip chipAll = view.findViewById(R.id.chipAllReaders);
        Chip chipReader = view.findViewById(R.id.chipOnlyReaders);
        Chip chipLibrarian = view.findViewById(R.id.chipOnlyLibrarians);

        adapter = new UserAdapter(user -> showUserActionDialog(user));
        rvReaders.setLayoutManager(new LinearLayoutManager(requireContext()));
        rvReaders.setAdapter(adapter);

        chipAll.setOnClickListener(v -> { currentRoleFilter = null; loadUsers(); });
        chipReader.setOnClickListener(v -> { currentRoleFilter = "READER"; loadUsers(); });
        chipLibrarian.setOnClickListener(v -> { currentRoleFilter = "LIBRARIAN"; loadUsers(); });

        etSearch.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) { loadUsers(); }
            @Override public void afterTextChanged(Editable s) {}
        });

        return view;
    }

    @Override
    public void onResume() {
        super.onResume();
        loadUsers();
    }

    private void loadUsers() {
        String query = etSearch != null ? etSearch.getText().toString().trim() : "";
        AppDatabase.databaseWriteExecutor.execute(() -> {
            List<User> users;
            if (currentRoleFilter != null && !query.isEmpty()) {
                // Filter by role AND search query
                List<User> byRole = db.userDao().getByRole(currentRoleFilter);
                users = new ArrayList<>();
                String lowerQuery = query.toLowerCase();
                for (User u : byRole) {
                    if (u.getFullName().toLowerCase().contains(lowerQuery)
                            || u.getEmail().toLowerCase().contains(lowerQuery)) {
                        users.add(u);
                    }
                }
            } else if (currentRoleFilter != null) {
                users = db.userDao().getByRole(currentRoleFilter);
            } else if (!query.isEmpty()) {
                // Search among READER and LIBRARIAN only
                List<User> searched = db.userDao().search(query);
                users = new ArrayList<>();
                for (User u : searched) {
                    if ("READER".equals(u.getRole()) || "LIBRARIAN".equals(u.getRole())) {
                        users.add(u);
                    }
                }
            } else {
                // All READERs and LIBRARIANs
                List<User> readers = db.userDao().getByRole("READER");
                List<User> librarians = db.userDao().getByRole("LIBRARIAN");
                users = new ArrayList<>();
                users.addAll(readers);
                users.addAll(librarians);
            }

            List<User> finalUsers = users;
            if (getActivity() != null) {
                requireActivity().runOnUiThread(() -> {
                    adapter.setUsers(finalUsers);
                    tvReaderCount.setText(finalUsers.size() + " người dùng");
                });
            }
        });
    }

    private void showUserActionDialog(User user) {
        String statusLabel = "ACTIVE".equals(user.getStatus()) ? "Khoá tài khoản" : "Mở khoá tài khoản";
        String[] options = {statusLabel, "Cấp quyền", "Xem chi tiết"};

        new AlertDialog.Builder(requireContext())
                .setTitle(user.getFullName())
                .setItems(options, (d, which) -> {
                    if (which == 0) {
                        toggleUserStatus(user);
                    } else if (which == 1) {
                        showChangeRoleDialog(user);
                    } else {
                        showUserDetailDialog(user);
                    }
                })
                .show();
    }

    private void toggleUserStatus(User user) {
        String newStatus = "ACTIVE".equals(user.getStatus()) ? "LOCKED" : "ACTIVE";
        String msg = "LOCKED".equals(newStatus) ? "Khoá tài khoản" : "Mở khoá tài khoản";
        new AlertDialog.Builder(requireContext())
                .setTitle(msg)
                .setMessage("Bạn có chắc muốn " + msg.toLowerCase() + " tài khoản " + user.getEmail() + "?")
                .setPositiveButton("Xác nhận", (dl, w) -> {
                    AppDatabase.databaseWriteExecutor.execute(() -> {
                        db.userDao().updateStatus(user.getUserId(), newStatus);

                        Log log = new Log();
                        log.setUserId(session.getUserId());
                        log.setAction("LOCKED".equals(newStatus) ? "LOCK_USER" : "UNLOCK_USER");
                        log.setDescription(msg + " userId=" + user.getUserId() + " (" + user.getEmail() + ")");
                        log.setCreatedAt(System.currentTimeMillis());
                        db.logDao().insert(log);

                        if (getActivity() != null) {
                            requireActivity().runOnUiThread(() -> {
                                Toast.makeText(requireContext(), msg + " thành công", Toast.LENGTH_SHORT).show();
                                loadUsers();
                            });
                        }
                    });
                })
                .setNegativeButton("Huỷ", null)
                .show();
    }

    private void showChangeRoleDialog(User user) {
        // Only allow switching between READER and LIBRARIAN
        String[] roles = {"READER", "LIBRARIAN"};
        String[] roleLabels = {"Độc giả", "Thủ thư"};

        new AlertDialog.Builder(requireContext())
                .setTitle("Cấp quyền cho " + user.getFullName())
                .setItems(roleLabels, (d, which) -> {
                    String newRole = roles[which];
                    if (newRole.equals(user.getRole())) {
                        Toast.makeText(requireContext(), "Người dùng đã có vai trò này", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    AppDatabase.databaseWriteExecutor.execute(() -> {
                        db.userDao().updateRole(user.getUserId(), newRole);

                        Log log = new Log();
                        log.setUserId(session.getUserId());
                        log.setAction("CHANGE_ROLE");
                        log.setDescription("Cấp quyền userId=" + user.getUserId()
                                + " (" + user.getEmail() + ") thành " + newRole);
                        log.setCreatedAt(System.currentTimeMillis());
                        db.logDao().insert(log);

                        if (getActivity() != null) {
                            requireActivity().runOnUiThread(() -> {
                                Toast.makeText(requireContext(),
                                        "Đã cấp quyền " + roleLabels[which] + " thành công",
                                        Toast.LENGTH_SHORT).show();
                                loadUsers();
                            });
                        }
                    });
                })
                .show();
    }

    private void showUserDetailDialog(User user) {
        String roleLabel;
        switch (user.getRole()) {
            case "LIBRARIAN": roleLabel = "Thủ thư"; break;
            case "ADMIN": roleLabel = "Quản trị viên"; break;
            default: roleLabel = "Độc giả"; break;
        }
        String statusLabel = "ACTIVE".equals(user.getStatus()) ? "Hoạt động"
                : "LOCKED".equals(user.getStatus()) ? "Bị khóa" : "Vô hiệu";

        String detail = "Email: " + user.getEmail()
                + "\nHọ tên: " + user.getFullName()
                + "\nSĐT: " + (user.getPhone() != null ? user.getPhone() : "Chưa cập nhật")
                + "\nVai trò: " + roleLabel
                + "\nTrạng thái: " + statusLabel;

        new AlertDialog.Builder(requireContext())
                .setTitle("Chi tiết người dùng")
                .setMessage(detail)
                .setPositiveButton("Đóng", null)
                .show();
    }
}
