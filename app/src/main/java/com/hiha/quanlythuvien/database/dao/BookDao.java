package com.hiha.quanlythuvien.database.dao;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import com.hiha.quanlythuvien.entity.Book;

import java.util.List;

@Dao
public interface BookDao {
    @Insert
    long insert(Book book);

    @Update
    void update(Book book);

    @Delete
    void delete(Book book);

    @Query("SELECT * FROM books WHERE book_id = :bookId")
    Book findById(int bookId);

    @Query("SELECT * FROM books WHERE isbn = :isbn LIMIT 1")
    Book findByIsbn(String isbn);

    @Query("SELECT * FROM books ORDER BY title ASC")
    List<Book> getAll();

    @Query("SELECT * FROM books WHERE title LIKE '%' || :query || '%' OR author LIKE '%' || :query || '%' OR isbn LIKE '%' || :query || '%' OR category LIKE '%' || :query || '%' ORDER BY title ASC")
    List<Book> search(String query);

    @Query("SELECT * FROM books WHERE category = :category ORDER BY title ASC")
    List<Book> getByCategory(String category);

    @Query("SELECT DISTINCT category FROM books ORDER BY category ASC")
    List<String> getAllCategories();

    @Query("SELECT COUNT(*) FROM books")
    int count();

    @Query("SELECT SUM(quantity) FROM books")
    int totalQuantity();

    @Query("SELECT SUM(available) FROM books")
    int totalAvailable();

    @Query("SELECT * FROM books WHERE available > 0 ORDER BY title ASC")
    List<Book> getAvailableBooks();

    @Query("UPDATE books SET available = available - 1, updated_at = :updatedAt WHERE book_id = :bookId AND available > 0")
    void decreaseAvailable(int bookId, long updatedAt);

    default void decreaseAvailable(int bookId) {
        decreaseAvailable(bookId, System.currentTimeMillis());
    }

    @Query("UPDATE books SET available = available + 1, updated_at = :updatedAt WHERE book_id = :bookId")
    void increaseAvailable(int bookId, long updatedAt);

    default void increaseAvailable(int bookId) {
        increaseAvailable(bookId, System.currentTimeMillis());
    }
}
