package com.hiha.quanlythuvien;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;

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

        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            SessionManager session = new SessionManager(this);
            if (session.isLoggedIn()) {
                navigateByRole(session.getUserRole());
            } else {
                startActivity(new Intent(this, LoginActivity.class));
            }
            finish();
        }, 2000);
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
