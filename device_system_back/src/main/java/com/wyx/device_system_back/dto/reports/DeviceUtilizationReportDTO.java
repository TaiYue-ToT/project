package com.wyx.device_system_back.dto.reports;

import java.util.List;
//设备利用率综合报表对象
public class DeviceUtilizationReportDTO {
    private TimeRangeDTO timeRange;
    private List<DeviceUtilizationDTO> deviceUtilizations;
    private double averageUtilizationRate;
    private int totalBorrowCount;

    public DeviceUtilizationReportDTO() {}

    public TimeRangeDTO getTimeRange() {
        return timeRange;
    }

    public void setTimeRange(TimeRangeDTO timeRange) {
        this.timeRange = timeRange;
    }

    public List<DeviceUtilizationDTO> getDeviceUtilizations() {
        return deviceUtilizations;
    }

    public void setDeviceUtilizations(List<DeviceUtilizationDTO> deviceUtilizations) {
        this.deviceUtilizations = deviceUtilizations;
    }

    public double getAverageUtilizationRate() {
        return averageUtilizationRate;
    }

    public void setAverageUtilizationRate(double averageUtilizationRate) {
        this.averageUtilizationRate = averageUtilizationRate;
    }

    public int getTotalBorrowCount() {
        return totalBorrowCount;
    }

    public void setTotalBorrowCount(int totalBorrowCount) {
        this.totalBorrowCount = totalBorrowCount;
    }
}