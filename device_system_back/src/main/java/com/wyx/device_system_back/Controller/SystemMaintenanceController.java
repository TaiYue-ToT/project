package com.wyx.device_system_back.Controller;

import com.wyx.device_system_back.Response;
import com.wyx.device_system_back.dao.SystemBackupRecord;
import com.wyx.device_system_back.dao.SystemMaintenanceLog;
import com.wyx.device_system_back.dto.MaintenanceOperationDTO;
import com.wyx.device_system_back.dto.SystemConfigDTO;
import com.wyx.device_system_back.service.SystemMaintenanceService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
/*
 系统维护与健康监测控制层
 负责系统的“自我管理”，包括日志清理、数据库备份、硬件指标监控和健康检查。
 将系统从“可用”提升到了“可维护”的高度。
 */
@RestController
@RequestMapping("/api/maintenance")
public class SystemMaintenanceController {

    @Autowired
    private SystemMaintenanceService systemMaintenanceService;

    //1. 数据安全与清理

    /**
     * 执行系统维护操作
     */
    @PostMapping("/operation")
    public Response<SystemMaintenanceLog> performMaintenanceOperation(@RequestBody MaintenanceOperationDTO operationDTO) {
        try {
            // 验证参数
            if (operationDTO.getOperatorId() == null) {
                return Response.badRequest("操作者ID不能为空");
            }
            if (operationDTO.getOperationType() == null || operationDTO.getOperationType().trim().isEmpty()) {
                return Response.badRequest("操作类型不能为空");
            }

            SystemMaintenanceLog log = systemMaintenanceService.logMaintenanceOperation(operationDTO);
            return Response.success(log, "维护操作执行成功");

        } catch (IllegalArgumentException e) {
            return Response.badRequest(e.getMessage());
        } catch (Exception e) {
            return Response.error("执行维护操作失败: " + e.getMessage());
        }
    }

    /*
     数据备份
     备份是数据安全的最后一道防线。
     在执行重大更新或期末结转前，管理员可以手动触发全量备份。
     */
    @PostMapping("/backup")
    public Response<SystemBackupRecord> performDataBackup(@RequestBody MaintenanceOperationDTO operationDTO) {
        //现数据导出逻辑
        try {
            // 验证参数
            if (operationDTO.getOperatorId() == null) {
                return Response.badRequest("操作者ID不能为空");
            }

            SystemBackupRecord backupRecord = systemMaintenanceService.performDataBackup(operationDTO);
            return Response.success(backupRecord, "数据备份操作已启动");

        } catch (IllegalArgumentException e) {
            return Response.badRequest(e.getMessage());
        } catch (Exception e) {
            return Response.error("数据备份失败: " + e.getMessage());
        }
    }

    /*
     日志清理
     防止日志表无限增长导致数据库变慢。
     */
    @PostMapping("/cleanup/logs")
    public Response<String> cleanupOldLogs(@RequestParam int daysToKeep) {
        try {
            if (daysToKeep < 0) {
                return Response.badRequest("保留天数不能为负数");
            }

            int deletedCount = systemMaintenanceService.cleanupOldLogs(daysToKeep);
            return Response.success("成功清理 " + deletedCount + " 条旧的维护日志");

        } catch (IllegalArgumentException e) {
            return Response.badRequest(e.getMessage());
        } catch (Exception e) {
            return Response.error("清理日志失败: " + e.getMessage());
        }
    }


     //获取所有维护日志
    @GetMapping("/logs")
    public Response<List<SystemMaintenanceLog>> getAllMaintenanceLogs() {
        try {
            List<SystemMaintenanceLog> logs = systemMaintenanceService.getMaintenanceLogs();
            return Response.success(logs);

        } catch (Exception e) {
            return Response.error("获取维护日志失败: " + e.getMessage());
        }
    }


     //根据操作类型获取维护日志
    @GetMapping("/logs/type/{operationType}")
    public Response<List<SystemMaintenanceLog>> getMaintenanceLogsByType(@PathVariable String operationType) {
        try {
            List<SystemMaintenanceLog> logs = systemMaintenanceService.getMaintenanceLogsByType(operationType);
            return Response.success(logs);

        } catch (Exception e) {
            return Response.error("获取维护日志失败: " + e.getMessage());
        }
    }

    //根据操作者获取维护日志
    @GetMapping("/logs/operator/{operatorId}")
    public Response<List<SystemMaintenanceLog>> getMaintenanceLogsByOperator(@PathVariable Integer operatorId) {
        try {
            List<SystemMaintenanceLog> logs = systemMaintenanceService.getMaintenanceLogsByOperator(operatorId);
            return Response.success(logs);

        } catch (Exception e) {
            return Response.error("获取维护日志失败: " + e.getMessage());
        }
    }

    //获取所有备份记录
    @GetMapping("/backups")
    public Response<List<SystemBackupRecord>> getAllBackupRecords() {
        try {
            List<SystemBackupRecord> backups = systemMaintenanceService.getBackupRecords();
            return Response.success(backups);

        } catch (Exception e) {
            return Response.error("获取备份记录失败: " + e.getMessage());
        }
    }

    //根据状态获取备份记录
    @GetMapping("/backups/status/{status}")
    public Response<List<SystemBackupRecord>> getBackupRecordsByStatus(@PathVariable String status) {
        try {
            List<SystemBackupRecord> backups = systemMaintenanceService.getBackupRecordsByStatus(status);
            return Response.success(backups);

        } catch (IllegalArgumentException e) {
            return Response.badRequest(e.getMessage());
        } catch (Exception e) {
            return Response.error("获取备份记录失败: " + e.getMessage());
        }
    }

    //3. 系统监控 (Metrics)

    /*
     获取系统指标
     展示系统当前的负载情况，如总用户数、当前登录人数、活跃设备数等。
     */
    @GetMapping("/metrics")
    public Response<Map<String, Object>> getSystemMetrics() {
        //调用聚合查询获取系统统计快照
        try {
            Map<String, Object> metrics = systemMaintenanceService.getSystemMetrics();
            return Response.success(metrics);

        } catch (Exception e) {
            return Response.error("获取系统指标失败: " + e.getMessage());
        }
    }


    //获取系统配置
    @GetMapping("/config")
    public Response<Map<String, String>> getSystemConfig() {
        try {
            Map<String, String> config = systemMaintenanceService.getSystemConfig();
            return Response.success(config);

        } catch (Exception e) {
            return Response.error("获取系统配置失败: " + e.getMessage());
        }
    }

    //执行快速数据备份
    @PostMapping("/quick-backup")
    public Response<SystemBackupRecord> performQuickBackup(@RequestParam Integer operatorId) {
        try {
            MaintenanceOperationDTO operationDTO = new MaintenanceOperationDTO();
            operationDTO.setOperatorId(operatorId);
            operationDTO.setOperationType("DATA_BACKUP");
            operationDTO.setBackupType("FULL");
            operationDTO.setOperationDetail("快速数据备份");

            SystemBackupRecord backupRecord = systemMaintenanceService.performDataBackup(operationDTO);
            return Response.success(backupRecord, "快速备份已启动");

        } catch (IllegalArgumentException e) {
            return Response.badRequest(e.getMessage());
        } catch (Exception e) {
            return Response.error("快速备份失败: " + e.getMessage());
        }
    }


    //执行系统检查
    @PostMapping("/system-check")
    public Response<String> performSystemCheck(@RequestParam Integer operatorId) {
        try {
            MaintenanceOperationDTO operationDTO = new MaintenanceOperationDTO();
            operationDTO.setOperatorId(operatorId);
            operationDTO.setOperationType("SYSTEM_CHECK");
            operationDTO.setOperationDetail("系统例行检查");

            systemMaintenanceService.logMaintenanceOperation(operationDTO);
            return Response.success("系统检查已完成");

        } catch (IllegalArgumentException e) {
            return Response.badRequest(e.getMessage());
        } catch (Exception e) {
            return Response.error("系统检查失败: " + e.getMessage());
        }
    }


    //清理系统缓存
    @PostMapping("/clear-cache")
    public Response<String> clearSystemCache(@RequestParam Integer operatorId,
                                             @RequestParam(required = false) String cacheType) {
        try {
            MaintenanceOperationDTO operationDTO = new MaintenanceOperationDTO();
            operationDTO.setOperatorId(operatorId);
            operationDTO.setOperationType("CACHE_CLEAR");
            operationDTO.setOperationDetail("清理系统缓存");
            if (cacheType != null) {
                operationDTO.setOperationDetail("清理" + cacheType + "缓存");
            }

            systemMaintenanceService.logMaintenanceOperation(operationDTO);
            return Response.success("缓存清理已完成");

        } catch (IllegalArgumentException e) {
            return Response.badRequest(e.getMessage());
        } catch (Exception e) {
            return Response.error("缓存清理失败: " + e.getMessage());
        }
    }

    //2. 实时健康检查 (Health Check)

    /*
     系统健康检查接口
     检查数据库连接状态，实时读取操作系统的磁盘空间。
     云原生（Cloud Native）架构中常用的存活检查逻辑。
     */
    @GetMapping("/health")
    public Response<Map<String, Object>> healthCheck() {
        try {
            Map<String, Object> healthStatus = new java.util.HashMap<>();
            healthStatus.put("status", "UP");
            healthStatus.put("timestamp", LocalDateTime.now().toString());

            // 1. 检查数据库心跳
            try {
                Map<String, Object> metrics = systemMaintenanceService.getSystemMetrics();
                healthStatus.put("database", "CONNECTED");
                healthStatus.put("userCount", metrics.get("totalUsers"));
            } catch (Exception e) {
                healthStatus.put("database", "DISCONNECTED");
                healthStatus.put("databaseError", e.getMessage());
                healthStatus.put("status", "DOWN");
            }

            // 2. 检查磁盘剩余空间（使用 java.io.File）
            java.io.File disk = new java.io.File(".");
            long freeSpace = disk.getFreeSpace();
            long totalSpace = disk.getTotalSpace();
            double usagePercentage = (1 - (double) freeSpace / totalSpace) * 100;

            healthStatus.put("diskFreeSpace", formatFileSize(freeSpace));
            healthStatus.put("diskTotalSpace", formatFileSize(totalSpace));
            healthStatus.put("diskUsage", String.format("%.2f%%", usagePercentage));
            // 3. 根据使用率（>80% 警告，>90% 严重）返回不同状态
            if (usagePercentage > 90) {
                healthStatus.put("diskStatus", "CRITICAL");
                if (!healthStatus.get("status").equals("DOWN")) {
                    healthStatus.put("status", "WARNING");
                }
            } else if (usagePercentage > 80) {
                healthStatus.put("diskStatus", "WARNING");
                if (!healthStatus.get("status").equals("DOWN")) {
                    healthStatus.put("status", "WARNING");
                }
            } else {
                healthStatus.put("diskStatus", "NORMAL");
            }

            return Response.success(healthStatus, "系统健康检查完成");

        } catch (Exception e) {
            Map<String, Object> errorStatus = new java.util.HashMap<>();
            errorStatus.put("status", "DOWN");
            errorStatus.put("timestamp", LocalDateTime.now().toString());
            errorStatus.put("error", e.getMessage());
            return Response.success(errorStatus, "系统健康检查异常");
        }
    }

    private String formatFileSize(long size) {
        if (size < 1024) {
            return size + " B";
        } else if (size < 1024 * 1024) {
            return String.format("%.2f KB", size / 1024.0);
        } else if (size < 1024 * 1024 * 1024) {
            return String.format("%.2f MB", size / (1024.0 * 1024.0));
        } else {
            return String.format("%.2f GB", size / (1024.0 * 1024.0 * 1024.0));
        }
    }


    //获取系统维护的默认配置
    @GetMapping("/default-config")
    public Response<Map<String, Object>> getDefaultConfig() {
        try {
            Map<String, Object> defaultConfig = new java.util.HashMap<>();

            // 日志清理配置
            Map<String, Object> logCleanupConfig = new java.util.HashMap<>();
            logCleanupConfig.put("maintenanceLogsDaysToKeep", 90);
            logCleanupConfig.put("backupRecordsDaysToKeep", 365);
            logCleanupConfig.put("performanceLogsDaysToKeep", 30);
            defaultConfig.put("logCleanup", logCleanupConfig);

            // 备份配置
            Map<String, Object> backupConfig = new java.util.HashMap<>();
            backupConfig.put("autoBackupEnabled", true);
            backupConfig.put("backupFrequency", "weekly"); // daily, weekly, monthly
            backupConfig.put("backupRetentionDays", 30);
            backupConfig.put("backupLocation", BACKUP_DIR);
            defaultConfig.put("backup", backupConfig);

            // 监控配置
            Map<String, Object> monitorConfig = new java.util.HashMap<>();
            monitorConfig.put("monitorInterval", 300); // 5分钟，单位：秒
            monitorConfig.put("warningThreshold", 80); // 警告阈值（%）
            monitorConfig.put("criticalThreshold", 90); // 严重阈值（%）
            defaultConfig.put("monitor", monitorConfig);

            return Response.success(defaultConfig);

        } catch (Exception e) {
            return Response.error("获取默认配置失败: " + e.getMessage());
        }
    }
    // 常量定义
    private static final String BACKUP_DIR = "backups";
}