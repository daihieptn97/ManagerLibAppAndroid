package com.hiha.quanlythuvien;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.google.android.material.textfield.TextInputEditText;
import com.hiha.quanlythuvien.database.AppDatabase;
import com.hiha.quanlythuvien.entity.User;
import com.hiha.quanlythuvien.reader.ReaderMainActivity;
import com.hiha.quanlythuvien.utils.Constants;
import com.hiha.quanlythuvien.utils.HashUtils;
import com.hiha.quanlythuvien.utils.SessionManager;

public class RegisterActivity extends AppCompatActivity {
    private TextInputEditText etFullName, etEmail, etPhone, etPassword, etConfirmPassword;
    private Button btnRegister;
    private TextView tvError;
    private AppDatabase db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Đăng ký tài khoản");
            getSupportActionBar().setDisplayHomeAsUpEnabled(true); // Hiển thị nút Back mặc định
// Code ép màu Status Bar
            Window window = getWindow();
            window.clearFlags(WindowManager.LayoutParams.FLAG_TRANSLUCENT_STATUS);
            window.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
            window.setStatusBarColor(ContextCompat.getColor(this, R.color.green_primary_dark));
        }


        db = AppDatabase.getInstance(this);

        etFullName = findViewById(R.id.etFullName);
        etEmail = findViewById(R.id.etEmail);
        etPhone = findViewById(R.id.etPhone);
        etPassword = findViewById(R.id.etPassword);
        etConfirmPassword = findViewById(R.id.etConfirmPassword);
        btnRegister = findViewById(R.id.btnRegister);
        tvError = findViewById(R.id.tvError);

//        ImageView btnBack = findViewById(R.id.btnBack);
//        btnBack.setOnClickListener(v -> finish());

        btnRegister.setOnClickListener(v -> attemptRegister());
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }

    private void attemptRegister() {
        String fullName = etFullName.getText() != null ? etFullName.getText().toString().trim() : "";
        String email = etEmail.getText() != null ? etEmail.getText().toString().trim() : "";
        String phone = etPhone.getText() != null ? etPhone.getText().toString().trim() : "";
        String password = etPassword.getText() != null ? etPassword.getText().toString() : "";
        String confirmPassword = etConfirmPassword.getText() != null ? etConfirmPassword.getText().toString() : "";

        if (fullName.isEmpty() || email.isEmpty() || phone.isEmpty() || password.isEmpty()) {
            showError("Vui lòng điền đầy đủ thông tin");
            return;
        }
//        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
//            showError("Email không hợp lệ");
//            return;
//        }
//        if (phone.length() != 10 || !phone.matches("\\d+")) {
//            showError("Số điện thoại phải gồm 10 chữ số");
//            return;
//        }
//        if (password.length() < 8) {
//            showError("Mật khẩu phải có ít nhất 8 ký tự");
//            return;
//        }
        if (!password.equals(confirmPassword)) {
            showError("Mật khẩu xác nhận không khớp");
            return;
        }

        btnRegister.setEnabled(false);

        String finalFullName = fullName;
        String finalEmail = email;
        String finalPhone = phone;

        AppDatabase.databaseWriteExecutor.execute(() -> {
            // Check email uniqueness
            User existing = db.userDao().findByEmail(finalEmail);
            if (existing != null) {
                runOnUiThread(() -> {
                    btnRegister.setEnabled(true);
                    showError("Email đã được sử dụng");
                });
                return;
            }

            User newUser = new User(finalEmail, HashUtils.sha256(password),
                    finalFullName, finalPhone, Constants.ROLE_READER);
            long newId = db.userDao().insert(newUser);

            db.logDao().insert(new com.hiha.quanlythuvien.entity.Log(
                (int) newId, "Đăng ký", finalFullName + " đã tạo tài khoản mới"));

            runOnUiThread(() -> {
                SessionManager session = new SessionManager(this);
                session.createSession((int) newId, finalFullName, finalEmail, Constants.ROLE_READER);
                startActivity(new Intent(this, ReaderMainActivity.class));
                finish();
            });
        });
    }

    private void showError(String msg) {
        tvError.setText(msg);
        tvError.setVisibility(View.VISIBLE);
    }
}
