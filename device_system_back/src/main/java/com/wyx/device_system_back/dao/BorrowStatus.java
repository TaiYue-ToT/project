package com.wyx.device_system_back.dao;

public enum BorrowStatus {
    BORROWING("借用中"),
    RETURNED("已归还"),
    OVERDUE("超期未归");

    private final String chineseName;

    BorrowStatus(String chineseName) {
        this.chineseName = chineseName;
    }

    public String getChineseName() {
        return chineseName;
    }

    public static BorrowStatus fromChinese(String chineseName) {
        for (BorrowStatus status : values()) {
            if (status.chineseName.equals(chineseName)) {
                return status;
            }
        }
        throw new IllegalArgumentException("未知的借用状态: " + chineseName);
    }

    @Override
    public String toString() {
        return this.chineseName;
    }
}