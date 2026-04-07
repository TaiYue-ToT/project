package com.wyx.device_system_back.dao;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Repository
public class SystemConfigRepository {

    @Autowired
    private JdbcTemplate jdbcTemplate;
    //如果 ID 为空，执行 INSERT 插入新配置；如果 ID 存在，执行 UPDATE 修改现有配置
    public SystemConfig save(SystemConfig config) {
        if (config.getConfigId() == null) {
            String sql = "INSERT INTO system_config (config_key, config_value, config_type, " +
                    "config_group, description, editable, created_time, updated_time) " +
                    "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

            jdbcTemplate.update(sql,
                    config.getConfigKey(),
                    config.getConfigValue(),
                    config.getConfigType(),
                    config.getConfigGroup(),
                    config.getDescription(),
                    config.getEditable(),
                    config.getCreatedTime() != null ? java.sql.Timestamp.valueOf(config.getCreatedTime()) : null,
                    config.getUpdatedTime() != null ? java.sql.Timestamp.valueOf(config.getUpdatedTime()) : null);

            Integer generatedId = jdbcTemplate.queryForObject("SELECT LAST_INSERT_ID()", Integer.class);
            config.setConfigId(generatedId);
        } else {
            String sql = "UPDATE system_config SET config_key = ?, config_value = ?, config_type = ?, " +
                    "config_group = ?, description = ?, editable = ?, updated_time = ? " +
                    "WHERE config_id = ?";

            jdbcTemplate.update(sql,
                    config.getConfigKey(),
                    config.getConfigValue(),
                    config.getConfigType(),
                    config.getConfigGroup(),
                    config.getDescription(),
                    config.getEditable(),
                    LocalDateTime.now(),
                    config.getConfigId());
        }

        return config;
    }
    //按 ID 查询
    public Optional<SystemConfig> findById(Integer configId) {
        String sql = "SELECT * FROM system_config WHERE config_id = ?";
        try {
            SystemConfig config = jdbcTemplate.queryForObject(sql, (rs, rowNum) -> {
                SystemConfig c = new SystemConfig();
                c.setConfigId(rs.getInt("config_id"));
                c.setConfigKey(rs.getString("config_key"));
                c.setConfigValue(rs.getString("config_value"));
                c.setConfigType(rs.getString("config_type"));
                c.setConfigGroup(rs.getString("config_group"));
                c.setDescription(rs.getString("description"));
                c.setEditable(rs.getBoolean("editable"));

                if (rs.getTimestamp("created_time") != null) {
                    c.setCreatedTime(rs.getTimestamp("created_time").toLocalDateTime());
                }

                if (rs.getTimestamp("updated_time") != null) {
                    c.setUpdatedTime(rs.getTimestamp("updated_time").toLocalDateTime());
                }

                return c;
            }, configId);
            return Optional.ofNullable(config);
        } catch (Exception e) {
            return Optional.empty();
        }
    }
    //按键名查询
    public Optional<SystemConfig> findByKey(String configKey) {
        String sql = "SELECT * FROM system_config WHERE config_key = ?";
        try {
            SystemConfig config = jdbcTemplate.queryForObject(sql, (rs, rowNum) -> {
                SystemConfig c = new SystemConfig();
                c.setConfigId(rs.getInt("config_id"));
                c.setConfigKey(rs.getString("config_key"));
                c.setConfigValue(rs.getString("config_value"));
                c.setConfigType(rs.getString("config_type"));
                c.setConfigGroup(rs.getString("config_group"));
                c.setDescription(rs.getString("description"));
                c.setEditable(rs.getBoolean("editable"));

                if (rs.getTimestamp("created_time") != null) {
                    c.setCreatedTime(rs.getTimestamp("created_time").toLocalDateTime());
                }

                if (rs.getTimestamp("updated_time") != null) {
                    c.setUpdatedTime(rs.getTimestamp("updated_time").toLocalDateTime());
                }

                return c;
            }, configKey);
            return Optional.ofNullable(config);
        } catch (Exception e) {
            return Optional.empty();
        }
    }
    //获取全部配置 按“配置组”和“键名”排序返回所有设置，常用于后台系统的“配置管理”页面展示
    public List<SystemConfig> findAll() {
        String sql = "SELECT * FROM system_config ORDER BY config_group, config_key";
        return jdbcTemplate.query(sql, (rs, rowNum) -> {
            SystemConfig config = new SystemConfig();
            config.setConfigId(rs.getInt("config_id"));
            config.setConfigKey(rs.getString("config_key"));
            config.setConfigValue(rs.getString("config_value"));
            config.setConfigType(rs.getString("config_type"));
            config.setConfigGroup(rs.getString("config_group"));
            config.setDescription(rs.getString("description"));
            config.setEditable(rs.getBoolean("editable"));

            if (rs.getTimestamp("created_time") != null) {
                config.setCreatedTime(rs.getTimestamp("created_time").toLocalDateTime());
            }

            if (rs.getTimestamp("updated_time") != null) {
                config.setUpdatedTime(rs.getTimestamp("updated_time").toLocalDateTime());
            }

            return config;
        });
    }
    //将配置分类，方便在不同的管理模块中按需加载。
    public List<SystemConfig> findByGroup(String configGroup) {
        String sql = "SELECT * FROM system_config WHERE config_group = ? ORDER BY config_key";
        return jdbcTemplate.query(sql, (rs, rowNum) -> {
            SystemConfig config = new SystemConfig();
            config.setConfigId(rs.getInt("config_id"));
            config.setConfigKey(rs.getString("config_key"));
            config.setConfigValue(rs.getString("config_value"));
            config.setConfigType(rs.getString("config_type"));
            config.setConfigGroup(rs.getString("config_group"));
            config.setDescription(rs.getString("description"));
            config.setEditable(rs.getBoolean("editable"));

            if (rs.getTimestamp("created_time") != null) {
                config.setCreatedTime(rs.getTimestamp("created_time").toLocalDateTime());
            }

            if (rs.getTimestamp("updated_time") != null) {
                config.setUpdatedTime(rs.getTimestamp("updated_time").toLocalDateTime());
            }

            return config;
        }, configGroup);
    }
    //在新增配置前检查 Key 是否已存在，保证系统配置键的唯一性
    public boolean existsByKey(String configKey) {
        String sql = "SELECT COUNT(*) FROM system_config WHERE config_key = ?";
        Integer count = jdbcTemplate.queryForObject(sql, Integer.class, configKey);
        return count != null && count > 0;
    }
    //按 ID 删除
    public void deleteById(Integer configId) {
        String sql = "DELETE FROM system_config WHERE config_id = ?";
        jdbcTemplate.update(sql, configId);
    }
    //按键名删除
    public void deleteByKey(String configKey) {
        String sql = "DELETE FROM system_config WHERE config_key = ?";
        jdbcTemplate.update(sql, configKey);
    }
    //映射表导出
    //将所有“可编辑”的配置转成 Map<String, String> 格式。
    public Map<String, String> getAllConfigAsMap() {
        String sql = "SELECT config_key, config_value FROM system_config WHERE editable = true";
        return jdbcTemplate.query(sql, (ResultSet rs) -> {
            Map<String, String> configMap = new HashMap<>();
            while (rs.next()) {
                configMap.put(rs.getString("config_key"), rs.getString("config_value"));
            }
            return configMap;
        });
    }
    //快速更新值：仅修改配置的具体数值
    public int updateConfigValue(String configKey, String configValue) {
        String sql = "UPDATE system_config SET config_value = ?, updated_time = ? WHERE config_key = ? AND editable = true";
        return jdbcTemplate.update(sql, configValue, LocalDateTime.now(), configKey);
    }
}