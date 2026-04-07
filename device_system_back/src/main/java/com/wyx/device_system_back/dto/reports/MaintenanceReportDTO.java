package com.wyx.device_system_back.dto.reports;

import java.util.List;
//维修业务综合汇总报表对象
public class MaintenanceReportDTO {
    private TimeRangeDTO timeRange;
    private MaintenanceSummaryDTO summary;
    private List<MaintenanceByDeviceDTO> maintenanceByDevices;
    private List<MaintenanceByStatusDTO> maintenanceByStatus;
    private List<CostAnalysisDTO> costAnalysis;
    private List<RepairTimeAnalysisDTO> repairTimeAnalysis;

    public MaintenanceReportDTO() {}

    public TimeRangeDTO getTimeRange() {
        return timeRange;
    }

    public void setTimeRange(TimeRangeDTO timeRange) {
        this.timeRange = timeRange;
    }

    public MaintenanceSummaryDTO getSummary() {
        return summary;
    }

    public void setSummary(MaintenanceSummaryDTO summary) {
        this.summary = summary;
    }

    public List<MaintenanceByDeviceDTO> getMaintenanceByDevices() {
        return maintenanceByDevices;
    }

    public void setMaintenanceByDevices(List<MaintenanceByDeviceDTO> maintenanceByDevices) {
        this.maintenanceByDevices = maintenanceByDevices;
    }

    public List<MaintenanceByStatusDTO> getMaintenanceByStatus() {
        return maintenanceByStatus;
    }

    public void setMaintenanceByStatus(List<MaintenanceByStatusDTO> maintenanceByStatus) {
        this.maintenanceByStatus = maintenanceByStatus;
    }

    public List<CostAnalysisDTO> getCostAnalysis() {
        return costAnalysis;
    }

    public void setCostAnalysis(List<CostAnalysisDTO> costAnalysis) {
        this.costAnalysis = costAnalysis;
    }

    public List<RepairTimeAnalysisDTO> getRepairTimeAnalysis() {
        return repairTimeAnalysis;
    }

    public void setRepairTimeAnalysis(List<RepairTimeAnalysisDTO> repairTimeAnalysis) {
        this.repairTimeAnalysis = repairTimeAnalysis;
    }
}