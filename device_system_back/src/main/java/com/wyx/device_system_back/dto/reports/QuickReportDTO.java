package com.wyx.device_system_back.dto.reports;

import java.util.List;
//仪表盘快速概览数据对象
public class QuickReportDTO {
    private ReportBorrowSummaryDTO borrowSummary;
    private MaintenanceSummaryDTO maintenanceSummary;
    private List<BorrowTrendDTO> recentBorrowTrends;
    private List<DeviceUtilizationDTO> topDevices;

    public QuickReportDTO() {}

    public ReportBorrowSummaryDTO getBorrowSummary() {
        return borrowSummary;
    }

    public void setBorrowSummary(ReportBorrowSummaryDTO borrowSummary) {
        this.borrowSummary = borrowSummary;
    }

    public MaintenanceSummaryDTO getMaintenanceSummary() {
        return maintenanceSummary;
    }

    public void setMaintenanceSummary(MaintenanceSummaryDTO maintenanceSummary) {
        this.maintenanceSummary = maintenanceSummary;
    }

    public List<BorrowTrendDTO> getRecentBorrowTrends() {
        return recentBorrowTrends;
    }

    public void setRecentBorrowTrends(List<BorrowTrendDTO> recentBorrowTrends) {
        this.recentBorrowTrends = recentBorrowTrends;
    }

    public List<DeviceUtilizationDTO> getTopDevices() {
        return topDevices;
    }

    public void setTopDevices(List<DeviceUtilizationDTO> topDevices) {
        this.topDevices = topDevices;
    }
}