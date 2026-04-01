package com.hiha.quanlythuvien;

import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.Window;

import androidx.appcompat.app.AppCompatActivity;

import com.hiha.quanlythuvien.admin.AdminMainActivity;
import com.hiha.quanlythuvien.librarian.LibrarianMainActivity;
import com.hiha.quanlythuvien.reader.ReaderMainActivity;
import com.hiha.quanlythuvien.utils.SessionManager;

public class SplashActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);


        Window window = getWindow();

        // ✅ Set status bar color trực tiếp - KHÔNG dùng XML
        window.setStatusBarColor(getResources().getColor(R.color.green_primary_dark));

        // ✅ Icon trắng (API 23+)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            window.getDecorView().setSystemUiVisibility(0);
        }



        if (getSupportActionBar() != null) {
            getSupportActionBar().hide();
        }

        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            SessionManager session = new SessionManager(this);
            if (session.isLoggedIn()) {
                navigateByRole(session.getUserRole());
            } else {
                startActivity(new Intent(this, LoginActivity.class));
            }
            finish();
        }, 500);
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
