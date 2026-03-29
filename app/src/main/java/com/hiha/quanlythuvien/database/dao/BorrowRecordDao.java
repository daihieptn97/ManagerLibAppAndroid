package com.hiha.quanlythuvien.database.dao;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import com.hiha.quanlythuvien.entity.BorrowRecord;

import java.util.List;

@Dao
public interface BorrowRecordDao {
    @Insert
    long insert(BorrowRecord record);

    @Update
    void update(BorrowRecord record);

    @Query("SELECT * FROM borrow_records WHERE record_id = :recordId")
    BorrowRecord findById(int recordId);

    @Query("SELECT * FROM borrow_records WHERE user_id = :userId ORDER BY created_at DESC")
    List<BorrowRecord> getByUser(int userId);

    @Query("SELECT * FROM borrow_records WHERE user_id = :userId AND status = :status ORDER BY created_at DESC")
    List<BorrowRecord> getByUserAndStatus(int userId, String status);

    @Query("SELECT * FROM borrow_records WHERE status = :status ORDER BY created_at DESC")
    List<BorrowRecord> getByStatus(String status);

    @Query("SELECT * FROM borrow_records ORDER BY created_at DESC")
    List<BorrowRecord> getAll();

    @Query("SELECT * FROM borrow_records WHERE status IN ('PENDING', 'APPROVED') ORDER BY created_at DESC")
    List<BorrowRecord> getActiveBorrows();

    @Query("SELECT * FROM borrow_records WHERE status IN ('PENDING') ORDER BY created_at ASC")
    List<BorrowRecord> getPendingRequests();

    @Query("SELECT * FROM borrow_records WHERE status = 'APPROVED' AND due_date < :now ORDER BY due_date ASC")
    List<BorrowRecord> getOverdueRecords(long now);

    @Query("SELECT COUNT(*) FROM borrow_records WHERE status = 'PENDING'")
    int countPending();

    @Query("SELECT COUNT(*) FROM borrow_records WHERE status = 'APPROVED'")
    int countApproved();

    @Query("SELECT COUNT(*) FROM borrow_records WHERE status = 'RETURNED'")
    int countReturned();

    @Query("SELECT COUNT(*) FROM borrow_records WHERE status = :status")
    int countByStatus(String status);

    @Query("SELECT COUNT(*) FROM borrow_records WHERE user_id = :userId AND status IN ('PENDING','APPROVED')")
    int countActiveBorrowsByUser(int userId);

    @Query("UPDATE borrow_records SET status = :status, updated_at = :updatedAt WHERE record_id = :recordId")
    void updateStatus(int recordId, String status, long updatedAt);

    @Query("UPDATE borrow_records SET status = 'RETURNED', return_date = :returnDate, penalty_fee = :penaltyFee, updated_at = :updatedAt WHERE record_id = :recordId")
    void markReturned(int recordId, long returnDate, double penaltyFee, long updatedAt);

    @Query("SELECT * FROM borrow_records WHERE borrow_date >= :startDate AND borrow_date <= :endDate ORDER BY borrow_date DESC")
    List<BorrowRecord> getByDateRange(long startDate, long endDate);

    @Query("SELECT SUM(penalty_fee) FROM borrow_records WHERE status = 'RETURNED'")
    double totalPenaltyCollected();
}
