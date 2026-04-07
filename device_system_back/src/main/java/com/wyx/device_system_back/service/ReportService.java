package com.wyx.device_system_back.service;

import com.wyx.device_system_back.dao.reports.ReportRepository;
import com.wyx.device_system_back.dto.reports.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
public class ReportService {

    @Autowired
    private ReportRepository reportRepository;

    // 获取借用记录报表
    public BorrowReportDTO getBorrowReport(LocalDate startDate, LocalDate endDate, String periodType) {
        BorrowReportDTO report = new BorrowReportDTO();

        // 设置时间范围
        TimeRangeDTO timeRange = new TimeRangeDTO();
        timeRange.setStartDate(startDate);
        timeRange.setEndDate(endDate);
        report.setTimeRange(timeRange);

        // 获取各个部分的数据
        report.setSummary(reportRepository.getBorrowSummary(startDate, endDate));
        report.setBorrowByDevices(reportRepository.getBorrowByDevice(startDate, endDate));
        report.setBorrowByUsers(reportRepository.getBorrowByUser(startDate, endDate));

        // 根据periodType确定日期格式
        String dateFormat = getDateFormat(periodType);
        report.setBorrowTrends(reportRepository.getBorrowTrend(startDate, endDate, dateFormat));

        report.setOverdueRecords(reportRepository.getOverdueRecords(startDate, endDate));

        return report;
    }

    // 获取维修记录报表
    public MaintenanceReportDTO getMaintenanceReport(LocalDate startDate, LocalDate endDate, String periodType) {
        MaintenanceReportDTO report = new MaintenanceReportDTO();

        // 设置时间范围
        TimeRangeDTO timeRange = new TimeRangeDTO();
        timeRange.setStartDate(startDate);
        timeRange.setEndDate(endDate);
        report.setTimeRange(timeRange);

        // 获取各个部分的数据
        report.setSummary(reportRepository.getMaintenanceSummary(startDate, endDate));
        report.setMaintenanceByDevices(reportRepository.getMaintenanceByDevice(startDate, endDate));
        report.setMaintenanceByStatus(reportRepository.getMaintenanceByStatus(startDate, endDate));
        report.setCostAnalysis(reportRepository.getCostAnalysis(startDate, endDate));

        // 根据periodType确定日期格式
        String dateFormat = getDateFormat(periodType);
        report.setRepairTimeAnalysis(reportRepository.getRepairTimeAnalysis(startDate, endDate, dateFormat));

        return report;
    }

    // 获取设备使用率报表
    public DeviceUtilizationReportDTO getDeviceUtilizationReport(LocalDate startDate, LocalDate endDate, int limit) {
        DeviceUtilizationReportDTO report = new DeviceUtilizationReportDTO();

        // 设置时间范围
        TimeRangeDTO timeRange = new TimeRangeDTO();
        timeRange.setStartDate(startDate);
        timeRange.setEndDate(endDate);
        report.setTimeRange(timeRange);

        // 获取设备使用率数据
        List<DeviceUtilizationDTO> deviceUtilizations = reportRepository.getDeviceUtilization(startDate, endDate, limit);
        report.setDeviceUtilizations(deviceUtilizations);

        // 计算总体统计
        if (!deviceUtilizations.isEmpty()) {
            double totalUtilizationRate = deviceUtilizations.stream()
                    .mapToDouble(DeviceUtilizationDTO::getUtilizationRate)
                    .average()
                    .orElse(0.0);
            report.setAverageUtilizationRate(totalUtilizationRate);

            int totalBorrowCount = deviceUtilizations.stream()
                    .mapToInt(DeviceUtilizationDTO::getBorrowCount)
                    .sum();
            report.setTotalBorrowCount(totalBorrowCount);
        }

        return report;
    }

    // 获取日期格式
    private String getDateFormat(String periodType) {
        switch (periodType.toLowerCase()) {
            case "day":
                return "%Y-%m-%d";  // 2024-01-01
            case "week":
                return "%Y-%u周";    // 2024-01周
            case "month":
                return "%Y-%m";     // 2024-01
            case "year":
                return "%Y";        // 2024
            default:
                return "%Y-%m";     // 默认按月
        }
    }

    // 快速报表
    public QuickReportDTO getQuickReport() {
        LocalDate endDate = LocalDate.now();
        LocalDate startDate = endDate.minusDays(30);

        QuickReportDTO quickReport = new QuickReportDTO();

        // 借用摘要
        ReportBorrowSummaryDTO borrowSummary = reportRepository.getBorrowSummary(startDate, endDate);
        quickReport.setBorrowSummary(borrowSummary);

        // 维修摘要
        MaintenanceSummaryDTO maintenanceSummary = reportRepository.getMaintenanceSummary(startDate, endDate);
        quickReport.setMaintenanceSummary(maintenanceSummary);

        // 借用趋势（最近7天）
        LocalDate weekStart = endDate.minusDays(7);
        List<BorrowTrendDTO> borrowTrends = reportRepository.getBorrowTrend(weekStart, endDate, "%Y-%m-%d");
        quickReport.setRecentBorrowTrends(borrowTrends);

        // 设备使用率Top 5
        List<DeviceUtilizationDTO> topDevices = reportRepository.getDeviceUtilization(startDate, endDate, 5);
        quickReport.setTopDevices(topDevices);

        return quickReport;
    }
}