package com.hiha.quanlythuvien;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.view.Window;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.WindowCompat;

import com.google.android.material.textfield.TextInputEditText;
import com.hiha.quanlythuvien.admin.AdminMainActivity;
import com.hiha.quanlythuvien.database.AppDatabase;
import com.hiha.quanlythuvien.entity.User;
import com.hiha.quanlythuvien.librarian.LibrarianMainActivity;
import com.hiha.quanlythuvien.reader.ReaderMainActivity;
import com.hiha.quanlythuvien.utils.Constants;
import com.hiha.quanlythuvien.utils.HashUtils;
import com.hiha.quanlythuvien.utils.SessionManager;

public class LoginActivity extends AppCompatActivity {
    private TextInputEditText etEmail, etPassword;
    private Button btnLogin;
    private TextView tvRegister, tvError;
    private AppDatabase db;
    private SessionManager session;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);


        Window window = getWindow();

// BẮT BUỘC dòng này
        window.setStatusBarColor(getResources().getColor(R.color.green_primary_dark));

// Tắt status bar trắng (icon đen)
        View decor = window.getDecorView();
        decor.setSystemUiVisibility(0);
        getWindow().setStatusBarColor(Color.RED);


        setContentView(R.layout.activity_login);


        db = AppDatabase.getInstance(this);
        session = new SessionManager(this);

        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        btnLogin = findViewById(R.id.btnLogin);
        tvRegister = findViewById(R.id.tvRegister);
        tvError = findViewById(R.id.tvError);

        btnLogin.setOnClickListener(v -> attemptLogin());
        tvRegister.setOnClickListener(v -> startActivity(new Intent(this, RegisterActivity.class)));
    }

    private void attemptLogin() {
        String email = etEmail.getText() != null ? etEmail.getText().toString().trim() : "";
        String password = etPassword.getText() != null ? etPassword.getText().toString() : "";

        if (email.isEmpty() || password.isEmpty()) {
            showError("Vui lòng điền đầy đủ thông tin");
            return;
        }

//        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
//            showError("Email không hợp lệ");
//            return;
//        }

        btnLogin.setEnabled(false);

        AppDatabase.databaseWriteExecutor.execute(() -> {
            String hashedPassword = HashUtils.sha256(password);
            User user = db.userDao().login(email, hashedPassword);

            runOnUiThread(() -> {
                btnLogin.setEnabled(true);
                if (user == null) {
                    showError("Email hoặc mật khẩu không đúng");
                } else if (Constants.STATUS_LOCKED.equals(user.getStatus())) {
                    showError("Tài khoản đã bị khóa. Liên hệ quản trị viên.");
                } else {
                    session.createSession(user.getUserId(), user.getFullName(),
                            user.getEmail(), user.getRole());

                    // Log the login action
                    AppDatabase.databaseWriteExecutor.execute(() ->
                        db.logDao().insert(new com.hiha.quanlythuvien.entity.Log(
                            user.getUserId(), "Đăng nhập",
                            user.getFullName() + " đã đăng nhập vào hệ thống")));

                    navigateByRole(user.getRole());
                    finish();
                }
            });
        });
    }

    private void showError(String msg) {
        tvError.setText(msg);
        tvError.setVisibility(View.VISIBLE);
    }

    private void navigateByRole(String role) {
        Intent intent;
        switch (role) {
            case "ADMIN":
                intent = new Intent(this, AdminMainActivity.class);
                break;
            case "LIBRARIAN":
                intent = new Intent(this, LibrarianMainActivity.class);
                break;
            default:
                intent = new Intent(this, ReaderMainActivity.class);
                break;
        }
        startActivity(intent);
    }
}
