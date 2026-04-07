package com.wyx.device_system_back.dto.reports;
//设备利用率统计对象
public class DeviceUtilizationDTO {
    private String deviceId;
    private String deviceName;
    private int borrowCount;
    private int totalBorrowDays;
    private double utilizationRate; // 百分比

    public DeviceUtilizationDTO() {}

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

    public int getTotalBorrowDays() {
        return totalBorrowDays;
    }

    public void setTotalBorrowDays(int totalBorrowDays) {
        this.totalBorrowDays = totalBorrowDays;
    }

    public double getUtilizationRate() {
        return utilizationRate;
    }

    public void setUtilizationRate(double utilizationRate) {
        this.utilizationRate = utilizationRate;
    }
}