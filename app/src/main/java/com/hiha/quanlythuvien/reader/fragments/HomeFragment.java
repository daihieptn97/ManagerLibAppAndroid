package com.hiha.quanlythuvien.reader.fragments;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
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
import com.hiha.quanlythuvien.utils.SessionManager;

import java.util.List;

public class HomeFragment extends Fragment {
    private AppDatabase db;
    private SessionManager session;
    private BookAdapter adapter;
    private TextView tvBorrowingCount;
    private TextView tvPendingCount;
    private TextView tvHistoryCount;
    private RecyclerView rvBooks;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_reader_home, container, false);

        db = AppDatabase.getInstance(requireContext());
        session = new SessionManager(requireContext());

        TextView tvGreeting = view.findViewById(R.id.tvGreeting);
        TextView tvUserName = view.findViewById(R.id.tvUserName);
        tvBorrowingCount = view.findViewById(R.id.tvBorrowingCount);
        tvPendingCount = view.findViewById(R.id.tvPendingCount);
        tvHistoryCount = view.findViewById(R.id.tvHistoryCount);
        rvBooks = view.findViewById(R.id.rvBooks);
        TextInputEditText etSearch = view.findViewById(R.id.etSearch);

        tvGreeting.setText("Xin chào,");
        tvUserName.setText(session.getUserName());

        adapter = new BookAdapter(book -> {
            Intent intent = new Intent(requireContext(), BookDetailActivity.class);
            intent.putExtra(Constants.EXTRA_BOOK_ID, book.getBookId());
            startActivity(intent);
        });
        rvBooks.setLayoutManager(new LinearLayoutManager(requireContext()));
        rvBooks.setAdapter(adapter);

        etSearch.setOnEditorActionListener((v, actionId, event) -> {
            String query = etSearch.getText() != null ? etSearch.getText().toString().trim() : "";
            if (!query.isEmpty()) {
                SearchBooksFragment searchFragment = new SearchBooksFragment();
                Bundle args = new Bundle();
                args.putString("query", query);
                searchFragment.setArguments(args);
                requireActivity().getSupportFragmentManager().beginTransaction()
                        .replace(R.id.fragmentContainer, searchFragment)
                        .commit();
            }
            return true;
        });

        // Load stats and books
        loadData();

        return view;
    }

    @Override
    public void onResume() {
        super.onResume();
        // Refresh data mỗi khi Fragment được hiển thị lại
        loadData();
    }

    private void loadData() {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            int userId = session.getUserId();
            int borrowing = db.borrowRecordDao().countActiveBorrowsByUser(userId);
            List<Book> books = db.bookDao().getAvailableBooks();

            List<com.hiha.quanlythuvien.entity.BorrowRecord> pending =
                    db.borrowRecordDao().getByUserAndStatus(userId, Constants.BORROW_PENDING);
            List<com.hiha.quanlythuvien.entity.BorrowRecord> returned =
                    db.borrowRecordDao().getByUserAndStatus(userId, Constants.BORROW_RETURNED);

            requireActivity().runOnUiThread(() -> {
                tvBorrowingCount.setText(String.valueOf(borrowing));
                tvPendingCount.setText(String.valueOf(pending.size()));
                tvHistoryCount.setText(String.valueOf(returned.size()));
                adapter.setBooks(books);
            });
        });
    }
}