package com.hiha.quanlythuvien.reader;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.hiha.quanlythuvien.R;
import com.hiha.quanlythuvien.database.AppDatabase;
import com.hiha.quanlythuvien.entity.Book;
import com.hiha.quanlythuvien.entity.BorrowRecord;
import com.hiha.quanlythuvien.entity.Log;
import com.hiha.quanlythuvien.utils.Constants;
import com.hiha.quanlythuvien.utils.DateUtils;
import com.hiha.quanlythuvien.utils.SessionManager;

public class BorrowRequestActivity extends AppCompatActivity {
    private AppDatabase db;
    private SessionManager session;


    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_borrow_request);


        if (getSupportActionBar() != null) {

            getSupportActionBar().setDisplayHomeAsUpEnabled(true); // Hiển thị nút Back mặc định

        }

        db = AppDatabase.getInstance(this);
        session = new SessionManager(this);


        TextView tvBookTitle = findViewById(R.id.tvBookTitle);
        TextView tvBookAuthor = findViewById(R.id.tvBookAuthor);
        TextView tvBorrowDate = findViewById(R.id.tvBorrowDate);
        TextView tvDueDate = findViewById(R.id.tvDueDate);
        TextView tvBorrowDays = findViewById(R.id.tvBorrowDays);
        Button btnConfirm = findViewById(R.id.btnConfirmBorrow);


        int bookId = getIntent().getIntExtra(Constants.EXTRA_BOOK_ID, -1);
        if (bookId == -1) {
            finish();
            return;
        }

        // Load system settings
        SharedPreferences prefs = getSharedPreferences(Constants.PREF_SYSTEM_SETTINGS, MODE_PRIVATE);
        int borrowDays = prefs.getInt(Constants.KEY_BORROW_DAYS, Constants.DEFAULT_BORROW_DAYS);

        long now = System.currentTimeMillis();
        long dueDate = DateUtils.addDays(now, borrowDays);

        tvBorrowDate.setText(DateUtils.formatDate(now));
        tvDueDate.setText(DateUtils.formatDate(dueDate));
        tvBorrowDays.setText("Thời gian mượn: " + borrowDays + " ngày");

        AppDatabase.databaseWriteExecutor.execute(() -> {
            Book book = db.bookDao().findById(bookId);
            if (book == null) {
                runOnUiThread(this::finish);
                return;
            }
            runOnUiThread(() -> {
                tvBookTitle.setText(book.getTitle());
                tvBookAuthor.setText(book.getAuthor());
            });
        });

        btnConfirm.setOnClickListener(v -> {
            AppDatabase.databaseWriteExecutor.execute(() -> {
                int userId = session.getUserId();
                // Check active borrow limit
                int activeBorrows = db.borrowRecordDao().countActiveBorrowsByUser(userId);
                SharedPreferences p = getSharedPreferences(Constants.PREF_SYSTEM_SETTINGS, MODE_PRIVATE);
                int maxBorrow = p.getInt(Constants.KEY_MAX_BORROW, Constants.MAX_BORROW_LIMIT);

                if (activeBorrows >= maxBorrow) {
                    runOnUiThread(() ->
                            Toast.makeText(this, "Bạn đã đạt giới hạn " + maxBorrow + " quyển mượn cùng lúc", Toast.LENGTH_LONG).show());
                    return;
                }

                Book book = db.bookDao().findById(bookId);
                if (book == null || book.getAvailable() <= 0) {
                    runOnUiThread(() ->
                            Toast.makeText(this, "Sách không còn khả dụng", Toast.LENGTH_SHORT).show());
                    return;
                }

                long due = DateUtils.addDays(System.currentTimeMillis(), p.getInt(Constants.KEY_BORROW_DAYS, Constants.DEFAULT_BORROW_DAYS));
                BorrowRecord record = new BorrowRecord(userId, bookId, due);
                db.borrowRecordDao().insert(record);
                db.logDao().insert(new Log(userId, "Yêu cầu mượn",
                        session.getUserName() + " yêu cầu mượn sách: " + book.getTitle()));

                runOnUiThread(() -> {
                    new AlertDialog.Builder(this)
                            .setTitle("Thành Công")
                            .setMessage("Yêu cầu mượn sách đã được gửi!\nVui lòng chờ thủ thư xác nhận.")
                            .setPositiveButton("OK", (d, w) -> finish())
                            .setCancelable(false)
                            .show();
                });
            });
        });
    }
}
