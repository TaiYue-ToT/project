package com.wyx.device_system_back.dto.reports;

import java.math.BigDecimal;
//维修状态分布统计对象
public class MaintenanceByStatusDTO {
    private String status;
    private String statusName;
    private int count;
    private BigDecimal totalCost;

    public MaintenanceByStatusDTO() {}

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getStatusName() {
        return statusName;
    }

    public void setStatusName(String statusName) {
        this.statusName = statusName;
    }

    public int getCount() {
        return count;
    }

    public void setCount(int count) {
        this.count = count;
    }

    public BigDecimal getTotalCost() {
        return totalCost;
    }

    public void setTotalCost(BigDecimal totalCost) {
        this.totalCost = totalCost;
    }
}