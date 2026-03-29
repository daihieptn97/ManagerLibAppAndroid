package com.hiha.quanlythuvien.adapter;

import com.hiha.quanlythuvien.entity.BorrowRecord;

public class BorrowRecordItem {
    public final BorrowRecord record;
    public final String bookTitle;
    public final String userName;

    public BorrowRecordItem(BorrowRecord record, String bookTitle, String userName) {
        this.record = record;
        this.bookTitle = bookTitle;
        this.userName = userName;
    }
}
