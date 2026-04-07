package com.wyx.device_system_back.dto.reports;
//单体设备借用热度统计对象
public class ReportBorrowByDeviceDTO {
    private String deviceId;
    private String deviceName;
    private int borrowCount;
    private int overdueCount;

    public ReportBorrowByDeviceDTO() {}

    public String getDeviceId() {
        return deviceId;
    }

    public void setDeviceId(String deviceId) {
        this.deviceId = deviceId;
    }

    public String getDeviceName() {
        return deviceName;
    }

    public void setDeviceName(String deviceName) {
        this.deviceName = deviceName;
    }

    public int getBorrowCount() {
        return borrowCount;
    }

    public void setBorrowCount(int borrowCount) {
        this.borrowCount = borrowCount;
    }

    public int getOverdueCount() {
        return overdueCount;
    }

    public void setOverdueCount(int overdueCount) {
        this.overdueCount = overdueCount;
    }
}
