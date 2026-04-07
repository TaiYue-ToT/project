package com.wyx.device_system_back.dto.reports;

import java.math.BigDecimal;
//维修业务概览汇总对象
public class MaintenanceSummaryDTO {
    private int totalMaintenanceRecords;
    private int reportedRecords;
    private int inProgressRecords;
    private int completedRecords;
    private BigDecimal totalCost;
    private double averageRepairDays;

    public MaintenanceSummaryDTO() {}

    public int getTotalMaintenanceRecords() {
        return totalMaintenanceRecords;
    }

    public void setTotalMaintenanceRecords(int totalMaintenanceRecords) {
        this.totalMaintenanceRecords = totalMaintenanceRecords;
    }

    public int getReportedRecords() {
        return reportedRecords;
    }

    public void setReportedRecords(int reportedRecords) {
        this.reportedRecords = reportedRecords;
    }

    public int getInProgressRecords() {
        return inProgressRecords;
    }

    public void setInProgressRecords(int inProgressRecords) {
        this.inProgressRecords = inProgressRecords;
    }

    public int getCompletedRecords() {
        return completedRecords;
    }

    public void setCompletedRecords(int completedRecords) {
        this.completedRecords = completedRecords;
    }

    public BigDecimal getTotalCost() {
        return totalCost;
    }

    public void setTotalCost(BigDecimal totalCost) {
        this.totalCost = totalCost;
    }

    public double getAverageRepairDays() {
        return averageRepairDays;
    }

    public void setAverageRepairDays(double averageRepairDays) {
        this.averageRepairDays = averageRepairDays;
    }
}