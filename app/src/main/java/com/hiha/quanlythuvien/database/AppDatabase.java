package com.hiha.quanlythuvien.database;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import androidx.sqlite.db.SupportSQLiteDatabase;

import com.hiha.quanlythuvien.database.dao.BookDao;
import com.hiha.quanlythuvien.database.dao.BorrowRecordDao;
import com.hiha.quanlythuvien.database.dao.LogDao;
import com.hiha.quanlythuvien.database.dao.UserDao;
import com.hiha.quanlythuvien.entity.Book;
import com.hiha.quanlythuvien.entity.BorrowRecord;
import com.hiha.quanlythuvien.entity.Log;
import com.hiha.quanlythuvien.entity.User;
import com.hiha.quanlythuvien.utils.HashUtils;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@Database(entities = {User.class, Book.class, BorrowRecord.class, Log.class}, version = 1, exportSchema = false)
public abstract class AppDatabase extends RoomDatabase {
    private static volatile AppDatabase INSTANCE;
    public static final ExecutorService databaseWriteExecutor = Executors.newFixedThreadPool(4);

    public abstract UserDao userDao();
    public abstract BookDao bookDao();
    public abstract BorrowRecordDao borrowRecordDao();
    public abstract LogDao logDao();

    public static AppDatabase getInstance(Context context) {
        if (INSTANCE == null) {
            synchronized (AppDatabase.class) {
                if (INSTANCE == null) {
                    INSTANCE = Room.databaseBuilder(context.getApplicationContext(),
                            AppDatabase.class, "library_db")
                            .addCallback(seedCallback)
                            .build();
                }
            }
        }
        return INSTANCE;
    }

    private static final RoomDatabase.Callback seedCallback = new RoomDatabase.Callback() {
        @Override
        public void onCreate(@NonNull SupportSQLiteDatabase db) {
            super.onCreate(db);
            databaseWriteExecutor.execute(() -> {
                if (INSTANCE != null) {
                    UserDao userDao = INSTANCE.userDao();
                    BookDao bookDao = INSTANCE.bookDao();

                    // Create default admin account
                    User admin = new User("admin",
                            HashUtils.sha256("a"),
                            "Quản Trị Viên", "0900000001", "ADMIN");
                    userDao.insert(admin);

                    // Create default librarian account
                    User librarian = new User("thu",
                            HashUtils.sha256("a"),
                            "Thủ Thư", "0900000002", "LIBRARIAN");

                    userDao.insert(librarian);

                    // Seed sample books
                    bookDao.insert(new Book("9780061234", "Dế Mèn Phiêu Lưu Ký", "Tô Hoài",
                            1941, "Văn học thiếu nhi", "Cuộc phiêu lưu của chú dế mèn.", 5));
                    bookDao.insert(new Book("9780061235", "Số Đỏ", "Vũ Trọng Phụng",
                            1936, "Văn học", "Tiểu thuyết trào phúng nổi tiếng.", 3));
                    bookDao.insert(new Book("9780061236", "Chiến Tranh Và Hòa Bình", "Leo Tolstoy",
                            1869, "Văn học nước ngoài", "Tác phẩm vĩ đại của Tolstoy.", 2));
                    bookDao.insert(new Book("9780061237", "Lập Trình Java Cơ Bản", "Nguyễn Văn A",
                            2020, "Khoa học máy tính", "Giáo trình học Java cho người mới.", 4));
                    bookDao.insert(new Book("9780061238", "Giải Tích 1", "Nguyễn Thị B",
                            2019, "Toán học", "Giáo trình giải tích đại học.", 6));
                    bookDao.insert(new Book("9780061239", "Lịch Sử Việt Nam", "Nhiều tác giả",
                            2018, "Lịch sử", "Lịch sử Việt Nam từ cổ đại đến hiện đại.", 3));
                }
            });
        }
    };
}
