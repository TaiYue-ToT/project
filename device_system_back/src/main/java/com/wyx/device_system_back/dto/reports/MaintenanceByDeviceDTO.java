package com.wyx.device_system_back.dto.reports;

import java.math.BigDecimal;
//单体设备维修汇总对象
public class MaintenanceByDeviceDTO {
    private String deviceId;
    private String deviceName;
    private int maintenanceCount;
    private BigDecimal totalCost;

    public MaintenanceByDeviceDTO() {}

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

    public int getMaintenanceCount() {
        return maintenanceCount;
    }

    public void setMaintenanceCount(int maintenanceCount) {
        this.maintenanceCount = maintenanceCount;
    }

    public BigDecimal getTotalCost() {
        return totalCost;
    }

    public void setTotalCost(BigDecimal totalCost) {
        this.totalCost = totalCost;
    }
}