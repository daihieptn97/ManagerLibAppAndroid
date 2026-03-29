package com.hiha.quanlythuvien.reader.fragments;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.textfield.TextInputEditText;
import com.hiha.quanlythuvien.R;
import com.hiha.quanlythuvien.adapter.BookAdapter;
import com.hiha.quanlythuvien.database.AppDatabase;
import com.hiha.quanlythuvien.entity.Book;
import com.hiha.quanlythuvien.reader.BookDetailActivity;
import com.hiha.quanlythuvien.utils.Constants;

import java.util.List;

public class SearchBooksFragment extends Fragment {
    private AppDatabase db;
    private BookAdapter adapter;
    private TextView tvResultCount, tvEmpty;
    private String currentCategory = null;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_search_books, container, false);

        db = AppDatabase.getInstance(requireContext());

        TextInputEditText etSearch = view.findViewById(R.id.etSearch);
        RecyclerView rvBooks = view.findViewById(R.id.rvBooks);
        tvResultCount = view.findViewById(R.id.tvResultCount);
        tvEmpty = view.findViewById(R.id.tvEmpty);
        TextView chipAll = view.findViewById(R.id.chipAll);
        LinearLayout categoryChips = view.findViewById(R.id.categoryChips);

        adapter = new BookAdapter(book -> {
            Intent intent = new Intent(requireContext(), BookDetailActivity.class);
            intent.putExtra(Constants.EXTRA_BOOK_ID, book.getBookId());
            startActivity(intent);
        });
        rvBooks.setLayoutManager(new LinearLayoutManager(requireContext()));
        rvBooks.setAdapter(adapter);

        // Load categories
        AppDatabase.databaseWriteExecutor.execute(() -> {
            List<String> categories = db.bookDao().getAllCategories();
            requireActivity().runOnUiThread(() -> {
                for (String cat : categories) {
                    TextView chip = new TextView(requireContext());
                    chip.setText(cat);
                    chip.setBackground(requireContext().getDrawable(R.drawable.bg_status_chip));
                    chip.setTextColor(requireContext().getColor(R.color.text_secondary));
                    chip.setTextSize(13);
                    LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                            LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
                    params.setMargins(8, 0, 8, 0);
                    chip.setLayoutParams(params);
                    int paddingH = (int)(12 * requireContext().getResources().getDisplayMetrics().density);
                    int paddingV = (int)(6 * requireContext().getResources().getDisplayMetrics().density);
                    chip.setPadding(paddingH, paddingV, paddingH, paddingV);
                    chip.setOnClickListener(v -> {
                        currentCategory = cat;
                        performSearch(etSearch.getText() != null ? etSearch.getText().toString() : "");
                    });
                    categoryChips.addView(chip);
                }
            });
        });

        chipAll.setOnClickListener(v -> {
            currentCategory = null;
            performSearch(etSearch.getText() != null ? etSearch.getText().toString() : "");
        });

        // Handle query from arguments (from home search)
        if (getArguments() != null) {
            String query = getArguments().getString("query", "");
            etSearch.setText(query);
            performSearch(query);
        } else {
            performSearch("");
        }

        etSearch.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                performSearch(s.toString());
            }
            @Override public void afterTextChanged(Editable s) {}
        });

        return view;
    }

    private void performSearch(String query) {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            List<Book> books;
            if (currentCategory != null && !currentCategory.isEmpty()) {
                books = db.bookDao().getByCategory(currentCategory);
                if (!query.isEmpty()) {
                    books.removeIf(b -> !b.getTitle().toLowerCase().contains(query.toLowerCase())
                            && !b.getAuthor().toLowerCase().contains(query.toLowerCase()));
                }
            } else if (query.isEmpty()) {
                books = db.bookDao().getAll();
            } else {
                books = db.bookDao().search(query);
            }
            List<Book> finalBooks = books;
            requireActivity().runOnUiThread(() -> {
                adapter.setBooks(finalBooks);
                tvResultCount.setText("Tìm thấy " + finalBooks.size() + " sách");
                if (finalBooks.isEmpty()) {
                    tvEmpty.setVisibility(View.VISIBLE);
                } else {
                    tvEmpty.setVisibility(View.GONE);
                }
            });
        });
    }
}
