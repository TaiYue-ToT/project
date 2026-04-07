package com.wyx.device_system_back.dao.reports;
/*
 报表查询 SQL 常量库
 采用复杂的 SQL 聚合运算，在数据库层面完成数据统计，减少计算开销。
 */
public class ReportQueries {

    // 1. 借用记录分析

    /*
     借用摘要统计
     使用 CASE WHEN 进行行转列统计，一次查询得出：总数、借出数、归还数、逾期数及准时归还率。
     准时归还率 = (准时归还数 / 总归还数) * 100
     */
    public static final String BORROW_SUMMARY_SQL = """
        SELECT 
            COUNT(*) as total_records,
            SUM(CASE WHEN borrow_status = 'BORROWING' THEN 1 ELSE 0 END) as borrowing_records,
            SUM(CASE WHEN borrow_status = 'RETURNED' THEN 1 ELSE 0 END) as returned_records,
            SUM(CASE WHEN borrow_status = 'OVERDUE' THEN 1 ELSE 0 END) as overdue_records,
            CASE 
                WHEN SUM(CASE WHEN borrow_status = 'RETURNED' THEN 1 ELSE 0 END) > 0 THEN
                    ROUND(
                        SUM(CASE 
                            WHEN borrow_status = 'RETURNED' 
                                AND (actual_return IS NULL OR DATE(actual_return) <= expected_time) 
                            THEN 1 ELSE 0 
                        END) * 100.0 / 
                        SUM(CASE WHEN borrow_status = 'RETURNED' THEN 1 ELSE 0 END),
                        2
                    )
                ELSE 0 
            END as return_on_time_rate
        FROM borrow_record
        WHERE borrow_time BETWEEN ? AND ?
        """;

    // 按设备统计借用情况
    public static final String BORROW_BY_DEVICE_SQL = """
        SELECT 
            br.device_id,
            d.device_name,
            COUNT(*) as borrow_count,
            SUM(CASE WHEN br.borrow_status = 'OVERDUE' THEN 1 ELSE 0 END) as overdue_count
        FROM borrow_record br
        LEFT JOIN device d ON br.device_id = d.device_id
        WHERE br.borrow_time BETWEEN ? AND ?
        GROUP BY br.device_id, d.device_name
        ORDER BY borrow_count DESC
        """;

    // 按用户统计借用情况
    public static final String BORROW_BY_USER_SQL = """
        SELECT 
            br.user_id,
            u.real_name as user_name,
            COUNT(*) as borrow_count,
            SUM(CASE WHEN br.borrow_status = 'OVERDUE' THEN 1 ELSE 0 END) as overdue_count
        FROM borrow_record br
        LEFT JOIN user u ON br.user_id = u.user_id
        WHERE br.borrow_time BETWEEN ? AND ?
        GROUP BY br.user_id, u.real_name
        ORDER BY borrow_count DESC
        """;

    /*
     趋势统计
     使用 DATE_FORMAT 函数。通过动态传入格式化参数（%Y-%m-%d 等），
     实现一份 SQL 即可支持“按天、按月、按年”的报表切换。
     */
    public static final String BORROW_TREND_SQL = """
        SELECT 
            DATE_FORMAT(borrow_time, ?) as period,
            COUNT(*) as borrow_count
        FROM borrow_record
        WHERE borrow_time BETWEEN ? AND ?
        GROUP BY DATE_FORMAT(borrow_time, ?)
        ORDER BY period
        """;

    // 超期未还记录
    public static final String OVERDUE_RECORDS_SQL = """
        SELECT 
            br.record_id,
            d.device_name,
            u.real_name as user_name,
            br.expected_time,
            DATEDIFF(CURDATE(), br.expected_time) as overdue_days
        FROM borrow_record br
        LEFT JOIN device d ON br.device_id = d.device_id
        LEFT JOIN user u ON br.user_id = u.user_id
        WHERE br.borrow_status = 'OVERDUE'
            AND br.borrow_time BETWEEN ? AND ?
        ORDER BY overdue_days DESC
        """;

    //  2. 维修成本与效率分析

    /*
     维修摘要
     计算平均修复天数（DATEDIFF(finish_time, report_time)）。
     衡量后勤部门的工作效率，是管理决策的重要指标。
     */
    public static final String MAINTENANCE_SUMMARY_SQL = """
        SELECT 
            COUNT(*) as total_records,
            SUM(CASE WHEN maintenance_status = 'REPORTED' THEN 1 ELSE 0 END) as reported_records,
            SUM(CASE WHEN maintenance_status = 'IN_PROGRESS' THEN 1 ELSE 0 END) as in_progress_records,
            SUM(CASE WHEN maintenance_status = 'COMPLETED' THEN 1 ELSE 0 END) as completed_records,
            COALESCE(SUM(cost), 0) as total_cost,
            CASE 
                WHEN SUM(CASE WHEN maintenance_status = 'COMPLETED' THEN 1 ELSE 0 END) > 0 THEN
                    ROUND(
                        AVG(
                            CASE 
                                WHEN maintenance_status = 'COMPLETED' 
                                    AND report_time IS NOT NULL 
                                    AND finish_time IS NOT NULL 
                                THEN DATEDIFF(finish_time, report_time)
                                ELSE NULL 
                            END
                        ),
                        2
                    )
                ELSE 0 
            END as average_repair_days
        FROM maintenance_record
        WHERE report_time BETWEEN ? AND ?
        """;

    // 按设备统计维修情况
    public static final String MAINTENANCE_BY_DEVICE_SQL = """
        SELECT 
            mr.device_id,
            d.device_name,
            COUNT(*) as maintenance_count,
            COALESCE(SUM(mr.cost), 0) as total_cost
        FROM maintenance_record mr
        LEFT JOIN device d ON mr.device_id = d.device_id
        WHERE mr.report_time BETWEEN ? AND ?
        GROUP BY mr.device_id, d.device_name
        ORDER BY maintenance_count DESC
        """;

    // 按状态统计维修情况
    public static final String MAINTENANCE_BY_STATUS_SQL = """
        SELECT 
            maintenance_status as status,
            CASE maintenance_status
                WHEN 'REPORTED' THEN '已上报'
                WHEN 'IN_PROGRESS' THEN '维修中'
                WHEN 'COMPLETED' THEN '已完成'
                ELSE maintenance_status
            END as status_name,
            COUNT(*) as count,
            COALESCE(SUM(cost), 0) as total_cost
        FROM maintenance_record
        WHERE report_time BETWEEN ? AND ?
        GROUP BY maintenance_status
        ORDER BY FIELD(maintenance_status, 'REPORTED', 'IN_PROGRESS', 'COMPLETED')
        """;

    /*
     费用分析
     使用 HAVING COUNT(*) >= 2。
     筛选出频繁维修且产生费用的设备，通过 MIN/MAX/AVG 评估设备的质量和维护成本。
     */
    public static final String COST_ANALYSIS_SQL = """
        SELECT 
            mr.device_id,
            d.device_name,
            COALESCE(MIN(mr.cost), 0) as min_cost,
            COALESCE(MAX(mr.cost), 0) as max_cost,
            COALESCE(ROUND(AVG(mr.cost), 2), 0) as avg_cost
        FROM maintenance_record mr
        LEFT JOIN device d ON mr.device_id = d.device_id
        WHERE mr.report_time BETWEEN ? AND ?
            AND mr.cost IS NOT NULL
            AND mr.cost > 0
        GROUP BY mr.device_id, d.device_name
        HAVING COUNT(*) >= 2  -- 至少有两次维修记录的设备
        ORDER BY avg_cost DESC
        """;

    // 维修时间分析
    public static final String REPAIR_TIME_ANALYSIS_SQL = """
        SELECT 
            DATE_FORMAT(report_time, ?) as period,
            COUNT(*) as maintenance_count,
            ROUND(
                AVG(
                    CASE 
                        WHEN maintenance_status = 'COMPLETED' 
                            AND report_time IS NOT NULL 
                            AND finish_time IS NOT NULL 
                        THEN DATEDIFF(finish_time, report_time)
                        ELSE NULL 
                    END
                ),
                2
            ) as average_repair_days
        FROM maintenance_record
        WHERE report_time BETWEEN ? AND ?
            AND maintenance_status = 'COMPLETED'
        GROUP BY DATE_FORMAT(report_time, ?)
        ORDER BY period
        """;

    // 3. 设备使用率分析 (最复杂/最核心)

    /*
     设备借用频率与利用率
     计算设备在指定时间段内的“总被借用天数”，并除以“统计区间总天数”。
     评估资产配置是否合理。
     */
    public static final String DEVICE_BORROW_FREQUENCY_SQL = """
        SELECT 
            d.device_id,
            d.device_name,
            COUNT(br.record_id) as borrow_count,
            COALESCE(SUM(
                CASE 
                    WHEN br.actual_return IS NOT NULL AND br.borrow_time IS NOT NULL 
                    THEN DATEDIFF(br.actual_return, br.borrow_time)
                    ELSE 0 
                END
            ), 0) as total_borrow_days,
            CASE 
                WHEN DATEDIFF(?, ?) > 0 THEN
                    ROUND(
                        COALESCE(SUM(
                            CASE 
                                WHEN br.actual_return IS NOT NULL AND br.borrow_time IS NOT NULL 
                                THEN DATEDIFF(br.actual_return, br.borrow_time)
                                ELSE 0 
                            END
                        ), 0) * 100.0 / DATEDIFF(?, ?),
                        2
                    )
                ELSE 0 
            END as utilization_rate
        FROM device d
        LEFT JOIN borrow_record br ON d.device_id = br.device_id
            AND br.borrow_time BETWEEN ? AND ?
        WHERE d.status != 'SCRAPPED'  -- 排除报废设备
        GROUP BY d.device_id, d.device_name
        ORDER BY borrow_count DESC, utilization_rate DESC
        LIMIT ?
        """;
}