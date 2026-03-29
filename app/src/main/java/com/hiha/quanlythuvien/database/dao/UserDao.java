package com.hiha.quanlythuvien.database.dao;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import com.hiha.quanlythuvien.entity.User;

import java.util.List;

@Dao
public interface UserDao {
    @Insert
    long insert(User user);

    @Update
    void update(User user);

    @Delete
    void delete(User user);

    @Query("SELECT * FROM users WHERE email = :email AND password = :password LIMIT 1")
    User login(String email, String password);

    @Query("SELECT * FROM users WHERE email = :email LIMIT 1")
    User findByEmail(String email);

    @Query("SELECT * FROM users WHERE user_id = :userId")
    User findById(int userId);

    @Query("SELECT * FROM users ORDER BY created_at DESC")
    List<User> getAll();

    @Query("SELECT * FROM users WHERE role = :role ORDER BY created_at DESC")
    List<User> getByRole(String role);

    @Query("SELECT * FROM users WHERE full_name LIKE '%' || :query || '%' OR email LIKE '%' || :query || '%' ORDER BY full_name")
    List<User> search(String query);

    @Query("SELECT COUNT(*) FROM users")
    int count();

    @Query("SELECT COUNT(*) FROM users WHERE role = :role")
    int countByRole(String role);

    @Query("UPDATE users SET status = :status, updated_at = :updatedAt WHERE user_id = :userId")
    void updateStatus(int userId, String status, long updatedAt);

    default void updateStatus(int userId, String status) {
        updateStatus(userId, status, System.currentTimeMillis());
    }

    @Query("UPDATE users SET role = :role, updated_at = :updatedAt WHERE user_id = :userId")
    void updateRole(int userId, String role, long updatedAt);

    default void updateRole(int userId, String role) {
        updateRole(userId, role, System.currentTimeMillis());
    }
}
