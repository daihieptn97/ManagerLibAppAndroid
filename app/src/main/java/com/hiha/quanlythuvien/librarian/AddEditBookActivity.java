package com.hiha.quanlythuvien.librarian;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.hiha.quanlythuvien.R;
import com.hiha.quanlythuvien.database.AppDatabase;
import com.hiha.quanlythuvien.entity.Book;
import com.hiha.quanlythuvien.entity.Log;
import com.hiha.quanlythuvien.utils.Constants;
import com.hiha.quanlythuvien.utils.SessionManager;

public class AddEditBookActivity extends AppCompatActivity {
    private AppDatabase db;
    private SessionManager session;
    private Book existingBook;
    private boolean isEditMode = false;

    private EditText etTitle, etAuthor, etIsbn, etYear, etQuantity, etDescription, etCategory;

    private Button btnSave, btnDelete;

    private static final String[] CATEGORIES = {
            "Văn học", "Khoa học", "Lịch sử", "Công nghệ", "Kinh tế",
            "Tâm lý", "Thiếu nhi", "Ngoại ngữ", "Triết học", "Khác"
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_edit_book);

        db = AppDatabase.getInstance(this);
        session = new SessionManager(this);

//        Toolbar toolbar = findViewById(R.id.toolbar);
//        setSupportActionBar(toolbar);


        if (getSupportActionBar() != null) getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        etTitle = findViewById(R.id.etTitle);
        etAuthor = findViewById(R.id.etAuthor);
        etIsbn = findViewById(R.id.etIsbn);
        etYear = findViewById(R.id.etYear);
        etQuantity = findViewById(R.id.etQuantity);
        etDescription = findViewById(R.id.etDescription);

        btnSave = findViewById(R.id.btnSave);
        btnDelete = findViewById(R.id.btnDelete);

        etCategory = findViewById(R.id.etCategory);


        int bookId = getIntent().getIntExtra(Constants.EXTRA_BOOK_ID, -1);
        if (bookId != -1) {
            isEditMode = true;
            if (getSupportActionBar() != null) getSupportActionBar().setTitle("Sửa thông tin sách");
            btnDelete.setVisibility(View.VISIBLE);
            loadBook(bookId);
        } else {
            if (getSupportActionBar() != null) getSupportActionBar().setTitle("Thêm sách mới");
            btnDelete.setVisibility(View.GONE);
        }

        btnSave.setOnClickListener(v -> saveBook());
        btnDelete.setOnClickListener(v -> confirmDelete());
    }

    private void loadBook(int bookId) {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            existingBook = db.bookDao().findById(bookId);
            if (existingBook == null) return;
            runOnUiThread(() -> {
                etTitle.setText(existingBook.getTitle());
                etAuthor.setText(existingBook.getAuthor());
                etIsbn.setText(existingBook.getIsbn());
                etYear.setText(existingBook.getYear() + "");
                etQuantity.setText(String.valueOf(existingBook.getQuantity()));
                etDescription.setText(existingBook.getDescription());
                etCategory.setText(existingBook.getCategory());
//                for (int i = 0; i < CATEGORIES.length; i++) {
//                    if (CATEGORIES[i].equals(existingBook.getCategory())) {
//                        etCategory.setSelection(i);
//                        break;
//                    }
//                }
            });
        });
    }

    private void saveBook() {
        String title = etTitle.getText().toString().trim();
        String author = etAuthor.getText().toString().trim();
        String isbn = etIsbn.getText().toString().trim();
        String year = etYear.getText().toString().trim();
        String quantityStr = etQuantity.getText().toString().trim();
        String description = etDescription.getText().toString().trim();

        if (TextUtils.isEmpty(title)) {
            etTitle.setError("Tên sách không được để trống");
            return;
        }
        if (TextUtils.isEmpty(author)) {
            etAuthor.setError("Tác giả không được để trống");
            return;
        }
        if (TextUtils.isEmpty(quantityStr)) {
            etQuantity.setError("Số lượng không được để trống");
            return;
        }
        int quantity;
        try {
            quantity = Integer.parseInt(quantityStr);
            if (quantity < 0) {
                etQuantity.setError("Số lượng không hợp lệ");
                return;
            }
        } catch (NumberFormatException e) {
            etQuantity.setError("Số lượng không hợp lệ");
            return;
        }

        AppDatabase.databaseWriteExecutor.execute(() -> {
            long now = System.currentTimeMillis();
            if (isEditMode && existingBook != null) {
                int oldQuantity = existingBook.getQuantity();
                int oldAvailable = existingBook.getAvailable();
                int newAvailable = Math.max(0, oldAvailable + (quantity - oldQuantity));

                existingBook.setTitle(title);
                existingBook.setAuthor(author);
                existingBook.setIsbn(isbn);
                existingBook.setYear(Integer.parseInt(year));
                existingBook.setQuantity(quantity);
                existingBook.setAvailable(newAvailable);
                existingBook.setCategory(etCategory.getText().toString());
                existingBook.setDescription(description);
                existingBook.setUpdatedAt(now);
                db.bookDao().update(existingBook);

                Log log = new Log();
                log.setUserId(session.getUserId());
                log.setAction("EDIT_BOOK");
                log.setDescription("Sửa sách: " + title + " (id=" + existingBook.getBookId() + ")");
                log.setCreatedAt(now);
                db.logDao().insert(log);

                runOnUiThread(() -> {
                    Toast.makeText(this, "Đã cập nhật sách", Toast.LENGTH_SHORT).show();
                    finish();
                });
            } else {
                Book book = new Book();
                book.setTitle(title);
                book.setAuthor(author);
                book.setIsbn(isbn);
                book.setYear(Integer.parseInt(year));
                book.setQuantity(quantity);
                book.setAvailable(quantity);
                book.setCategory(etCategory.getText().toString());
                book.setDescription(description);
                book.setCreatedAt(now);
                book.setUpdatedAt(now);
                long res = db.bookDao().insert(book);
                android.util.Log.d("DEBUG123", "saveBook: " + res + "/" + book.getTitle());

//                Log log = new Log();
//                log.setUserId(session.getUserId());
//                log.setAction("ADD_BOOK");
//                log.setDescription("Thêm sách mới: " + title);
//                log.setCreatedAt(now);
//                db.logDao().insert(log);

                if (res > 0) {
                    runOnUiThread(() -> {
                        Toast.makeText(this, "Đã thêm sách thành công", Toast.LENGTH_SHORT).show();
                        finish();
                    });
                } else {
                    Toast.makeText(this, "Thêm sách thất bại", Toast.LENGTH_SHORT).show();
                }
            }
        });
    }

    private void confirmDelete() {
        new AlertDialog.Builder(this)
                .setTitle("Xoá sách")
                .setMessage("Bạn có chắc muốn xoá sách này không?")
                .setPositiveButton("Xoá", (d, w) -> deleteBook())
                .setNegativeButton("Huỷ", null)
                .show();
    }

    private void deleteBook() {
        if (existingBook == null) return;
        AppDatabase.databaseWriteExecutor.execute(() -> {
            db.bookDao().delete(existingBook);

            Log log = new Log();
            log.setUserId(session.getUserId());
            log.setAction("DELETE_BOOK");
            log.setDescription("Xoá sách: " + existingBook.getTitle() + " (id=" + existingBook.getBookId() + ")");
            log.setCreatedAt(System.currentTimeMillis());
            db.logDao().insert(log);

            runOnUiThread(() -> {
                Toast.makeText(this, "Đã xoá sách", Toast.LENGTH_SHORT).show();
                finish();
            });
        });
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}
