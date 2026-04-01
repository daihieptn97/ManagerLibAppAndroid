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
import android.os.Build;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsControllerCompat;
public class LoginActivity extends AppCompatActivity {
    private TextInputEditText etEmail, etPassword;
    private Button btnLogin;
    private TextView tvRegister, tvError;
    private AppDatabase db;
    private SessionManager session;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        if (getSupportActionBar() != null) {
            getSupportActionBar().hide();
        }


//
//        Window window = getWindow();
//
//        // ✅ API 21+: Đặt màu status bar
//        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
//            window.setStatusBarColor(getResources().getColor(R.color.green_primary_dark));
//        }
//
//        // ✅ API 23+: Đặt màu icon (white)
//        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
//            View decorView = window.getDecorView();
//            decorView.setSystemUiVisibility(0); // Icon trắng trên nền sáng
//        }
//
//        // ✅ API 30+: Dùng WindowCompat (modern approach)
//        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
//            WindowCompat.setDecorFitsSystemWindows(window, false);
//            WindowInsetsControllerCompat insetsController =
//                    new WindowInsetsControllerCompat(window, window.getDecorView());
//            insetsController.setAppearanceLightStatusBars(false); // White icons
//        }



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
