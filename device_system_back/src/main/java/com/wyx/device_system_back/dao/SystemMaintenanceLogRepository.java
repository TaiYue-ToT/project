package com.wyx.device_system_back.dao;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public class SystemMaintenanceLogRepository {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private UserRepository userRepository;
    //将数据库的日志记录转换成 Java 对象
    private final RowMapper<SystemMaintenanceLog> logRowMapper = (rs, rowNum) -> {
        SystemMaintenanceLog log = new SystemMaintenanceLog();
        log.setLogId(rs.getInt("log_id"));

        Integer operatorId = rs.getInt("operator_id");
        if (operatorId != null) {
            userRepository.findById(operatorId).ifPresent(log::setOperator);
        }

        log.setOperationType(rs.getString("operation_type"));

        if (rs.getTimestamp("operation_time") != null) {
            log.setOperationTime(rs.getTimestamp("operation_time").toLocalDateTime());
        }

        log.setOperationDetail(rs.getString("operation_detail"));
        log.setSuccess(rs.getBoolean("success"));
        log.setErrorMessage(rs.getString("error_message"));
        log.setExecutionDuration(rs.getInt("execution_duration"));

        return log;
    };
    //如果是新日志则执行 INSERT；如果是已有日志，则执行 UPDATE，并回填自增 ID。
    public SystemMaintenanceLog save(SystemMaintenanceLog log) {
        if (log.getLogId() == null) {
            String sql = "INSERT INTO system_maintenance_log (operator_id, operation_type, operation_time, " +
                    "operation_detail, success, error_message, execution_duration) " +
                    "VALUES (?, ?, ?, ?, ?, ?, ?)";

            jdbcTemplate.update(sql,
                    log.getOperator().getUserId(),
                    log.getOperationType(),
                    log.getOperationTime() != null ? java.sql.Timestamp.valueOf(log.getOperationTime()) : null,
                    log.getOperationDetail(),
                    log.getSuccess(),
                    log.getErrorMessage(),
                    log.getExecutionDuration());

            // 获取生成的ID
            Integer generatedId = jdbcTemplate.queryForObject("SELECT LAST_INSERT_ID()", Integer.class);
            log.setLogId(generatedId);
        } else {
            String sql = "UPDATE system_maintenance_log SET operator_id = ?, operation_type = ?, " +
                    "operation_time = ?, operation_detail = ?, success = ?, error_message = ?, " +
                    "execution_duration = ? WHERE log_id = ?";

            jdbcTemplate.update(sql,
                    log.getOperator().getUserId(),
                    log.getOperationType(),
                    log.getOperationTime() != null ? java.sql.Timestamp.valueOf(log.getOperationTime()) : null,
                    log.getOperationDetail(),
                    log.getSuccess(),
                    log.getErrorMessage(),
                    log.getExecutionDuration(),
                    log.getLogId());
        }

        return log;
    }
    //通过 ID 获取某次维护操作的具体细节，包括报错信息。
    public Optional<SystemMaintenanceLog> findById(Integer logId) {
        String sql = "SELECT * FROM system_maintenance_log WHERE log_id = ?";
        try {
            SystemMaintenanceLog log = jdbcTemplate.queryForObject(sql, logRowMapper, logId);
            return Optional.ofNullable(log);
        } catch (Exception e) {
            return Optional.empty();
        }
    }
    //获取所有维护日志
    public List<SystemMaintenanceLog> findAll() {
        String sql = "SELECT * FROM system_maintenance_log ORDER BY operation_time DESC";
        return jdbcTemplate.query(sql, logRowMapper);
    }
    //查找特定管理员的所有维护操作记录
    public List<SystemMaintenanceLog> findByOperatorId(Integer operatorId) {
        String sql = "SELECT * FROM system_maintenance_log WHERE operator_id = ? ORDER BY operation_time DESC";
        return jdbcTemplate.query(sql, logRowMapper, operatorId);
    }
    //分类查询
    public List<SystemMaintenanceLog> findByOperationType(String operationType) {
        String sql = "SELECT * FROM system_maintenance_log WHERE operation_type = ? ORDER BY operation_time DESC";
        return jdbcTemplate.query(sql, logRowMapper, operationType);
    }
    //查找特定日期内的日志
    public List<SystemMaintenanceLog> findByDateRange(LocalDateTime startDate, LocalDateTime endDate) {
        String sql = "SELECT * FROM system_maintenance_log WHERE operation_time BETWEEN ? AND ? ORDER BY operation_time DESC";
        return jdbcTemplate.query(sql, logRowMapper, startDate, endDate);
    }
    //统计操作成功或失败的次数
    public long countByOperationTypeAndSuccess(String operationType, boolean success) {
        String sql = "SELECT COUNT(*) FROM system_maintenance_log WHERE operation_type = ? AND success = ?";
        return jdbcTemplate.queryForObject(sql, Long.class, operationType, success);
    }
    //日志删除
    public void deleteById(Integer logId) {
        String sql = "DELETE FROM system_maintenance_log WHERE log_id = ?";
        jdbcTemplate.update(sql, logId);
    }
    //日志清理
    public void deleteByDateBefore(LocalDateTime date) {
        String sql = "DELETE FROM system_maintenance_log WHERE operation_time < ?";
        jdbcTemplate.update(sql, date);
    }
}