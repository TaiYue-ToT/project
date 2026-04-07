// ReportController.java
package com.wyx.device_system_back.Controller;

import com.wyx.device_system_back.Response;
import com.wyx.device_system_back.dto.reports.*;
import com.wyx.device_system_back.service.ReportService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
/*
 报表与数据可视化控制层
 为前端提供聚合后的统计数据，用于展示设备使用趋势和绩效指标。
 涉及复杂 SQL 聚合查询（GROUP BY）和多表关联统计。
 */
@RestController
@RequestMapping("/api/reports")
@CrossOrigin(origins = "*", allowedHeaders = "*")
public class ReportController {

    @Autowired
    private ReportService reportService;

    //1. 趋势分析报表

    /*
     获取借用记录趋势报表
     @DateTimeFormat将 URL 中的字符串自动转为 Java 8 的 LocalDate 对象。
     period 参数（day, week, month, year）体现了系统支持多种维度的动态统计。
     */
    @GetMapping("/borrow")
    public Response<BorrowReportDTO> getBorrowReport(
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate startDate,
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate endDate,
            @RequestParam(defaultValue = "month") String period) {

        try {
            // 参数合法性验证：防御式编程，确保开始日期小于结束日期
            if (startDate.isAfter(endDate)) {
                return Response.badRequest("开始日期不能晚于结束日期");
            }
            // 校验周期参数，防止非法字符串导致的 SQL 报错
            if (!isValidPeriod(period)) {
                return Response.badRequest("统计周期参数无效，必须是: day, week, month, year");
            }

            BorrowReportDTO report = reportService.getBorrowReport(startDate, endDate, period);
            return Response.success(report, "借用记录报表获取成功");

        } catch (IllegalArgumentException e) {
            return Response.badRequest(e.getMessage());
        } catch (Exception e) {
            return Response.error("获取借用记录报表失败: " + e.getMessage());
        }
    }

     /*
      获取维修记录与费用报表
      分析哪段时间维修成本最高，以及维修量的波动情况。
     */
    @GetMapping("/maintenance")
    public Response<MaintenanceReportDTO> getMaintenanceReport(
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate startDate,
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate endDate,
            @RequestParam(defaultValue = "month") String period) {

        try {
            // 参数合法性验证：防御式编程，确保开始日期小于结束日期
            if (startDate.isAfter(endDate)) {
                return Response.badRequest("开始日期不能晚于结束日期");
            }
            // 校验周期参数，防止非法字符串导致的 SQL 报错
            if (!isValidPeriod(period)) {
                return Response.badRequest("统计周期参数无效，必须是: day, week, month, year");
            }

            MaintenanceReportDTO report = reportService.getMaintenanceReport(startDate, endDate, period);
            return Response.success(report, "维修记录报表获取成功");

        } catch (IllegalArgumentException e) {
            return Response.badRequest(e.getMessage());
        } catch (Exception e) {
            return Response.error("获取维修记录报表失败: " + e.getMessage());
        }
    }

    //2. 设备效益分析

    /*
     获取设备使用率排行报表
     通过 limit 参数控制 Top N 排行（如“使用率最高的 10 台设备”）。
     涉及多表 JOIN（设备表 + 借用记录表）以及复杂的平均值计算。
     */
    @GetMapping("/device-utilization")
    public Response<DeviceUtilizationReportDTO> getDeviceUtilizationReport(
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate startDate,
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate endDate,
            @RequestParam(defaultValue = "10") int limit) {

        try {
            // 参数验证
            if (startDate.isAfter(endDate)) {
                return Response.badRequest("开始日期不能晚于结束日期");
            }

            if (limit <= 0 || limit > 100) {
                return Response.badRequest("limit参数必须在1-100之间");
            }

            DeviceUtilizationReportDTO report = reportService.getDeviceUtilizationReport(startDate, endDate, limit);
            return Response.success(report, "设备使用率报表获取成功");

        } catch (IllegalArgumentException e) {
            return Response.badRequest(e.getMessage());
        } catch (Exception e) {
            return Response.error("获取设备使用率报表失败: " + e.getMessage());
        }
    }

    //3. 实时看板数据

    /*
     获取快速报表数据（通常用于首页 Dashboard）
     用户一进入系统，展示最近30天内的关键指标（总借用数、报修数、库存总量）。
     快速概览，不需要前端传入参数，默认展示最常用数据。
     */
    @GetMapping("/quick")
    public Response<QuickReportDTO> getQuickReport() {
        try {
            QuickReportDTO quickReport = reportService.getQuickReport();
            return Response.success(quickReport, "快速报表获取成功");
        } catch (Exception e) {
            return Response.error("获取快速报表失败: " + e.getMessage());
        }
    }

    // 辅助工具

    /*
     周期参数验证方法
     为增强代码的健壮性，防止无效的业务参数进入 Service 层。
     */
    private boolean isValidPeriod(String period) {
        return period != null &&
                (period.equalsIgnoreCase("day") ||
                        period.equalsIgnoreCase("week") ||
                        period.equalsIgnoreCase("month") ||
                        period.equalsIgnoreCase("year"));
    }
}