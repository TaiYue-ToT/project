package com.wyx.device_system_back.task;

import com.wyx.device_system_back.dao.SystemBackupRecord;
import com.wyx.device_system_back.dao.SystemPerformanceLog;
import com.wyx.device_system_back.dto.MaintenanceOperationDTO;
import com.wyx.device_system_back.service.SystemMaintenanceService;
import com.wyx.device_system_back.service.SystemConfigService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.lang.management.ManagementFactory;
import java.lang.management.OperatingSystemMXBean;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@Component
public class ScheduledMaintenanceTasks {

    @Autowired
    private SystemMaintenanceService systemMaintenanceService;

    @Autowired
    private SystemConfigService systemConfigService;

    @Scheduled(cron = "0 0 2 * * ?")
    public void scheduledBackup() {
        try {
            // 检查是否启用自动备份
            boolean autoBackupEnabled = systemConfigService.getConfigValueAsBoolean(
                    "system.maintenance.autoBackup.enabled", false);

            if (autoBackupEnabled) {
                MaintenanceOperationDTO operationDTO = new MaintenanceOperationDTO();
                operationDTO.setOperationType("DATA_BACKUP");
                operationDTO.setBackupType("FULL");
                operationDTO.setOperationDetail("定时自动备份");

                // 这里需要设置操作者ID，可以使用系统管理员ID或特殊系统用户
                operationDTO.setOperatorId(1); // 假设ID为1的是系统管理员

                SystemBackupRecord backupRecord = systemMaintenanceService.performDataBackup(operationDTO);

                System.out.println("定时备份完成: " + backupRecord.getBackupName());
            }
        } catch (Exception e) {
            System.err.println("定时备份失败: " + e.getMessage());
        }
    }

    @Scheduled(fixedRate = 300000) // 5分钟 = 300000毫秒
    public void recordSystemPerformance() {
        try {
            SystemPerformanceLog performanceLog = new SystemPerformanceLog();

            // 获取系统性能指标
            OperatingSystemMXBean osBean = ManagementFactory.getOperatingSystemMXBean();

            // CPU使用率（近似值）
            performanceLog.setCpuUsage(getCpuUsage());

            // 内存使用率
            performanceLog.setMemoryUsage(getMemoryUsage());

            // 磁盘使用率（这里使用当前工作目录）
            performanceLog.setDiskUsage(getDiskUsage());

            // 数据库连接数（这里需要根据实际情况获取）
            // performanceLog.setDatabaseConnections(getDatabaseConnectionCount());

            // 活跃用户数（这里需要根据实际情况获取）
            // performanceLog.setActiveUsers(getActiveUserCount());

            // 请求数量（这里需要根据实际情况获取）
            // performanceLog.setRequestCount(getRequestCount());

            // 平均响应时间（这里需要根据实际情况获取）
            // performanceLog.setAverageResponseTime(getAverageResponseTime());

            // 设置系统状态
            performanceLog.setSystemStatus(determineSystemStatus(performanceLog));

            // 保存性能记录
            // 这里需要添加保存逻辑
            System.out.println("记录系统性能指标: CPU=" + performanceLog.getCpuUsage() +
                    "%, Memory=" + performanceLog.getMemoryUsage() + "%, Disk=" +
                    performanceLog.getDiskUsage() + "%");

        } catch (Exception e) {
            System.err.println("记录系统性能指标失败: " + e.getMessage());
        }
    }


    @Scheduled(cron = "0 0 3 * * ?")
    public void cleanupOldLogs() {
        try {
            boolean cleanupEnabled = systemConfigService.getConfigValueAsBoolean(
                    "system.maintenance.cleanup.enabled", true);

            if (cleanupEnabled) {
                int logsRetentionDays = systemConfigService.getConfigValueAsInt(
                        "system.maintenance.logs.retentionDays", 90);

                int deletedCount = systemMaintenanceService.cleanupOldLogs(logsRetentionDays);
                System.out.println("清理了 " + deletedCount + " 条旧的维护日志");
            }
        } catch (Exception e) {
            System.err.println("清理日志失败: " + e.getMessage());
        }
    }

    /**
     * 每周日凌晨1点执行系统检查
     */
    @Scheduled(cron = "0 0 1 ? * SUN") // 每周日凌晨1点
    public void weeklySystemCheck() {
        try {
            MaintenanceOperationDTO operationDTO = new MaintenanceOperationDTO();
            operationDTO.setOperationType("SYSTEM_CHECK");
            operationDTO.setOperationDetail("周度系统检查");
            operationDTO.setOperatorId(1); // 系统管理员ID

            Map<String, Object> parameters = new HashMap<>();
            parameters.put("checkType", "weekly");
            parameters.put("includeDatabase", true);
            parameters.put("includeDisk", true);
            operationDTO.setParameters(parameters);

            systemMaintenanceService.logMaintenanceOperation(operationDTO);
            System.out.println("周度系统检查完成: " + LocalDateTime.now());

        } catch (Exception e) {
            System.err.println("周度系统检查失败: " + e.getMessage());
        }
    }

    //获取CPU使用率
    private Double getCpuUsage() {
        try {
            OperatingSystemMXBean osBean = ManagementFactory.getOperatingSystemMXBean();
            if (osBean instanceof com.sun.management.OperatingSystemMXBean) {
                com.sun.management.OperatingSystemMXBean sunOsBean =
                        (com.sun.management.OperatingSystemMXBean) osBean;
                double cpuLoad = sunOsBean.getSystemCpuLoad();
                // 转换为百分比
                return cpuLoad >= 0 ? cpuLoad * 100 : null;
            }
        } catch (Exception e) {
            // 如果无法获取CPU使用率，返回null
        }
        return null;
    }

    // 获取内存使用率
    private Double getMemoryUsage() {
        try {
            Runtime runtime = Runtime.getRuntime();
            long totalMemory = runtime.totalMemory();
            long freeMemory = runtime.freeMemory();
            long usedMemory = totalMemory - freeMemory;

            return (double) usedMemory / totalMemory * 100;
        } catch (Exception e) {
            return null;
        }
    }

    // 获取磁盘使用率
    private Double getDiskUsage() {
        try {
            java.io.File disk = new java.io.File(".");
            long totalSpace = disk.getTotalSpace();
            long freeSpace = disk.getFreeSpace();
            long usedSpace = totalSpace - freeSpace;

            return (double) usedSpace / totalSpace * 100;
        } catch (Exception e) {
            return null;
        }
    }

    // 确定系统状态
    private SystemPerformanceLog.SystemStatus determineSystemStatus(SystemPerformanceLog log) {
        Double cpuUsage = log.getCpuUsage();
        Double memoryUsage = log.getMemoryUsage();
        Double diskUsage = log.getDiskUsage();

        // 获取阈值配置
        int warningThreshold = systemConfigService.getConfigValueAsInt(
                "system.monitor.cpu.warningThreshold", 80);
        int criticalThreshold = systemConfigService.getConfigValueAsInt(
                "system.monitor.cpu.criticalThreshold", 90);

        // 检查是否有任何指标达到严重阈值
        if ((cpuUsage != null && cpuUsage >= criticalThreshold) ||
                (memoryUsage != null && memoryUsage >= criticalThreshold) ||
                (diskUsage != null && diskUsage >= criticalThreshold)) {
            return SystemPerformanceLog.SystemStatus.ERROR;
        }

        // 检查是否有任何指标达到警告阈值
        if ((cpuUsage != null && cpuUsage >= warningThreshold) ||
                (memoryUsage != null && memoryUsage >= warningThreshold) ||
                (diskUsage != null && diskUsage >= warningThreshold)) {
            return SystemPerformanceLog.SystemStatus.WARNING;
        }

        return SystemPerformanceLog.SystemStatus.NORMAL;
    }
}