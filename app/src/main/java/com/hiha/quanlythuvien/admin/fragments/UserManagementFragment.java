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

import java.util.List;

public class UserManagementFragment extends Fragment {
    private AppDatabase db;
    private SessionManager session;
    private UserAdapter adapter;
    private String currentRoleFilter = null;
    private EditText etSearch;
    private TextView tvUserCount;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_user_management, container, false);

        db = AppDatabase.getInstance(requireContext());
        session = new SessionManager(requireContext());

        etSearch = view.findViewById(R.id.etSearchUsers);
        tvUserCount = view.findViewById(R.id.tvUserCount);
        RecyclerView rvUsers = view.findViewById(R.id.rvUsers);
        Chip chipAll = view.findViewById(R.id.chipAll);
        Chip chipReader = view.findViewById(R.id.chipReader);
        Chip chipLibrarian = view.findViewById(R.id.chipLibrarian);

        adapter = new UserAdapter(requireContext(), user -> showUserActionDialog(user));
        rvUsers.setLayoutManager(new LinearLayoutManager(requireContext()));
        rvUsers.setAdapter(adapter);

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
            if (currentRoleFilter != null) {
                users = db.userDao().getByRole(currentRoleFilter);
            } else if (!query.isEmpty()) {
                users = db.userDao().search(query);
            } else {
                users = db.userDao().getAll();
            }
            if (getActivity() != null) {
                requireActivity().runOnUiThread(() -> {
                    adapter.setUsers(users);
                    tvUserCount.setText(users.size() + " người dùng");
                });
            }
        });
    }

    private void showUserActionDialog(User user) {
        String[] options;
        if (user.getStatus().equals("ACTIVE")) {
            options = new String[]{"Khoá tài khoản", "Đổi vai trò", "Xem chi tiết"};
        } else {
            options = new String[]{"Mở khoá tài khoản", "Đổi vai trò", "Xem chi tiết"};
        }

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
        String newStatus = user.getStatus().equals("ACTIVE") ? "LOCKED" : "ACTIVE";
        String msg = newStatus.equals("LOCKED") ? "Khoá tài khoản" : "Mở khoá tài khoản";
        new AlertDialog.Builder(requireContext())
                .setTitle(msg)
                .setMessage("Bạn có chắc muốn " + msg.toLowerCase() + " tài khoản " + user.getEmail() + "?")
                .setPositiveButton("Xác nhận", (dl, w) -> {
                    AppDatabase.databaseWriteExecutor.execute(() -> {
                        db.userDao().updateStatus(user.getUserId(), newStatus);

                        Log log = new Log();
                        log.setUserId(session.getUserId());
                        log.setAction(newStatus.equals("LOCKED") ? "LOCK_USER" : "UNLOCK_USER");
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
        String[] roles = {"READER", "LIBRARIAN", "ADMIN"};
        String[] roleLabels = {"Độc giả", "Thủ thư", "Admin"};
        new AlertDialog.Builder(requireContext())
                .setTitle("Đổi vai trò")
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
                        log.setDescription("Đổi vai trò userId=" + user.getUserId() + " thành " + newRole);
                        log.setCreatedAt(System.currentTimeMillis());
                        db.logDao().insert(log);

                        if (getActivity() != null) {
                            requireActivity().runOnUiThread(() -> {
                                Toast.makeText(requireContext(), "Đã đổi vai trò thành " + roleLabels[which], Toast.LENGTH_SHORT).show();
                                loadUsers();
                            });
                        }
                    });
                })
                .show();
    }

    private void showUserDetailDialog(User user) {
        String detail = "Email: " + user.getEmail() +
                "\nTên: " + user.getFullName() +
                "\nSĐT: " + (user.getPhone() != null ? user.getPhone() : "Chưa cập nhật") +
                "\nVai trò: " + user.getRole() +
                "\nTrạng thái: " + user.getStatus();
        new AlertDialog.Builder(requireContext())
                .setTitle("Chi tiết người dùng")
                .setMessage(detail)
                .setPositiveButton("Đóng", null)
                .show();
    }
}
