package com.hiha.quanlythuvien.librarian.fragments;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.TextView;

import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.hiha.quanlythuvien.R;
import com.hiha.quanlythuvien.adapter.BookAdapter;
import com.hiha.quanlythuvien.database.AppDatabase;
import com.hiha.quanlythuvien.entity.Book;
import com.hiha.quanlythuvien.librarian.AddEditBookActivity;
import com.hiha.quanlythuvien.utils.Constants;

import java.util.List;

public class ManageBooksFragment extends Fragment {
    private AppDatabase db;
    private BookAdapter adapter;
    private EditText etSearch;
    private TextView tvResultCount;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_manage_books, container, false);

        db = AppDatabase.getInstance(requireContext());
        etSearch = view.findViewById(R.id.etSearchBooks);
        tvResultCount = view.findViewById(R.id.tvResultCount);
        RecyclerView rvBooks = view.findViewById(R.id.rvBooks);
        FloatingActionButton fabAddBook = view.findViewById(R.id.fabAddBook);

        adapter = new BookAdapter(new BookAdapter.OnBookClickListener() {
            @Override
            public void onBookClick(Book book) {
                Intent intent = new Intent(requireContext(), AddEditBookActivity.class);
                intent.putExtra(Constants.EXTRA_BOOK_ID, book.getBookId());
                startActivity(intent);
            }
        });
        rvBooks.setLayoutManager(new LinearLayoutManager(requireContext()));
        rvBooks.setAdapter(adapter);

        etSearch.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                loadBooks(s.toString().trim());
            }
            @Override public void afterTextChanged(Editable s) {}
        });

        fabAddBook.setOnClickListener(v -> {
            Intent intent = new Intent(requireContext(), AddEditBookActivity.class);
            startActivity(intent);
        });

        return view;
    }

    @Override
    public void onResume() {
        super.onResume();
        loadBooks(etSearch != null ? etSearch.getText().toString().trim() : "");
    }

    private void loadBooks(String query) {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            List<Book> books;
            if (query.isEmpty()) {
                books = db.bookDao().getAll();
            } else {
                books = db.bookDao().search(query);
            }
            if (getActivity() != null) {
                requireActivity().runOnUiThread(() -> {
                    adapter.setBooks(books);
                    tvResultCount.setText(books.size() + " sách");
                });
            }
        });
    }
}
