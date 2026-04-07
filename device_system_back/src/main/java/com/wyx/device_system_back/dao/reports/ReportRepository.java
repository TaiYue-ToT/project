package com.wyx.device_system_back.dao.reports;

import com.wyx.device_system_back.dto.reports.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
/*
 报表数据访问层
 执行原生 SQL 统计查询，并手动进行结果集映射（Row Mapping）。
 */
@Repository
public class ReportRepository {

    @Autowired
    private JdbcTemplate jdbcTemplate;// Spring 提供的底层 JDBC 工具类

    //RowMappers
    /*
     RowMapper 接口
     将数据库的 ResultSet（结果集）中的每一行，手动映射到指定的 DTO 对象中。
     由于统计查询返回的是聚合结果（如 SUM, COUNT），实体映射无法直接处理，
     因此必须手动编写映射逻辑。
     */
    private final RowMapper<ReportBorrowSummaryDTO> borrowSummaryRowMapper = (rs, rowNum) -> {
        ReportBorrowSummaryDTO summary = new ReportBorrowSummaryDTO();
        summary.setTotalBorrowRecords(rs.getInt("total_records"));
        summary.setBorrowingRecords(rs.getInt("borrowing_records"));
        summary.setReturnedRecords(rs.getInt("returned_records"));
        summary.setOverdueRecords(rs.getInt("overdue_records"));
        summary.setReturnOnTimeRate(rs.getDouble("return_on_time_rate"));
        return summary;
    };
    private final RowMapper<ReportBorrowByDeviceDTO> borrowByDeviceRowMapper = (rs, rowNum) -> {
        ReportBorrowByDeviceDTO byDevice = new ReportBorrowByDeviceDTO();
        byDevice.setDeviceId(rs.getString("device_id"));
        byDevice.setDeviceName(rs.getString("device_name"));
        byDevice.setBorrowCount(rs.getInt("borrow_count"));
        byDevice.setOverdueCount(rs.getInt("overdue_count"));
        return byDevice;
    };
    private final RowMapper<ReportBorrowByUserDTO> borrowByUserRowMapper = (rs, rowNum) -> {
        ReportBorrowByUserDTO byUser = new ReportBorrowByUserDTO();
        byUser.setUserId(rs.getInt("user_id"));
        byUser.setUserName(rs.getString("user_name"));
        byUser.setBorrowCount(rs.getInt("borrow_count"));
        byUser.setOverdueCount(rs.getInt("overdue_count"));
        return byUser;
    };
    private final RowMapper<BorrowTrendDTO> borrowTrendRowMapper = (rs, rowNum) -> {
        BorrowTrendDTO trend = new BorrowTrendDTO();
        trend.setPeriod(rs.getString("period"));
        trend.setBorrowCount(rs.getInt("borrow_count"));
        return trend;
    };
    private final RowMapper<OverdueRecordDTO> overdueRecordRowMapper = (rs, rowNum) -> {
        OverdueRecordDTO record = new OverdueRecordDTO();
        record.setRecordId(rs.getInt("record_id"));
        record.setDeviceName(rs.getString("device_name"));
        record.setUserName(rs.getString("user_name"));
        record.setExpectedReturn(rs.getDate("expected_time").toLocalDate());
        record.setOverdueDays(rs.getLong("overdue_days"));
        return record;
    };
    private final RowMapper<MaintenanceSummaryDTO> maintenanceSummaryRowMapper = (rs, rowNum) -> {
        MaintenanceSummaryDTO summary = new MaintenanceSummaryDTO();
        summary.setTotalMaintenanceRecords(rs.getInt("total_records"));
        summary.setReportedRecords(rs.getInt("reported_records"));
        summary.setInProgressRecords(rs.getInt("in_progress_records"));
        summary.setCompletedRecords(rs.getInt("completed_records"));
        summary.setTotalCost(rs.getBigDecimal("total_cost"));
        summary.setAverageRepairDays(rs.getDouble("average_repair_days"));
        return summary;
    };
    private final RowMapper<MaintenanceByDeviceDTO> maintenanceByDeviceRowMapper = (rs, rowNum) -> {
        MaintenanceByDeviceDTO byDevice = new MaintenanceByDeviceDTO();
        byDevice.setDeviceId(rs.getString("device_id"));
        byDevice.setDeviceName(rs.getString("device_name"));
        byDevice.setMaintenanceCount(rs.getInt("maintenance_count"));
        byDevice.setTotalCost(rs.getBigDecimal("total_cost"));
        return byDevice;
    };
    private final RowMapper<MaintenanceByStatusDTO> maintenanceByStatusRowMapper = (rs, rowNum) -> {
        MaintenanceByStatusDTO byStatus = new MaintenanceByStatusDTO();
        byStatus.setStatus(rs.getString("status"));
        byStatus.setStatusName(rs.getString("status_name"));
        byStatus.setCount(rs.getInt("count"));
        byStatus.setTotalCost(rs.getBigDecimal("total_cost"));
        return byStatus;
    };
    private final RowMapper<CostAnalysisDTO> costAnalysisRowMapper = (rs, rowNum) -> {
        CostAnalysisDTO analysis = new CostAnalysisDTO();
        analysis.setDeviceId(rs.getString("device_id"));
        analysis.setDeviceName(rs.getString("device_name"));
        analysis.setMinCost(rs.getBigDecimal("min_cost"));
        analysis.setMaxCost(rs.getBigDecimal("max_cost"));
        analysis.setAvgCost(rs.getBigDecimal("avg_cost"));
        return analysis;
    };
    private final RowMapper<RepairTimeAnalysisDTO> repairTimeAnalysisRowMapper = (rs, rowNum) -> {
        RepairTimeAnalysisDTO analysis = new RepairTimeAnalysisDTO();
        analysis.setPeriod(rs.getString("period"));
        analysis.setMaintenanceCount(rs.getInt("maintenance_count"));
        analysis.setAverageRepairDays(rs.getDouble("average_repair_days"));
        return analysis;
    };

    // 业务逻辑执行
    /*
     获取借用摘要
     使用了 startDate.atStartOfDay()，将日期转换为 LocalDateTime。
     确保查询范围覆盖了从当天的 00:00:00 到结束当天的 23:59:59，保证数据统计的精确性。
     */
    public ReportBorrowSummaryDTO getBorrowSummary(LocalDate startDate, LocalDate endDate) {
        LocalDateTime startDateTime = startDate.atStartOfDay();
        LocalDateTime endDateTime = endDate.plusDays(1).atStartOfDay();

        try {
            return jdbcTemplate.queryForObject(
                    ReportQueries.BORROW_SUMMARY_SQL,
                    borrowSummaryRowMapper,
                    startDateTime, endDateTime
            );
        } catch (Exception e) {
            System.err.println("获取借用摘要失败: " + e.getMessage());
            return new ReportBorrowSummaryDTO();
        }
    }
    //按设备 ID 分组，统计每台设备的借用次数，用于分析哪些设备最受欢迎。
    public List<ReportBorrowByDeviceDTO> getBorrowByDevice(LocalDate startDate, LocalDate endDate) {
        LocalDateTime startDateTime = startDate.atStartOfDay();
        LocalDateTime endDateTime = endDate.plusDays(1).atStartOfDay();

        try {
            return jdbcTemplate.query(
                    ReportQueries.BORROW_BY_DEVICE_SQL,
                    borrowByDeviceRowMapper,
                    startDateTime, endDateTime
            );
        } catch (Exception e) {
            System.err.println("获取按设备借用统计失败: " + e.getMessage());
            return new ArrayList<>();
        }
    }
    //按用户 ID 分组，用于发现是否有用户长时间占用设备或频繁逾期。
    public List<ReportBorrowByUserDTO> getBorrowByUser(LocalDate startDate, LocalDate endDate) {
        LocalDateTime startDateTime = startDate.atStartOfDay();
        LocalDateTime endDateTime = endDate.plusDays(1).atStartOfDay();

        try {
            return jdbcTemplate.query(
                    ReportQueries.BORROW_BY_USER_SQL,
                    borrowByUserRowMapper,
                    startDateTime, endDateTime
            );
        } catch (Exception e) {
            System.err.println("获取按用户借用统计失败: " + e.getMessage());
            return new ArrayList<>();
        }
    }
    //根据传入的 periodFormat（如 %Y-%m），动态生成月度或日度统计，用于绘制趋势图。
    public List<BorrowTrendDTO> getBorrowTrend(LocalDate startDate, LocalDate endDate, String periodFormat) {
        LocalDateTime startDateTime = startDate.atStartOfDay();
        LocalDateTime endDateTime = endDate.plusDays(1).atStartOfDay();

        try {
            return jdbcTemplate.query(
                    ReportQueries.BORROW_TREND_SQL,
                    borrowTrendRowMapper,
                    periodFormat, startDateTime, endDateTime, periodFormat
            );
        } catch (Exception e) {
            System.err.println("获取借用趋势失败: " + e.getMessage());
            return new ArrayList<>();
        }
    }
    //计算 DATEDIFF（当前日期 - 预计归还日期），得出具体逾期天数。
    public List<OverdueRecordDTO> getOverdueRecords(LocalDate startDate, LocalDate endDate) {
        LocalDateTime startDateTime = startDate.atStartOfDay();
        LocalDateTime endDateTime = endDate.plusDays(1).atStartOfDay();

        try {
            return jdbcTemplate.query(
                    ReportQueries.OVERDUE_RECORDS_SQL,
                    overdueRecordRowMapper,
                    startDateTime, endDateTime
            );
        } catch (Exception e) {
            System.err.println("获取超期记录失败: " + e.getMessage());
            return new ArrayList<>();
        }
    }

    //维修记录报表方法
    //汇总所有维修产生的 cost（总费用），并计算平均维修周期。
    public MaintenanceSummaryDTO getMaintenanceSummary(LocalDate startDate, LocalDate endDate) {
        LocalDateTime startDateTime = startDate.atStartOfDay();
        LocalDateTime endDateTime = endDate.plusDays(1).atStartOfDay();

        try {
            return jdbcTemplate.queryForObject(
                    ReportQueries.MAINTENANCE_SUMMARY_SQL,
                    maintenanceSummaryRowMapper,
                    startDateTime, endDateTime
            );
        } catch (Exception e) {
            System.err.println("获取维修摘要失败: " + e.getMessage());
            return new MaintenanceSummaryDTO();
        }
    }
    //通过对设备分组，查看哪些设备维修最频繁，评估是否需要更换新设备。
    public List<MaintenanceByDeviceDTO> getMaintenanceByDevice(LocalDate startDate, LocalDate endDate) {
        LocalDateTime startDateTime = startDate.atStartOfDay();
        LocalDateTime endDateTime = endDate.plusDays(1).atStartOfDay();

        try {
            return jdbcTemplate.query(
                    ReportQueries.MAINTENANCE_BY_DEVICE_SQL,
                    maintenanceByDeviceRowMapper,
                    startDateTime, endDateTime
            );
        } catch (Exception e) {
            System.err.println("获取按设备维修统计失败: " + e.getMessage());
            return new ArrayList<>();
        }
    }
    //统计处于不同维修阶段（上报、过程中、已完成）的任务量。
    public List<MaintenanceByStatusDTO> getMaintenanceByStatus(LocalDate startDate, LocalDate endDate) {
        LocalDateTime startDateTime = startDate.atStartOfDay();
        LocalDateTime endDateTime = endDate.plusDays(1).atStartOfDay();

        try {
            return jdbcTemplate.query(
                    ReportQueries.MAINTENANCE_BY_STATUS_SQL,
                    maintenanceByStatusRowMapper,
                    startDateTime, endDateTime
            );
        } catch (Exception e) {
            System.err.println("获取按状态维修统计失败: " + e.getMessage());
            return new ArrayList<>();
        }
    }
    //提供最大、最小和平均费用，帮助管理员判断维修报价是否合理。
    public List<CostAnalysisDTO> getCostAnalysis(LocalDate startDate, LocalDate endDate) {
        LocalDateTime startDateTime = startDate.atStartOfDay();
        LocalDateTime endDateTime = endDate.plusDays(1).atStartOfDay();

        try {
            return jdbcTemplate.query(
                    ReportQueries.COST_ANALYSIS_SQL,
                    costAnalysisRowMapper,
                    startDateTime, endDateTime
            );
        } catch (Exception e) {
            System.err.println("获取费用分析失败: " + e.getMessage());
            return new ArrayList<>();
        }
    }
    //按月/周分析维修时长，观察效率是否在逐步优化。
    public List<RepairTimeAnalysisDTO> getRepairTimeAnalysis(LocalDate startDate, LocalDate endDate, String periodFormat) {
        LocalDateTime startDateTime = startDate.atStartOfDay();
        LocalDateTime endDateTime = endDate.plusDays(1).atStartOfDay();

        try {
            return jdbcTemplate.query(
                    ReportQueries.REPAIR_TIME_ANALYSIS_SQL,
                    repairTimeAnalysisRowMapper,
                    periodFormat, startDateTime, endDateTime, periodFormat
            );
        } catch (Exception e) {
            System.err.println("获取维修时间分析失败: " + e.getMessage());
            return new ArrayList<>();
        }
    }

    // 设备使用率报表方法
    //计算 (实际借用总天数 / 统计区间总天数) * 100%
    public List<DeviceUtilizationDTO> getDeviceUtilization(LocalDate startDate, LocalDate endDate, int limit) {
        LocalDateTime startDateTime = startDate.atStartOfDay();
        LocalDateTime endDateTime = endDate.plusDays(1).atStartOfDay();

        try {
            String sql = ReportQueries.DEVICE_BORROW_FREQUENCY_SQL;
            return jdbcTemplate.query(sql, (rs, rowNum) -> {
                DeviceUtilizationDTO utilization = new DeviceUtilizationDTO();
                utilization.setDeviceId(rs.getString("device_id"));
                utilization.setDeviceName(rs.getString("device_name"));
                utilization.setBorrowCount(rs.getInt("borrow_count"));
                utilization.setTotalBorrowDays(rs.getInt("total_borrow_days"));
                utilization.setUtilizationRate(rs.getDouble("utilization_rate"));
                return utilization;
            }, endDate, startDate, endDate, startDate, startDateTime, endDateTime, limit);
        } catch (Exception e) {
            System.err.println("获取设备使用率失败: " + e.getMessage());
            return new ArrayList<>();
        }
    }
}