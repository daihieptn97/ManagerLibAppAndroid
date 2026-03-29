package com.hiha.quanlythuvien.database.dao;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;

import com.hiha.quanlythuvien.entity.Log;

import java.util.List;

@Dao
public interface LogDao {
    @Insert
    long insert(Log log);

    @Query("SELECT * FROM logs ORDER BY created_at DESC")
    List<Log> getAll();

    @Query("SELECT * FROM logs WHERE user_id = :userId ORDER BY created_at DESC")
    List<Log> getByUser(int userId);

    @Query("SELECT * FROM logs WHERE action = :action ORDER BY created_at DESC")
    List<Log> getByAction(String action);

    @Query("SELECT * FROM logs WHERE created_at >= :startDate AND created_at <= :endDate ORDER BY created_at DESC")
    List<Log> getByDateRange(long startDate, long endDate);

    @Query("SELECT COUNT(*) FROM logs")
    int count();

    default int countAll() {
        return count();
    }

    @Query("DELETE FROM logs WHERE created_at < :before")
    void deleteOldLogs(long before);
}
