package com.wyx.device_system_back.dto.reports;

import java.util.List;
//借用业务综合统计报表数据包裹
public class BorrowReportDTO {
    private TimeRangeDTO timeRange;
    private ReportBorrowSummaryDTO summary;
    private List<ReportBorrowByDeviceDTO> borrowByDevices;
    private List<ReportBorrowByUserDTO> borrowByUsers;
    private List<BorrowTrendDTO> borrowTrends;
    private List<OverdueRecordDTO> overdueRecords;

    public BorrowReportDTO() {}

    public TimeRangeDTO getTimeRange() {
        return timeRange;
    }

    public void setTimeRange(TimeRangeDTO timeRange) {
        this.timeRange = timeRange;
    }

    public ReportBorrowSummaryDTO getSummary() {
        return summary;
    }

    public void setSummary(ReportBorrowSummaryDTO summary) {
        this.summary = summary;
    }

    public List<ReportBorrowByDeviceDTO> getBorrowByDevices() {
        return borrowByDevices;
    }

    public void setBorrowByDevices(List<ReportBorrowByDeviceDTO> borrowByDevices) {
        this.borrowByDevices = borrowByDevices;
    }

    public List<ReportBorrowByUserDTO> getBorrowByUsers() {
        return borrowByUsers;
    }

    public void setBorrowByUsers(List<ReportBorrowByUserDTO> borrowByUsers) {
        this.borrowByUsers = borrowByUsers;
    }

    public List<BorrowTrendDTO> getBorrowTrends() {
        return borrowTrends;
    }

    public void setBorrowTrends(List<BorrowTrendDTO> borrowTrends) {
        this.borrowTrends = borrowTrends;
    }

    public List<OverdueRecordDTO> getOverdueRecords() {
        return overdueRecords;
    }

    public void setOverdueRecords(List<OverdueRecordDTO> overdueRecords) {
        this.overdueRecords = overdueRecords;
    }
}