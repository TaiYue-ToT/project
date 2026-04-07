package com.wyx.device_system_back.dto.reports;
//借用业务概览统计对象
public class ReportBorrowSummaryDTO {
    private int totalBorrowRecords;
    private int borrowingRecords;
    private int returnedRecords;
    private int overdueRecords;
    private double returnOnTimeRate; // 百分比

    public ReportBorrowSummaryDTO() {}

    public int getTotalBorrowRecords() {
        return totalBorrowRecords;
    }

    public void setTotalBorrowRecords(int totalBorrowRecords) {
        this.totalBorrowRecords = totalBorrowRecords;
    }

    public int getBorrowingRecords() {
        return borrowingRecords;
    }

    public void setBorrowingRecords(int borrowingRecords) {
        this.borrowingRecords = borrowingRecords;
    }

    public int getReturnedRecords() {
        return returnedRecords;
    }

    public void setReturnedRecords(int returnedRecords) {
        this.returnedRecords = returnedRecords;
    }

    public int getOverdueRecords() {
        return overdueRecords;
    }

    public void setOverdueRecords(int overdueRecords) {
        this.overdueRecords = overdueRecords;
    }

    public double getReturnOnTimeRate() {
        return returnOnTimeRate;
    }

    public void setReturnOnTimeRate(double returnOnTimeRate) {
        this.returnOnTimeRate = returnOnTimeRate;
    }
}