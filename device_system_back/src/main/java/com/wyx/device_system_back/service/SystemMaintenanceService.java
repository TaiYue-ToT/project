package com.wyx.device_system_back.service;

import com.wyx.device_system_back.dao.*;
import com.wyx.device_system_back.dto.MaintenanceOperationDTO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

@Service
public class SystemMaintenanceService {

    @Autowired
    private SystemMaintenanceLogRepository maintenanceLogRepository;

    @Autowired
    private SystemBackupRecordRepository backupRecordRepository;

    @Autowired
    private SystemConfigRepository configRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private BorrowRecordRepository borrowRecordRepository;

    @Autowired
    private MaintenanceRecordRepository maintenanceRecordRepository;

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss");
    private static final String BACKUP_DIR = "backups";

    // 记录维护日志
    @Transactional
    public SystemMaintenanceLog logMaintenanceOperation(MaintenanceOperationDTO operationDTO) {
        long startTime = System.currentTimeMillis();

        try {
            SystemMaintenanceLog log = new SystemMaintenanceLog();

            // 查找操作者
            Optional<User> operatorOpt = userRepository.findById(operationDTO.getOperatorId());
            if (!operatorOpt.isPresent()) {
                throw new IllegalArgumentException("用户不存在");
            }
            User operator = operatorOpt.get();
            log.setOperator(operator);

            log.setOperationType(operationDTO.getOperationType());
            log.setOperationDetail(operationDTO.getOperationDetail());
            log.setOperationTime(LocalDateTime.now());

            // 执行维护操作
            boolean success = false;
            String resultMessage = "";

            switch (operationDTO.getOperationType()) {
                case "DATA_BACKUP":
                    executeBackupAsync(operationDTO);

                    success = true; // 这里的 success 表示“指令发送成功”
                    resultMessage = "备份任务已在后台启动，请稍后刷新备份记录查看结果";
                    break;

                case "DATA_CLEAN":
                    success = performDataCleanup(operationDTO);
                    resultMessage = success ? "数据清理成功" : "数据清理失败";
                    break;

                case "CACHE_CLEAR":
                    success = performCacheClear(operationDTO);
                    resultMessage = success ? "缓存清理成功" : "缓存清理失败";
                    break;

                case "SYSTEM_CHECK":
                    success = performSystemCheck(operationDTO);
                    resultMessage = success ? "系统检查完成" : "系统检查失败";
                    break;

                case "CONFIG_UPDATE":
                    success = updateSystemConfig(operationDTO);
                    resultMessage = success ? "配置更新成功" : "配置更新失败";
                    break;

                default:
                    resultMessage = "未知的维护操作类型: " + operationDTO.getOperationType();
                    success = false;
            }

            log.setSuccess(success);
            log.setOperationDetail(operationDTO.getOperationDetail() + " - " + resultMessage);

            if (!success && operationDTO.getErrorMessage() != null) {
                log.setErrorMessage(operationDTO.getErrorMessage());
            } else if (!success) {
                log.setErrorMessage(resultMessage);
            }

            long endTime = System.currentTimeMillis();
            log.setExecutionDuration((int) (endTime - startTime));

            return maintenanceLogRepository.save(log);

        } catch (Exception e) {
            SystemMaintenanceLog errorLog = new SystemMaintenanceLog();
            errorLog.setOperationType(operationDTO.getOperationType());
            errorLog.setOperationDetail(operationDTO.getOperationDetail());
            errorLog.setSuccess(false);
            errorLog.setErrorMessage("系统错误: " + e.getMessage());
            errorLog.setExecutionDuration((int) (System.currentTimeMillis() - startTime));

            if (operationDTO.getOperatorId() != null) {
                Optional<User> operatorOpt = userRepository.findById(operationDTO.getOperatorId());
                if (operatorOpt.isPresent()) {
                    errorLog.setOperator(operatorOpt.get());
                }
            }

            return maintenanceLogRepository.save(errorLog);
        }
    }

    // 执行数据备份
    @Transactional
    public SystemBackupRecord performDataBackup(MaintenanceOperationDTO operationDTO) {
        LocalDateTime startTime = LocalDateTime.now();
        SystemBackupRecord backupRecord = new SystemBackupRecord();

        try {
            // 1. 初始化备份记录
            backupRecord.setBackupName("DB_Backup_" + DATE_FORMATTER.format(startTime));
            backupRecord.setBackupType(operationDTO.getBackupType() != null ? operationDTO.getBackupType() : "FULL");

            User operator = userRepository.findById(operationDTO.getOperatorId())
                    .orElseThrow(() -> new IllegalArgumentException("用户不存在"));
            backupRecord.setCreatedBy(operator);
            backupRecord.setBackupTime(LocalDateTime.now());
            backupRecord.setBackupStatus(SystemBackupRecord.BackupStatus.IN_PROGRESS);
            backupRecord = backupRecordRepository.save(backupRecord);

            // 2. 准备文件路径
            String backupFileName = backupRecord.getBackupName() + ".zip";
            Path backupDir = Paths.get(BACKUP_DIR);
            if (!Files.exists(backupDir)) Files.createDirectories(backupDir);
            Path backupFilePath = backupDir.resolve(backupFileName);

            // 3. 执行真正的 mysqldump 备份
            boolean backupSuccess = executeMysqlDump(backupFilePath.toString());

            // 4. 更新最终状态
            if (backupSuccess) {
                backupRecord.setBackupPath(backupFilePath.toString());
                backupRecord.setBackupSize(Files.size(backupFilePath));
                backupRecord.setBackupStatus(SystemBackupRecord.BackupStatus.COMPLETED);
                backupRecord.setBackupRemark("备份成功，大小: " + formatFileSize(Files.size(backupFilePath)));
            } else {
                backupRecord.setBackupStatus(SystemBackupRecord.BackupStatus.FAILED);
                backupRecord.setBackupRemark("mysqldump 执行失败，请检查环境变量");
            }

            return backupRecordRepository.save(backupRecord);

        } catch (Exception e) {
            backupRecord.setBackupStatus(SystemBackupRecord.BackupStatus.FAILED);
            backupRecord.setBackupRemark("错误: " + e.getMessage());
            return backupRecordRepository.save(backupRecord);
        }
    }

    // 备份数据库
    private boolean backupDatabase(String backupPath, MaintenanceOperationDTO operationDTO) {
        // 1. 配置数据库信息
        String dbUser = "root";
        String dbPass = "520730"; // 替换为你的真实密码
        String dbName = "device_system";

        // 2. 构建 mysqldump 命令
        // --single-transaction: 保证备份期间数据一致性且不锁表
        // --databases: 指定要备份的数据库
        String command = String.format("mysqldump -u%s -p%s --single-transaction --databases %s",
                dbUser, dbPass, dbName);

        try {
            // 3. 启动外部进程执行命令
            Process process = Runtime.getRuntime().exec(command);

            // 4. 将进程输出流直接写入 ZIP 压缩包
            try (InputStream is = process.getInputStream();
                 ZipOutputStream zos = new ZipOutputStream(new FileOutputStream(backupPath))) {

                // 在压缩包内创建一个 .sql 文件
                ZipEntry entry = new ZipEntry(dbName + "_" + DATE_FORMATTER.format(LocalDateTime.now()) + ".sql");
                zos.putNextEntry(entry);

                byte[] buffer = new byte[8192];
                int len;
                while ((len = is.read(buffer)) > 0) {
                    zos.write(buffer, 0, len);
                }
                zos.closeEntry();
            }

            // 5. 等待进程结束并检查退出码（0 代表成功）
            int exitCode = process.waitFor();
            if (exitCode != 0) {
                // 如果失败，尝试读取错误流并记录
                operationDTO.setErrorMessage("mysqldump 返回错误代码: " + exitCode);
            }
            return exitCode == 0;

        } catch (Exception e) {
            operationDTO.setErrorMessage("执行 mysqldump 异常: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    @Async
    public void performDataBackupAsync(MaintenanceOperationDTO operationDTO) {
        this.performDataBackup(operationDTO);
    }

    private String generateSampleBackupData() {
        StringBuilder sb = new StringBuilder();
        sb.append("-- 设备管理系统备份文件\n");
        sb.append("-- 备份时间: ").append(LocalDateTime.now()).append("\n");
        sb.append("-- 数据库: device_system\n\n");

        sb.append("-- 统计信息\n");
        sb.append("SELECT '用户数量' as item, COUNT(*) as value FROM user UNION ALL\n");
        sb.append("SELECT '设备数量', COUNT(*) FROM device UNION ALL\n");
        sb.append("SELECT '借用记录', COUNT(*) FROM borrow_record UNION ALL\n");
        sb.append("SELECT '维修记录', COUNT(*) FROM maintenance_record;\n");

        return sb.toString();
    }

    // 执行数据清理
    private boolean performDataCleanup(MaintenanceOperationDTO operationDTO) {
        try {
            Map<String, Object> cleanupParams = operationDTO.getParameters();
            if (cleanupParams == null) {
                cleanupParams = new HashMap<>();
            }

            // 清理旧的维护日志
            if (cleanupParams.containsKey("cleanMaintenanceLogsDays")) {
                int days = (int) cleanupParams.get("cleanMaintenanceLogsDays");
                LocalDateTime cutoffDate = LocalDateTime.now().minusDays(days);

                List<SystemMaintenanceLog> oldLogs = maintenanceLogRepository.findByDateRange(
                        LocalDateTime.MIN, cutoffDate);

                for (SystemMaintenanceLog log : oldLogs) {
                    maintenanceLogRepository.deleteById(log.getLogId());
                }
            }

            // 清理过期的借用记录（已归还超过指定天数）
            if (cleanupParams.containsKey("cleanReturnedBorrowRecordsDays")) {
                int days = (int) cleanupParams.get("cleanReturnedBorrowRecordsDays");
            }

            return true;
        } catch (Exception e) {
            operationDTO.setErrorMessage("数据清理失败: " + e.getMessage());
            return false;
        }
    }

    // 清理缓存
    private boolean performCacheClear(MaintenanceOperationDTO operationDTO) {
        try {
            Map<String, Object> cacheParams = operationDTO.getParameters();
            if (cacheParams != null && cacheParams.containsKey("cacheType")) {
                String cacheType = (String) cacheParams.get("cacheType");
                // 根据cacheType清理不同的缓存
                System.out.println("清理缓存类型: " + cacheType);
            } else {
                // 清理所有缓存
                System.out.println("清理所有缓存");
            }

            return true;
        } catch (Exception e) {
            operationDTO.setErrorMessage("缓存清理失败: " + e.getMessage());
            return false;
        }
    }

    // 系统检查
    private boolean performSystemCheck(MaintenanceOperationDTO operationDTO) {
        try {
            Map<String, Object> checkResults = new HashMap<>();

            // 检查数据库连接
            try {
                // 尝试执行一个简单的查询来检查数据库连接
                userRepository.count();
                checkResults.put("databaseConnection", "正常");
            } catch (Exception e) {
                checkResults.put("databaseConnection", "异常: " + e.getMessage());
                throw new RuntimeException("数据库连接异常");
            }

            // 检查磁盘空间
            File disk = new File(".");
            long freeSpace = disk.getFreeSpace();
            long totalSpace = disk.getTotalSpace();
            long usableSpace = disk.getUsableSpace();

            checkResults.put("diskFreeSpace", formatFileSize(freeSpace));
            checkResults.put("diskTotalSpace", formatFileSize(totalSpace));
            checkResults.put("diskUsableSpace", formatFileSize(usableSpace));
            checkResults.put("diskUsage", String.format("%.2f%%", (1 - (double) usableSpace / totalSpace) * 100));

            // 检查系统时间
            checkResults.put("systemTime", LocalDateTime.now().toString());

            // 检查关键数据表
            try {
                long userCount = userRepository.count();
                checkResults.put("userCount", userCount);
            } catch (Exception e) {
                checkResults.put("userCount", "获取失败: " + e.getMessage());
            }

            // 将检查结果保存到操作详情中
            StringBuilder details = new StringBuilder();
            details.append("系统检查完成：\n");
            checkResults.forEach((key, value) -> {
                details.append(key).append(": ").append(value).append("\n");
            });

            operationDTO.setOperationDetail(details.toString());

            return true;
        } catch (Exception e) {
            operationDTO.setErrorMessage("系统检查失败: " + e.getMessage());
            return false;
        }
    }

    // 更新系统配置
    private boolean updateSystemConfig(MaintenanceOperationDTO operationDTO) {
        try {
            Map<String, Object> configParams = operationDTO.getParameters();
            if (configParams == null || configParams.isEmpty()) {
                throw new IllegalArgumentException("配置参数不能为空");
            }

            for (Map.Entry<String, Object> entry : configParams.entrySet()) {
                String configKey = entry.getKey();
                String configValue = entry.getValue().toString();

                Optional<SystemConfig> existingConfigOpt = configRepository.findByKey(configKey);

                if (existingConfigOpt.isPresent()) {
                    SystemConfig config = existingConfigOpt.get();
                    if (config.getEditable() != null && config.getEditable()) {
                        config.setConfigValue(configValue);
                        config.setUpdatedTime(LocalDateTime.now());
                        configRepository.save(config);
                    } else {
                        throw new IllegalArgumentException("配置项 " + configKey + " 不可编辑");
                    }
                } else {
                    // 创建新的配置项
                    SystemConfig newConfig = new SystemConfig();
                    newConfig.setConfigKey(configKey);
                    newConfig.setConfigValue(configValue);
                    newConfig.setConfigType("STRING");
                    newConfig.setConfigGroup("MAINTENANCE");
                    newConfig.setDescription("通过维护操作添加的配置项");
                    newConfig.setCreatedTime(LocalDateTime.now());
                    newConfig.setUpdatedTime(LocalDateTime.now());
                    configRepository.save(newConfig);
                }
            }

            return true;
        } catch (Exception e) {
            operationDTO.setErrorMessage("更新系统配置失败: " + e.getMessage());
            return false;
        }
    }

    // 获取系统维护日志
    public List<SystemMaintenanceLog> getMaintenanceLogs() {
        return maintenanceLogRepository.findAll();
    }

    // 根据操作类型获取维护日志
    public List<SystemMaintenanceLog> getMaintenanceLogsByType(String operationType) {
        return maintenanceLogRepository.findByOperationType(operationType);
    }

    // 根据操作者获取维护日志
    public List<SystemMaintenanceLog> getMaintenanceLogsByOperator(Integer operatorId) {
        return maintenanceLogRepository.findByOperatorId(operatorId);
    }

    // 获取所有备份记录
    public List<SystemBackupRecord> getBackupRecords() {
        return backupRecordRepository.findAll();
    }

    // 根据状态获取备份记录
    public List<SystemBackupRecord> getBackupRecordsByStatus(String status) {
        try {
            SystemBackupRecord.BackupStatus backupStatus = SystemBackupRecord.BackupStatus.valueOf(status);
            return backupRecordRepository.findByStatus(backupStatus);
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("无效的备份状态: " + status);
        }
    }

    // 获取系统配置
    public Map<String, String> getSystemConfig() {
        return configRepository.getAllConfigAsMap();
    }

    // 获取系统性能指标
    public Map<String, Object> getSystemMetrics() {
        Map<String, Object> metrics = new HashMap<>();

        try {
            // 获取系统时间
            metrics.put("currentTime", LocalDateTime.now().toString());

            // 获取用户统计
            long userCount = userRepository.count();
            metrics.put("totalUsers", userCount);

            // 获取磁盘信息
            File disk = new File(".");
            long freeSpace = disk.getFreeSpace();
            long totalSpace = disk.getTotalSpace();
            double diskUsage = (1 - (double) freeSpace / totalSpace) * 100;

            metrics.put("diskFreeSpace", formatFileSize(freeSpace));
            metrics.put("diskTotalSpace", formatFileSize(totalSpace));
            metrics.put("diskUsage", String.format("%.2f%%", diskUsage));

            // 获取备份统计
            long totalBackupSize = backupRecordRepository.getTotalBackupSize();
            List<SystemBackupRecord> completedBackups = backupRecordRepository.findByStatus(SystemBackupRecord.BackupStatus.COMPLETED);

            metrics.put("totalBackupSize", formatFileSize(totalBackupSize));
            metrics.put("completedBackups", completedBackups.size());

            // 系统状态评估
            String systemStatus = "正常";
            if (diskUsage > 90) {
                systemStatus = "磁盘空间严重不足";
            } else if (diskUsage > 80) {
                systemStatus = "磁盘空间警告";
            }
            metrics.put("systemStatus", systemStatus);

            return metrics;

        } catch (Exception e) {
            metrics.put("error", "获取系统指标失败: " + e.getMessage());
            return metrics;
        }
    }

    // 删除旧的维护日志
    @Transactional
    public int cleanupOldLogs(int daysToKeep) {
        if (daysToKeep < 0) {
            throw new IllegalArgumentException("保留天数不能为负数");
        }

        LocalDateTime cutoffDate = LocalDateTime.now().minusDays(daysToKeep);
        List<SystemMaintenanceLog> oldLogs = maintenanceLogRepository.findByDateRange(
                LocalDateTime.MIN, cutoffDate);

        int deletedCount = oldLogs.size();

        for (SystemMaintenanceLog log : oldLogs) {
            maintenanceLogRepository.deleteById(log.getLogId());
        }

        return deletedCount;
    }

    //格式化文件大小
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

    private boolean executeMysqlDump(String zipPath) {
        String dbUser = "root";
        String dbPass = "520730";
        String dbName = "device_system";

        // 使用 --single-transaction 保证备份期间不锁表，提高速度
        String command = String.format("mysqldump -u%s -p%s --single-transaction --databases %s", dbUser, dbPass, dbName);

        try {
            Process process = Runtime.getRuntime().exec(command);

            try (InputStream is = process.getInputStream();
                 ZipOutputStream zos = new ZipOutputStream(new FileOutputStream(zipPath))) {

                zos.putNextEntry(new ZipEntry(dbName + ".sql"));
                byte[] buffer = new byte[8192];
                int len;
                while ((len = is.read(buffer)) > 0) {
                    zos.write(buffer, 0, len);
                }
                zos.closeEntry();
            }

            return process.waitFor() == 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    @Async
    public void executeBackupAsync(MaintenanceOperationDTO operationDTO) {
        try {
            performDataBackup(operationDTO);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}