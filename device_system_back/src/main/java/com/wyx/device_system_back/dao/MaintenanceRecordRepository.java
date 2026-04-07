package com.wyx.device_system_back.dao;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Repository
public class MaintenanceRecordRepository {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    // 将 SQL 查询出的扁平化数据行（含设备名、报修人名）装配成 MaintenanceRecord 对象
    private final RowMapper<MaintenanceRecord> maintenanceRecordRowMapper = new RowMapper<MaintenanceRecord>() {
        @Override
        public MaintenanceRecord mapRow(ResultSet rs, int rowNum) throws SQLException {
            MaintenanceRecord record = new MaintenanceRecord();

            // 设置基础字段
            record.setMaintenanceId(rs.getObject("maintenance_id", Long.class));
            record.setFaultDescription(rs.getString("fault_description"));
            record.setMaintenanceResult(rs.getString("maintenance_result"));
            record.setCost(rs.getBigDecimal("cost"));
            record.setMaintenancePerson(rs.getString("maintenance_person"));
            record.setContactInfo(rs.getString("contact_info"));

            // 设置时间字段
            java.sql.Timestamp reportTime = rs.getTimestamp("report_time");
            if (reportTime != null) {
                record.setReportTime(reportTime.toLocalDateTime());
            }

            java.sql.Timestamp finishTime = rs.getTimestamp("finish_time");
            if (finishTime != null) {
                record.setFinishTime(finishTime.toLocalDateTime());
            }

            // 设置状态枚举
            String statusStr = rs.getString("maintenance_status");
            if (statusStr != null) {
                try {
                    record.setMaintenanceStatus(MaintenanceRecord.MaintenanceStatus.valueOf(statusStr));
                } catch (IllegalArgumentException e) {
                    record.setMaintenanceStatus(MaintenanceRecord.MaintenanceStatus.REPORTED);
                }
            } else {
                record.setMaintenanceStatus(MaintenanceRecord.MaintenanceStatus.REPORTED);
            }

            // 设置设备关联
            device deviceEntity = new device();
            String deviceId = rs.getString("device_id");
            if (deviceId != null) {
                deviceEntity.setDevice_id(deviceId);
                // 如果查询中包含了设备名称，可以设置
                String deviceName = null;
                try {
                    deviceName = rs.getString("device_name");
                } catch (SQLException e) {
                    // 忽略，设备名称可能不在查询中
                }
                if (deviceName != null) {
                    deviceEntity.setDevice_name(deviceName);
                }
                record.setDevice(deviceEntity);
            }

            // 设置用户关联 - 注意这里使用Integer类型
            User userEntity = new User();
            Integer userId = rs.getObject("report_user_id", Integer.class);
            if (userId != null && !rs.wasNull()) {
                userEntity.setUserId(userId);
                // 如果查询中包含了用户名，可以设置
                String userName = null;
                try {
                    userName = rs.getString("report_user_name");
                } catch (SQLException e) {
                    // 忽略，用户名可能不在查询中
                }
                if (userName != null) {
                    userEntity.setUsername(userName);
                }
                record.setReportUser(userEntity);
            }

            return record;
        }
    };

    //查找维修记录
    public Optional<MaintenanceRecord> findById(Long id) {
        try {
            String sql = """
                SELECT mr.*, 
                       d.device_name,
                       u.username as report_user_name
                FROM maintenance_record mr
                LEFT JOIN device d ON mr.device_id = d.device_id
                LEFT JOIN user u ON mr.report_user_id = u.user_id
                WHERE mr.maintenance_id = ?
                """;
            MaintenanceRecord record = jdbcTemplate.queryForObject(sql, maintenanceRecordRowMapper, id);
            return Optional.ofNullable(record);
        } catch (EmptyResultDataAccessException e) {
            return Optional.empty();
        } catch (Exception e) {
            System.err.println("查询维修记录失败: " + e.getMessage());
            return Optional.empty();
        }
    }
    //查找所有维修记录
    public List<MaintenanceRecord> findAll() {
        try {
            String sql = """
                SELECT mr.*, 
                       d.device_name,
                       u.username as report_user_name
                FROM maintenance_record mr
                LEFT JOIN device d ON mr.device_id = d.device_id
                LEFT JOIN user u ON mr.report_user_id = u.user_id
                ORDER BY mr.report_time DESC
                """;
            return jdbcTemplate.query(sql, maintenanceRecordRowMapper);
        } catch (Exception e) {
            System.err.println("查询所有维修记录失败: " + e.getMessage());
            return new ArrayList<>();
        }
    }
    //查找记录是否存在
    public boolean existsById(Long id) {
        try {
            String sql = "SELECT COUNT(*) FROM maintenance_record WHERE maintenance_id = ?";
            Integer count = jdbcTemplate.queryForObject(sql, Integer.class, id);
            return count != null && count > 0;
        } catch (Exception e) {
            System.err.println("检查维修记录存在性失败: " + e.getMessage());
            return false;
        }
    }
    //根据不同情况灵活调用update insert
    public MaintenanceRecord save(MaintenanceRecord record) {
        if (record.getMaintenanceId() != null && existsById(record.getMaintenanceId())) {
            return update(record);
        } else {
            return insert(record);
        }
    }
    //删除记录
    public void deleteById(Long id) {
        try {
            String sql = "DELETE FROM maintenance_record WHERE maintenance_id = ?";
            int rows = jdbcTemplate.update(sql, id);
            if (rows == 0) {
                throw new RuntimeException("删除失败，维修记录ID不存在: " + id);
            }
        } catch (Exception e) {
            throw new RuntimeException("删除维修记录失败: " + e.getMessage());
        }
    }

    //通过设备查询
    public List<MaintenanceRecord> findByDeviceDeviceId(String deviceId) {
        try {
            String sql = """
                SELECT mr.*, 
                       d.device_name,
                       u.username as report_user_name
                FROM maintenance_record mr
                LEFT JOIN device d ON mr.device_id = d.device_id
                LEFT JOIN user u ON mr.report_user_id = u.user_id
                WHERE mr.device_id = ?
                ORDER BY mr.report_time DESC
                """;
            return jdbcTemplate.query(sql, maintenanceRecordRowMapper, deviceId);
        } catch (Exception e) {
            System.err.println("按设备查询维修记录失败: " + e.getMessage());
            return new ArrayList<>();
        }
    }
    //通过报修人查询
    public List<MaintenanceRecord> findByReportUserUserId(Long userId) {
        try {
            // 将Long转换为Integer
            Integer intUserId = userId != null ? userId.intValue() : null;
            String sql = """
                SELECT mr.*, 
                       d.device_name,
                       u.username as report_user_name
                FROM maintenance_record mr
                LEFT JOIN device d ON mr.device_id = d.device_id
                LEFT JOIN user u ON mr.report_user_id = u.user_id
                WHERE mr.report_user_id = ?
                ORDER BY mr.report_time DESC
                """;
            return jdbcTemplate.query(sql, maintenanceRecordRowMapper, intUserId);
        } catch (Exception e) {
            System.err.println("按用户查询维修记录失败: " + e.getMessage());
            return new ArrayList<>();
        }
    }
    //通过维修状态查询
    public List<MaintenanceRecord> findByMaintenanceStatus(MaintenanceRecord.MaintenanceStatus status) {
        try {
            String sql = """
                SELECT mr.*, 
                       d.device_name,
                       u.username as report_user_name
                FROM maintenance_record mr
                LEFT JOIN device d ON mr.device_id = d.device_id
                LEFT JOIN user u ON mr.report_user_id = u.user_id
                WHERE mr.maintenance_status = ?
                ORDER BY mr.report_time DESC
                """;
            return jdbcTemplate.query(sql, maintenanceRecordRowMapper, status.name());
        } catch (Exception e) {
            System.err.println("按状态查询维修记录失败: " + e.getMessage());
            return new ArrayList<>();
        }
    }
    //通过设备和状态查询
    public List<MaintenanceRecord> findByDeviceAndStatus(String deviceId, MaintenanceRecord.MaintenanceStatus status) {
        try {
            String sql = """
                SELECT mr.*, 
                       d.device_name,
                       u.username as report_user_name
                FROM maintenance_record mr
                LEFT JOIN device d ON mr.device_id = d.device_id
                LEFT JOIN user u ON mr.report_user_id = u.user_id
                WHERE mr.device_id = ? AND mr.maintenance_status = ?
                ORDER BY mr.report_time DESC
                """;
            return jdbcTemplate.query(sql, maintenanceRecordRowMapper, deviceId, status.name());
        } catch (Exception e) {
            System.err.println("按设备和状态查询维修记录失败: " + e.getMessage());
            return new ArrayList<>();
        }
    }

    //插入方法
    private MaintenanceRecord insert(MaintenanceRecord record) {
        try {
            String sql = """
                INSERT INTO maintenance_record (
                    device_id, fault_description, report_user_id, report_time, 
                    maintenance_status, maintenance_result, cost, finish_time, 
                    maintenance_person, contact_info
                ) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                """;

            // 获取用户ID - 注意这里使用Integer类型
            Integer userId = record.getReportUser() != null ? record.getReportUser().getUserId() : null;

            jdbcTemplate.update(sql,
                    record.getDevice().getDevice_id(),
                    record.getFaultDescription(),
                    userId,
                    record.getReportTime(),
                    record.getMaintenanceStatus().name(),
                    record.getMaintenanceResult(),
                    record.getCost(),
                    record.getFinishTime(),
                    record.getMaintenancePerson(),
                    record.getContactInfo()
            );

            // 获取最后插入的ID
            Long lastId = jdbcTemplate.queryForObject("SELECT LAST_INSERT_ID()", Long.class);
            record.setMaintenanceId(lastId);

            return record;
        } catch (Exception e) {
            throw new RuntimeException("插入维修记录失败: " + e.getMessage());
        }
    }
    //更新方法
    private MaintenanceRecord update(MaintenanceRecord record) {
        try {
            String sql = """
                UPDATE maintenance_record SET
                    device_id = ?,
                    fault_description = ?,
                    report_user_id = ?,
                    report_time = ?,
                    maintenance_status = ?,
                    maintenance_result = ?,
                    cost = ?,
                    finish_time = ?,
                    maintenance_person = ?,
                    contact_info = ?
                WHERE maintenance_id = ?
                """;

            // 获取用户ID - 注意这里使用Integer类型
            Integer userId = record.getReportUser() != null ? record.getReportUser().getUserId() : null;

            int rows = jdbcTemplate.update(sql,
                    record.getDevice().getDevice_id(),
                    record.getFaultDescription(),
                    userId,
                    record.getReportTime(),
                    record.getMaintenanceStatus().name(),
                    record.getMaintenanceResult(),
                    record.getCost(),
                    record.getFinishTime(),
                    record.getMaintenancePerson(),
                    record.getContactInfo(),
                    record.getMaintenanceId()
            );

            if (rows == 0) {
                throw new RuntimeException("更新失败，维修记录ID不存在: " + record.getMaintenanceId());
            }

            return record;
        } catch (Exception e) {
            throw new RuntimeException("更新维修记录失败: " + e.getMessage());
        }
    }

    // 更新状态
    public int updateStatus(Long id, MaintenanceRecord.MaintenanceStatus status) {
        try {
            String sql = "UPDATE maintenance_record SET maintenance_status = ? WHERE maintenance_id = ?";
            return jdbcTemplate.update(sql, status.name(), id);
        } catch (Exception e) {
            System.err.println("更新维修状态失败: " + e.getMessage());
            throw new RuntimeException("更新维修状态失败: " + e.getMessage());
        }
    }
}