package com.hiha.quanlythuvien.reader;

import android.content.Intent;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.hiha.quanlythuvien.R;
import com.hiha.quanlythuvien.reader.fragments.AccountFragment;
import com.hiha.quanlythuvien.reader.fragments.BorrowHistoryFragment;
import com.hiha.quanlythuvien.reader.fragments.HomeFragment;
import com.hiha.quanlythuvien.reader.fragments.SearchBooksFragment;

public class ReaderMainActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_reader_main);
        if (getSupportActionBar() != null) {
            getSupportActionBar().hide();
        }

        BottomNavigationView bottomNav = findViewById(R.id.bottomNav);
        if (savedInstanceState == null) {
            loadFragment(new HomeFragment());
        }

        bottomNav.setOnItemSelectedListener(item -> {
            Fragment fragment = null;
            int id = item.getItemId();
            if (id == R.id.nav_home) {
                fragment = new HomeFragment();
            } else if (id == R.id.nav_search) {
                fragment = new SearchBooksFragment();
            } else if (id == R.id.nav_borrows) {
                fragment = new BorrowHistoryFragment();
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
