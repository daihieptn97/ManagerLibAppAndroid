package com.hiha.quanlythuvien.admin;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.hiha.quanlythuvien.R;
import com.hiha.quanlythuvien.admin.fragments.AdminDashboardFragment;
import com.hiha.quanlythuvien.admin.fragments.LogsFragment;
import com.hiha.quanlythuvien.admin.fragments.ReaderManagementFragment;
import com.hiha.quanlythuvien.admin.fragments.SystemSettingsFragment;
import com.hiha.quanlythuvien.admin.fragments.UserManagementFragment;
import com.hiha.quanlythuvien.reader.fragments.AccountFragment;

public class AdminMainActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_main);

        if (getSupportActionBar() != null) {
            getSupportActionBar().hide();
        }


        BottomNavigationView bottomNav = findViewById(R.id.bottomNav);
        loadFragment(new AdminDashboardFragment());

        bottomNav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_dashboard) {
                loadFragment(new AdminDashboardFragment());
            } else if (id == R.id.nav_users) {
                loadFragment(new UserManagementFragment());
            }
//            else if (id == R.id.nav_readers) {
//                loadFragment(new ReaderManagementFragment());
//            }
            else if (id == R.id.nav_settings) {
                loadFragment(new SystemSettingsFragment());
            }
//            else if (id == R.id.nav_logs) {
//                loadFragment(new AccountFragment());
//            }
            else if (id == R.id.nav_account) {
                loadFragment(new AccountFragment());
            }

            return true;
        });
    }

    private void loadFragment(Fragment fragment) {
        getSupportFragmentManager().beginTransaction()
                .replace(R.id.fragmentContainer, fragment)
                .commit();
    }
}
