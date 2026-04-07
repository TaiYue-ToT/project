package com.wyx.device_system_back.dto.reports;
//维修效率周期性分析对象
public class RepairTimeAnalysisDTO {
    private String period;
    private int maintenanceCount;
    private double averageRepairDays;

    public RepairTimeAnalysisDTO() {}

    public String getPeriod() {
        return period;
    }

    public void setPeriod(String period) {
        this.period = period;
    }

    public int getMaintenanceCount() {
        return maintenanceCount;
    }

    public void setMaintenanceCount(int maintenanceCount) {
        this.maintenanceCount = maintenanceCount;
    }

    public double getAverageRepairDays() {
        return averageRepairDays;
    }

    public void setAverageRepairDays(double averageRepairDays) {
        this.averageRepairDays = averageRepairDays;
    }
}