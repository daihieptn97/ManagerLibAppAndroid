package com.hiha.quanlythuvien.librarian;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.hiha.quanlythuvien.R;
import com.hiha.quanlythuvien.librarian.fragments.ApproveBorrowFragment;
import com.hiha.quanlythuvien.librarian.fragments.LibrarianDashboardFragment;
import com.hiha.quanlythuvien.librarian.fragments.ManageBooksFragment;
import com.hiha.quanlythuvien.librarian.fragments.StatisticsFragment;
import com.hiha.quanlythuvien.reader.fragments.AccountFragment;

public class LibrarianMainActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_librarian_main);

        if (getSupportActionBar() != null) {
            getSupportActionBar().hide();
        }


        BottomNavigationView bottomNav = findViewById(R.id.bottomNav);
        if (savedInstanceState == null) {
            loadFragment(new LibrarianDashboardFragment());
        }

        bottomNav.setOnItemSelectedListener(item -> {
            Fragment fragment = null;
            int id = item.getItemId();
            if (id == R.id.nav_dashboard) {
                fragment = new LibrarianDashboardFragment();
            } else if (id == R.id.nav_manage_books) {
                fragment = new ManageBooksFragment();
            } else if (id == R.id.nav_approve) {
                fragment = new ApproveBorrowFragment();
            } else if (id == R.id.nav_statistics) {
                fragment = new StatisticsFragment();
            } else if (id == R.id.nav_account) {
                fragment = new AccountFragment();
            }
            if (fragment != null) {
                loadFragment(fragment);
                return true;
            }
            return false;
        });
    }

    private void loadFragment(Fragment fragment) {
        getSupportFragmentManager().beginTransaction()
                .replace(R.id.fragmentContainer, fragment)
                .commit();
    }
}
