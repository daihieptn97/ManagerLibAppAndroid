package com.hiha.quanlythuvien.entity;

import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;

@Entity(tableName = "borrow_records",
        foreignKeys = {
            @ForeignKey(entity = User.class, parentColumns = "user_id", childColumns = "user_id", onDelete = ForeignKey.CASCADE),
            @ForeignKey(entity = Book.class, parentColumns = "book_id", childColumns = "book_id", onDelete = ForeignKey.CASCADE)
        },
        indices = {@Index("user_id"), @Index("book_id")})
public class BorrowRecord {
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "record_id")
    private int recordId;

    @ColumnInfo(name = "user_id")
    private int userId;

    @ColumnInfo(name = "book_id")
    private int bookId;

    @ColumnInfo(name = "borrow_date")
    private long borrowDate;

    @ColumnInfo(name = "due_date")
    private long dueDate;

    @ColumnInfo(name = "return_date")
    private long returnDate;

    // PENDING, APPROVED, RETURNED, REJECTED, OVERDUE
    @ColumnInfo(name = "status")
    private String status;

    @ColumnInfo(name = "penalty_fee")
    private double penaltyFee;

    @ColumnInfo(name = "created_at")
    private long createdAt;

    @ColumnInfo(name = "updated_at")
    private long updatedAt;

    public BorrowRecord() {}

    public BorrowRecord(int userId, int bookId, long dueDate) {
        this.userId = userId;
        this.bookId = bookId;
        this.borrowDate = System.currentTimeMillis();
        this.dueDate = dueDate;
        this.returnDate = 0;
        this.status = "PENDING";
        this.penaltyFee = 0;
        this.createdAt = System.currentTimeMillis();
        this.updatedAt = System.currentTimeMillis();
    }

    public int getRecordId() { return recordId; }
    public void setRecordId(int recordId) { this.recordId = recordId; }

    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }

    public int getBookId() { return bookId; }
    public void setBookId(int bookId) { this.bookId = bookId; }

    public long getBorrowDate() { return borrowDate; }
    public void setBorrowDate(long borrowDate) { this.borrowDate = borrowDate; }

    public long getDueDate() { return dueDate; }
    public void setDueDate(long dueDate) { this.dueDate = dueDate; }

    public long getReturnDate() { return returnDate; }
    public void setReturnDate(long returnDate) { this.returnDate = returnDate; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public double getPenaltyFee() { return penaltyFee; }
    public void setPenaltyFee(double penaltyFee) { this.penaltyFee = penaltyFee; }

    public long getCreatedAt() { return createdAt; }
    public void setCreatedAt(long createdAt) { this.createdAt = createdAt; }

    public long getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(long updatedAt) { this.updatedAt = updatedAt; }
}
