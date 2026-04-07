package com.wyx.device_system_back.service;

import com.wyx.device_system_back.dao.SystemConfig;
import com.wyx.device_system_back.dto.SystemConfigDTO;
import com.wyx.device_system_back.dao.SystemConfigRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;

@Service
public class SystemConfigService {

    @Autowired
    private SystemConfigRepository configRepository;

    //获取所有系统配置

    public List<SystemConfig> getAllConfigs() {
        return configRepository.findAll();
    }


    //根据分组获取配置
    public List<SystemConfig> getConfigsByGroup(String group) {
        return configRepository.findByGroup(group);
    }


    // 根据键获取配置
    public Optional<SystemConfig> getConfigByKey(String key) {
        return configRepository.findByKey(key);
    }

    //创建配置
    @Transactional
    public SystemConfig createConfig(SystemConfigDTO configDTO) {
        // 检查配置键是否已存在
        if (configRepository.existsByKey(configDTO.getConfigKey())) {
            throw new IllegalArgumentException("配置键已存在: " + configDTO.getConfigKey());
        }

        SystemConfig config = new SystemConfig();
        config.setConfigKey(configDTO.getConfigKey());
        config.setConfigValue(configDTO.getConfigValue());
        config.setConfigType(configDTO.getConfigType() != null ? configDTO.getConfigType() : "STRING");
        config.setConfigGroup(configDTO.getConfigGroup() != null ? configDTO.getConfigGroup() : "GENERAL");
        config.setDescription(configDTO.getDescription());
        config.setEditable(configDTO.getEditable() != null ? configDTO.getEditable() : true);
        config.setCreatedTime(LocalDateTime.now());
        config.setUpdatedTime(LocalDateTime.now());

        return configRepository.save(config);
    }


    //更新配置
    @Transactional
    public SystemConfig updateConfig(String key, SystemConfigDTO configDTO) {
        SystemConfig config = configRepository.findByKey(key)
                .orElseThrow(() -> new IllegalArgumentException("配置不存在: " + key));

        // 检查配置是否可编辑
        if (config.getEditable() != null && !config.getEditable()) {
            throw new IllegalArgumentException("配置项 " + key + " 不可编辑");
        }

        // 更新配置值
        if (configDTO.getConfigValue() != null) {
            config.setConfigValue(configDTO.getConfigValue());
        }

        if (configDTO.getConfigType() != null) {
            config.setConfigType(configDTO.getConfigType());
        }

        if (configDTO.getConfigGroup() != null) {
            config.setConfigGroup(configDTO.getConfigGroup());
        }

        if (configDTO.getDescription() != null) {
            config.setDescription(configDTO.getDescription());
        }

        if (configDTO.getEditable() != null) {
            config.setEditable(configDTO.getEditable());
        }

        config.setUpdatedTime(LocalDateTime.now());

        return configRepository.save(config);
    }

    //删除配置
    @Transactional
    public void deleteConfig(String key) {
        if (!configRepository.existsByKey(key)) {
            throw new IllegalArgumentException("配置不存在: " + key);
        }
        configRepository.deleteByKey(key);
    }


    //批量更新配置
    @Transactional
    public int batchUpdateConfigs(List<SystemConfigDTO> configDTOs) {
        int updatedCount = 0;

        for (SystemConfigDTO configDTO : configDTOs) {
            try {
                Optional<SystemConfig> existingConfig = configRepository.findByKey(configDTO.getConfigKey());

                if (existingConfig.isPresent()) {
                    // 更新现有配置
                    SystemConfig config = existingConfig.get();
                    if (config.getEditable() != null && !config.getEditable()) {
                        continue; // 跳过不可编辑的配置
                    }

                    if (configDTO.getConfigValue() != null) {
                        config.setConfigValue(configDTO.getConfigValue());
                        config.setUpdatedTime(LocalDateTime.now());
                        configRepository.save(config);
                        updatedCount++;
                    }
                } else if (configDTO.getConfigKey() != null && configDTO.getConfigValue() != null) {
                    // 创建新配置
                    SystemConfig newConfig = new SystemConfig();
                    newConfig.setConfigKey(configDTO.getConfigKey());
                    newConfig.setConfigValue(configDTO.getConfigValue());
                    newConfig.setConfigType(configDTO.getConfigType() != null ? configDTO.getConfigType() : "STRING");
                    newConfig.setConfigGroup(configDTO.getConfigGroup() != null ? configDTO.getConfigGroup() : "GENERAL");
                    newConfig.setDescription(configDTO.getDescription());
                    newConfig.setEditable(configDTO.getEditable() != null ? configDTO.getEditable() : true);
                    newConfig.setCreatedTime(LocalDateTime.now());
                    newConfig.setUpdatedTime(LocalDateTime.now());

                    configRepository.save(newConfig);
                    updatedCount++;
                }
            } catch (Exception e) {
                // 记录错误但继续处理其他配置
                System.err.println("更新配置 " + configDTO.getConfigKey() + " 失败: " + e.getMessage());
            }
        }

        return updatedCount;
    }

    //初始化默认配置
    @Transactional
    public int initializeDefaultConfigs() {
        System.out.println("=== 开始初始化默认配置 ===");

        // 清除可能存在的配置
        List<SystemConfig> existingConfigs = configRepository.findAll();
        System.out.println("现有配置数量: " + existingConfigs.size());

        // 创建默认配置的完整DTO（包含configKey）
        List<SystemConfigDTO> defaultConfigs = new ArrayList<>();

        // 系统维护相关配置
        defaultConfigs.add(createFullConfigDTO(
                "system.maintenance.autoBackup.enabled", "true", "BOOLEAN", "MAINTENANCE", "是否启用自动备份", true
        ));
        defaultConfigs.add(createFullConfigDTO(
                "system.maintenance.autoBackup.frequency", "weekly", "STRING", "MAINTENANCE", "自动备份频率: daily, weekly, monthly", true
        ));
        defaultConfigs.add(createFullConfigDTO(
                "system.maintenance.autoBackup.retentionDays", "30", "NUMBER", "MAINTENANCE", "备份保留天数", true
        ));
        defaultConfigs.add(createFullConfigDTO(
                "system.maintenance.logs.retentionDays", "90", "NUMBER", "MAINTENANCE", "维护日志保留天数", true
        ));
        defaultConfigs.add(createFullConfigDTO(
                "system.maintenance.performance.monitorInterval", "300", "NUMBER", "MAINTENANCE", "性能监控间隔(秒)", true
        ));
        defaultConfigs.add(createFullConfigDTO(
                "system.maintenance.cleanup.enabled", "true", "BOOLEAN", "MAINTENANCE", "是否启用自动清理", true
        ));

        // 系统监控相关配置
        defaultConfigs.add(createFullConfigDTO(
                "system.monitor.cpu.warningThreshold", "80", "NUMBER", "MONITOR", "CPU使用率警告阈值(%)", true
        ));
        defaultConfigs.add(createFullConfigDTO(
                "system.monitor.cpu.criticalThreshold", "90", "NUMBER", "MONITOR", "CPU使用率严重阈值(%)", true
        ));
        defaultConfigs.add(createFullConfigDTO(
                "system.monitor.memory.warningThreshold", "80", "NUMBER", "MONITOR", "内存使用率警告阈值(%)", true
        ));
        defaultConfigs.add(createFullConfigDTO(
                "system.monitor.memory.criticalThreshold", "90", "NUMBER", "MONITOR", "内存使用率严重阈值(%)", true
        ));

        // 备份相关配置
        defaultConfigs.add(createFullConfigDTO(
                "system.backup.location", "backups", "STRING", "BACKUP", "备份文件存储路径", true
        ));
        defaultConfigs.add(createFullConfigDTO(
                "system.backup.maxSizeMB", "1024", "NUMBER", "BACKUP", "单个备份文件最大大小(MB)", true
        ));

        // 安全相关配置
        defaultConfigs.add(createFullConfigDTO(
                "system.security.session.timeout", "1800", "NUMBER", "SECURITY", "会话超时时间(秒)", true
        ));
        defaultConfigs.add(createFullConfigDTO(
                "system.security.password.expiryDays", "90", "NUMBER", "SECURITY", "密码过期天数", true
        ));

        // 系统设置相关配置
        defaultConfigs.add(createFullConfigDTO(
                "system.settings.pagination.pageSize", "20", "NUMBER", "SETTINGS", "分页每页显示数量", true
        ));
        defaultConfigs.add(createFullConfigDTO(
                "system.settings.date.format", "yyyy-MM-dd HH:mm:ss", "STRING", "SETTINGS", "日期时间格式", true
        ));
        defaultConfigs.add(createFullConfigDTO(
                "system.settings.language", "zh-CN", "STRING", "SETTINGS", "系统语言", true
        ));

        System.out.println("准备创建 " + defaultConfigs.size() + " 个默认配置");

        // 批量创建配置
        int updatedCount = 0;
        for (SystemConfigDTO configDTO : defaultConfigs) {
            try {
                System.out.println("处理配置: " + configDTO.getConfigKey());

                Optional<SystemConfig> existingConfig = configRepository.findByKey(configDTO.getConfigKey());

                if (existingConfig.isPresent()) {
                    // 更新现有配置
                    SystemConfig config = existingConfig.get();
                    if (config.getEditable() != null && !config.getEditable()) {
                        System.out.println("配置 " + configDTO.getConfigKey() + " 不可编辑，跳过");
                        continue;
                    }

                    config.setConfigValue(configDTO.getConfigValue());
                    config.setConfigType(configDTO.getConfigType());
                    config.setConfigGroup(configDTO.getConfigGroup());
                    config.setDescription(configDTO.getDescription());
                    config.setUpdatedTime(LocalDateTime.now());

                    configRepository.save(config);
                    updatedCount++;
                    System.out.println("更新配置: " + configDTO.getConfigKey());
                } else {
                    // 创建新配置
                    SystemConfig newConfig = new SystemConfig();
                    newConfig.setConfigKey(configDTO.getConfigKey());
                    newConfig.setConfigValue(configDTO.getConfigValue());
                    newConfig.setConfigType(configDTO.getConfigType());
                    newConfig.setConfigGroup(configDTO.getConfigGroup());
                    newConfig.setDescription(configDTO.getDescription());
                    newConfig.setEditable(configDTO.getEditable());
                    newConfig.setCreatedTime(LocalDateTime.now());
                    newConfig.setUpdatedTime(LocalDateTime.now());

                    configRepository.save(newConfig);
                    updatedCount++;
                    System.out.println("创建配置: " + configDTO.getConfigKey());
                }
            } catch (Exception e) {
                System.err.println("处理配置 " + configDTO.getConfigKey() + " 失败: " + e.getMessage());
                e.printStackTrace();
            }
        }

        System.out.println("=== 初始化完成，共处理 " + updatedCount + " 个配置项 ===");
        return updatedCount;
    }

    private SystemConfigDTO createFullConfigDTO(String key, String value, String type, String group, String description, boolean editable) {
        SystemConfigDTO dto = new SystemConfigDTO();
        dto.setConfigKey(key);
        dto.setConfigValue(value);
        dto.setConfigType(type);
        dto.setConfigGroup(group);
        dto.setDescription(description);
        dto.setEditable(editable);
        return dto;
    }

    private SystemConfigDTO createConfigDTO(String value, String type, String group, String description) {
        SystemConfigDTO dto = new SystemConfigDTO();
        dto.setConfigValue(value);
        dto.setConfigType(type);
        dto.setConfigGroup(group);
        dto.setDescription(description);
        dto.setEditable(true);
        return dto;
    }

    //获取配置值
    public String getConfigValue(String key, String defaultValue) {
        return configRepository.findByKey(key)
                .map(SystemConfig::getConfigValue)
                .orElse(defaultValue);
    }


    //获取配置值并转换为整数
    public int getConfigValueAsInt(String key, int defaultValue) {
        try {
            String value = getConfigValue(key, String.valueOf(defaultValue));
            return Integer.parseInt(value);
        } catch (NumberFormatException e) {
            return defaultValue;
        }
    }

    //获取配置值并转换为布尔值
    public boolean getConfigValueAsBoolean(String key, boolean defaultValue) {
        String value = getConfigValue(key, String.valueOf(defaultValue));
        return Boolean.parseBoolean(value);
    }
}