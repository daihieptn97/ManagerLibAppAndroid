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


                    bookDao.insert(new Book("9780061240", "Đắc Nhân Tâm", "Dale Carnegie",
                            1936, "Kỹ năng", "Nghệ thuật giao tiếp và ứng xử.", 5));
                    bookDao.insert(new Book("9780061241", "Nhà Giả Kim", "Paulo Coelho",
                            1988, "Văn học", "Hành trình theo đuổi ước mơ.", 4));
                    bookDao.insert(new Book("9780061242", "Tuổi Trẻ Đáng Giá Bao Nhiêu", "Rosie Nguyễn",
                            2016, "Kỹ năng", "Sống hết mình khi còn trẻ.", 6));
                    bookDao.insert(new Book("9780061243", "Clean Code", "Robert C. Martin",
                            2008, "Khoa học máy tính", "Viết code sạch và dễ bảo trì.", 3));
                    bookDao.insert(new Book("9780061244", "Design Patterns", "Erich Gamma",
                            1994, "Khoa học máy tính", "Các mẫu thiết kế phần mềm.", 2));
                    bookDao.insert(new Book("9780061245", "Atomic Habits", "James Clear",
                            2018, "Kỹ năng", "Xây dựng thói quen tốt.", 5));
                    bookDao.insert(new Book("9780061246", "Thinking Fast and Slow", "Daniel Kahneman",
                            2011, "Tâm lý học", "Hai hệ thống tư duy của con người.", 4));
                    bookDao.insert(new Book("9780061247", "Start With Why", "Simon Sinek",
                            2009, "Kinh doanh", "Lãnh đạo bắt đầu từ lý do.", 3));
                    bookDao.insert(new Book("9780061248", "The Lean Startup", "Eric Ries",
                            2011, "Kinh doanh", "Khởi nghiệp tinh gọn.", 4));
                    bookDao.insert(new Book("9780061249", "Zero to One", "Peter Thiel",
                            2014, "Kinh doanh", "Tạo ra giá trị mới.", 3));

                    bookDao.insert(new Book("9780061250", "Deep Work", "Cal Newport",
                            2016, "Kỹ năng", "Tập trung sâu để thành công.", 5));
                    bookDao.insert(new Book("9780061251", "Rich Dad Poor Dad", "Robert Kiyosaki",
                            1997, "Tài chính", "Tư duy làm giàu.", 6));
                    bookDao.insert(new Book("9780061252", "The Psychology of Money", "Morgan Housel",
                            2020, "Tài chính", "Tâm lý trong quản lý tiền.", 4));
                    bookDao.insert(new Book("9780061253", "The Alchemist VN", "Paulo Coelho",
                            1988, "Văn học", "Phiên bản tiếng Việt.", 2));
                    bookDao.insert(new Book("9780061254", "Sherlock Holmes", "Arthur Conan Doyle",
                            1892, "Trinh thám", "Thám tử nổi tiếng.", 5));
                    bookDao.insert(new Book("9780061255", "Harry Potter 1", "J.K. Rowling",
                            1997, "Fantasy", "Phù thủy học đường.", 6));
                    bookDao.insert(new Book("9780061256", "Harry Potter 2", "J.K. Rowling",
                            1998, "Fantasy", "Phòng chứa bí mật.", 5));
                    bookDao.insert(new Book("9780061257", "The Hobbit", "J.R.R. Tolkien",
                            1937, "Fantasy", "Hành trình của Bilbo.", 4));
                    bookDao.insert(new Book("9780061258", "Lord of the Rings", "J.R.R. Tolkien",
                            1954, "Fantasy", "Cuộc chiến nhẫn.", 3));
                    bookDao.insert(new Book("9780061259", "C Programming", "Dennis Ritchie",
                            1978, "Khoa học máy tính", "Ngôn ngữ C cơ bản.", 2));

                    bookDao.insert(new Book("9780061260", "Python Crash Course", "Eric Matthes",
                            2015, "Khoa học máy tính", "Học Python nhanh.", 5));
                    bookDao.insert(new Book("9780061261", "JavaScript Basics", "John Doe",
                            2021, "Khoa học máy tính", "JS cho người mới.", 6));
                    bookDao.insert(new Book("9780061262", "React Native Guide", "Jane Smith",
                            2022, "Khoa học máy tính", "Phát triển mobile cross-platform.", 4));
                    bookDao.insert(new Book("9780061263", "Android Development", "Google Dev",
                            2020, "Khoa học máy tính", "Lập trình Android.", 3));
                    bookDao.insert(new Book("9780061264", "iOS Development", "Apple Inc.",
                            2021, "Khoa học máy tính", "Lập trình iOS.", 2));
                    bookDao.insert(new Book("9780061265", "Machine Learning", "Andrew Ng",
                            2018, "AI", "Học máy cơ bản.", 4));
                    bookDao.insert(new Book("9780061266", "Deep Learning", "Ian Goodfellow",
                            2016, "AI", "Deep learning nền tảng.", 3));
                    bookDao.insert(new Book("9780061267", "Artificial Intelligence", "Stuart Russell",
                            2010, "AI", "Trí tuệ nhân tạo.", 2));
                    bookDao.insert(new Book("9780061268", "Blockchain Basics", "Daniel Drescher",
                            2017, "Công nghệ", "Hiểu về blockchain.", 5));
                    bookDao.insert(new Book("9780061269", "Cyber Security", "Kevin Mitnick",
                            2019, "Công nghệ", "Bảo mật hệ thống.", 4));

                    bookDao.insert(new Book("9780061270", "Marketing 4.0", "Philip Kotler",
                            2016, "Marketing", "Marketing thời đại số.", 3));
                    bookDao.insert(new Book("9780061271", "Contagious", "Jonah Berger",
                            2013, "Marketing", "Vì sao ý tưởng lan truyền.", 4));
                    bookDao.insert(new Book("9780061272", "Blue Ocean Strategy", "W. Chan Kim",
                            2005, "Kinh doanh", "Chiến lược đại dương xanh.", 5));
                    bookDao.insert(new Book("9780061273", "Good to Great", "Jim Collins",
                            2001, "Kinh doanh", "Từ tốt đến vĩ đại.", 3));
                    bookDao.insert(new Book("9780061274", "The 7 Habits", "Stephen Covey",
                            1989, "Kỹ năng", "7 thói quen thành công.", 6));
                    bookDao.insert(new Book("9780061275", "Mindset", "Carol Dweck",
                            2006, "Tâm lý", "Tư duy phát triển.", 4));
                    bookDao.insert(new Book("9780061276", "Grit", "Angela Duckworth",
                            2016, "Kỹ năng", "Sức mạnh của kiên trì.", 5));
                    bookDao.insert(new Book("9780061277", "Ikigai", "Héctor García",
                            2016, "Kỹ năng", "Lý do để sống.", 3));
                    bookDao.insert(new Book("9780061278", "Flow", "Mihaly Csikszentmihalyi",
                            1990, "Tâm lý", "Trạng thái tập trung.", 2));
                    bookDao.insert(new Book("9780061279", "The Power of Habit", "Charles Duhigg",
                            2012, "Kỹ năng", "Sức mạnh thói quen.", 4));
                }
            });
        }
    };
}
