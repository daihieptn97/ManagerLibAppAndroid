package com.hiha.quanlythuvien.reader.fragments;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;

import com.google.android.material.textfield.TextInputEditText;
import com.hiha.quanlythuvien.LoginActivity;
import com.hiha.quanlythuvien.R;
import com.hiha.quanlythuvien.database.AppDatabase;
import com.hiha.quanlythuvien.entity.User;
import com.hiha.quanlythuvien.utils.HashUtils;
import com.hiha.quanlythuvien.utils.SessionManager;

public class AccountFragment extends Fragment {
    private AppDatabase db;
    private SessionManager session;
    private User currentUser;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_account, container, false);

        db = AppDatabase.getInstance(requireContext());
        session = new SessionManager(requireContext());

        TextView tvAvatarLarge = view.findViewById(R.id.tvAvatarLarge);
        TextView tvName = view.findViewById(R.id.tvName);
        TextView tvRoleLabel = view.findViewById(R.id.tvRoleLabel);
        TextInputEditText etFullName = view.findViewById(R.id.etFullName);
        TextInputEditText etEmail = view.findViewById(R.id.etEmail);
        TextInputEditText etPhone = view.findViewById(R.id.etPhone);
        TextInputEditText etCurrentPassword = view.findViewById(R.id.etCurrentPassword);
        TextInputEditText etNewPassword = view.findViewById(R.id.etNewPassword);
        Button btnSaveInfo = view.findViewById(R.id.btnSaveInfo);
        Button btnChangePassword = view.findViewById(R.id.btnChangePassword);
        Button btnLogout = view.findViewById(R.id.btnLogout);

        // Load user info
        AppDatabase.databaseWriteExecutor.execute(() -> {
            currentUser = db.userDao().findById(session.getUserId());
            if (currentUser != null && getActivity() != null) {
                requireActivity().runOnUiThread(() -> {
                    String initials = currentUser.getFullName().isEmpty() ? "?" :
                            String.valueOf(currentUser.getFullName().charAt(0)).toUpperCase();
                    tvAvatarLarge.setText(initials);
                    tvName.setText(currentUser.getFullName());
                    String roleText = "ADMIN".equals(currentUser.getRole()) ? "Quản trị viên" :
                            "LIBRARIAN".equals(currentUser.getRole()) ? "Thủ thư" : "Độc giả";
                    tvRoleLabel.setText(roleText);
                    etFullName.setText(currentUser.getFullName());
                    etEmail.setText(currentUser.getEmail());
                    etPhone.setText(currentUser.getPhone());
                });
            }
        });

        btnSaveInfo.setOnClickListener(v -> {
            if (currentUser == null) return;
            String newName = etFullName.getText() != null ? etFullName.getText().toString().trim() : "";
            String newPhone = etPhone.getText() != null ? etPhone.getText().toString().trim() : "";

            if (newName.isEmpty() || newPhone.isEmpty()) {
                Toast.makeText(requireContext(), "Vui lòng điền đầy đủ thông tin", Toast.LENGTH_SHORT).show();
                return;
            }
//            if (newPhone.length() != 10 || !newPhone.matches("\\d+")) {
//                Toast.makeText(requireContext(), "Số điện thoại không hợp lệ", Toast.LENGTH_SHORT).show();
//                return;
//            }

            AppDatabase.databaseWriteExecutor.execute(() -> {
                currentUser.setFullName(newName);
                currentUser.setPhone(newPhone);
                currentUser.setUpdatedAt(System.currentTimeMillis());
                db.userDao().update(currentUser);
                session.createSession(currentUser.getUserId(), newName, currentUser.getEmail(), currentUser.getRole());
                db.logDao().insert(new com.hiha.quanlythuvien.entity.Log(
                    currentUser.getUserId(), "Cập nhật thông tin", "Cập nhật thông tin cá nhân"));
                requireActivity().runOnUiThread(() -> {
                    tvName.setText(newName);
                    Toast.makeText(requireContext(), "Đã cập nhật thông tin", Toast.LENGTH_SHORT).show();
                });
            });
        });

        btnChangePassword.setOnClickListener(v -> {
            if (currentUser == null) return;
            String current = etCurrentPassword.getText() != null ? etCurrentPassword.getText().toString() : "";
            String newPass = etNewPassword.getText() != null ? etNewPassword.getText().toString() : "";

            if (current.isEmpty() || newPass.isEmpty()) {
                Toast.makeText(requireContext(), "Vui lòng điền đầy đủ", Toast.LENGTH_SHORT).show();
                return;
            }
            if (newPass.length() < 8) {
                Toast.makeText(requireContext(), "Mật khẩu mới phải ít nhất 8 ký tự", Toast.LENGTH_SHORT).show();
                return;
            }

            AppDatabase.databaseWriteExecutor.execute(() -> {
                String hashedCurrent = HashUtils.sha256(current);
                if (!hashedCurrent.equals(currentUser.getPassword())) {
                    requireActivity().runOnUiThread(() ->
                        Toast.makeText(requireContext(), "Mật khẩu hiện tại không đúng", Toast.LENGTH_SHORT).show());
                    return;
                }
                currentUser.setPassword(HashUtils.sha256(newPass));
                currentUser.setUpdatedAt(System.currentTimeMillis());
                db.userDao().update(currentUser);
                db.logDao().insert(new com.hiha.quanlythuvien.entity.Log(
                    currentUser.getUserId(), "Đổi mật khẩu", "Đã đổi mật khẩu thành công"));
                requireActivity().runOnUiThread(() -> {
                    etCurrentPassword.setText("");
                    etNewPassword.setText("");
                    Toast.makeText(requireContext(), "Đổi mật khẩu thành công", Toast.LENGTH_SHORT).show();
                });
            });
        });

        btnLogout.setOnClickListener(v -> {
            new AlertDialog.Builder(requireContext())
                    .setTitle("Đăng Xuất")
                    .setMessage("Bạn có chắc muốn đăng xuất?")
                    .setPositiveButton("Đăng xuất", (dialog, which) -> {
                        session.logout();
                        startActivity(new Intent(requireContext(), LoginActivity.class));
                        requireActivity().finish();
                    })
                    .setNegativeButton("Hủy", null)
                    .show();
        });

        return view;
    }
}
