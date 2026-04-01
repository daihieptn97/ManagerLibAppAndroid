package com.hiha.quanlythuvien.reader;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.hiha.quanlythuvien.R;
import com.hiha.quanlythuvien.database.AppDatabase;
import com.hiha.quanlythuvien.entity.Book;
import com.hiha.quanlythuvien.utils.Constants;
import com.hiha.quanlythuvien.utils.DateUtils;
import com.hiha.quanlythuvien.utils.SessionManager;

public class BookDetailActivity extends AppCompatActivity {
    private AppDatabase db;
    private SessionManager session;
    private Book currentBook;

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }



    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_book_detail);


        if (getSupportActionBar() != null) {

            getSupportActionBar().setDisplayHomeAsUpEnabled(true); // Hiển thị nút Back mặc định

        }
        db = AppDatabase.getInstance(this);
        session = new SessionManager(this);

        TextView tvTitle = findViewById(R.id.tvTitle);
        TextView tvAuthor = findViewById(R.id.tvAuthor);
        TextView tvCategory = findViewById(R.id.tvCategory);
        TextView tvAvailableDetail = findViewById(R.id.tvAvailableDetail);
        TextView tvIsbn = findViewById(R.id.tvIsbn);
        TextView tvYear = findViewById(R.id.tvYear);
        TextView tvQuantity = findViewById(R.id.tvQuantity);
        TextView tvDescription = findViewById(R.id.tvDescription);
        Button btnBorrow = findViewById(R.id.btnBorrow);


        int bookId = getIntent().getIntExtra(Constants.EXTRA_BOOK_ID, -1);
        if (bookId == -1) {
            finish();
            return;
        }

        AppDatabase.databaseWriteExecutor.execute(() -> {
            currentBook = db.bookDao().findById(bookId);
            if (currentBook == null) {
                finish();
                return;
            }
            runOnUiThread(() -> {
                tvTitle.setText(currentBook.getTitle());
                tvAuthor.setText(currentBook.getAuthor());
                tvCategory.setText(currentBook.getCategory() != null ? currentBook.getCategory() : "");
                tvIsbn.setText(currentBook.getIsbn() != null ? currentBook.getIsbn() : "---");
                tvYear.setText(currentBook.getYear() > 0 ? String.valueOf(currentBook.getYear()) : "---");
                tvQuantity.setText(String.valueOf(currentBook.getQuantity()));
                tvDescription.setText(currentBook.getDescription() != null && !currentBook.getDescription().isEmpty()
                        ? currentBook.getDescription() : "Chưa có mô tả");

                if (currentBook.getAvailable() > 0) {
                    tvAvailableDetail.setText("Còn " + currentBook.getAvailable() + " quyển");
                    tvAvailableDetail.setTextColor(getColor(R.color.green_primary));
                    btnBorrow.setEnabled(true);
                } else {
                    tvAvailableDetail.setText("Hết sách");
                    tvAvailableDetail.setTextColor(getColor(R.color.red_error));
                    btnBorrow.setEnabled(false);
                    btnBorrow.setText("Hết Sách");
                }
            });
        });

        btnBorrow.setOnClickListener(v -> {
            if (currentBook == null) return;
            android.content.Intent intent = new android.content.Intent(this, BorrowRequestActivity.class);
            intent.putExtra(Constants.EXTRA_BOOK_ID, currentBook.getBookId());
            startActivity(intent);
        });
    }
}
