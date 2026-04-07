package com.wyx.device_system_back.dto.reports;
//借用趋势分析 DTO 列表
public class BorrowTrendDTO {
    private String period; // 时间段，如 "2024-01", "2024-01-01"
    private int borrowCount;

    public BorrowTrendDTO() {}

    public String getPeriod() {
        return period;
    }

    public void setPeriod(String period) {
        this.period = period;
    }

    public int getBorrowCount() {
        return borrowCount;
    }

    public void setBorrowCount(int borrowCount) {
        this.borrowCount = borrowCount;
    }
}