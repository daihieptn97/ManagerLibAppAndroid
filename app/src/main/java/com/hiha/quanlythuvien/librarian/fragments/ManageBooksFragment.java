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

    // Cập nhật lại các ID trong onCreateView
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_manage_books, container, false);

        db = AppDatabase.getInstance(requireContext());
        // Sử dụng ID mới từ XML đã sửa
        etSearch = view.findViewById(R.id.etSearch);
        tvResultCount = view.findViewById(R.id.tvResultCount);
        RecyclerView rvBooks = view.findViewById(R.id.rvBooks);
        FloatingActionButton fabAddBook = view.findViewById(R.id.fabAddBook);

        // Setup Adapter
        adapter = new BookAdapter(book -> {
            Intent intent = new Intent(requireContext(), AddEditBookActivity.class);
            intent.putExtra(Constants.EXTRA_BOOK_ID, book.getBookId());
            startActivity(intent);
        });

        rvBooks.setLayoutManager(new LinearLayoutManager(requireContext()));
        rvBooks.setAdapter(adapter);

        // Lắng nghe sự kiện search
        etSearch.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                // Thực hiện search ngay khi gõ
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
            // Tối ưu: Nếu query quá ngắn thì load hết, nếu >= 1 ký tự mới search
            if (query.isEmpty()) {
                books = db.bookDao().getAll();
            } else {
                // Đảm bảo trong BookDao của bạn, câu lệnh LIKE đã được bao bọc bởi % %
                // Ví dụ: @Query("SELECT * FROM books WHERE title LIKE '%' || :query || '%'")
                books = db.bookDao().search(query);
            }

            if (isAdded() && getActivity() != null) { // Kiểm tra fragment còn tồn tại không
                requireActivity().runOnUiThread(() -> {
                    adapter.setBooks(books);
                    tvResultCount.setText(String.format("Tìm thấy: %d sách", books.size()));
                });
            }
        });
    }
}
