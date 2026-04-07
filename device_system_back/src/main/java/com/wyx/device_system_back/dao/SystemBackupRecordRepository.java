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
public class SystemBackupRecordRepository {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private UserRepository userRepository;
    //将数据库的一行备份数据转换成成 Java 对象
    private final RowMapper<SystemBackupRecord> backupRowMapper = (rs, rowNum) -> {
        SystemBackupRecord backup = new SystemBackupRecord();
        backup.setBackupId(rs.getInt("backup_id"));
        backup.setBackupName(rs.getString("backup_name"));
        backup.setBackupType(rs.getString("backup_type"));

        if (rs.getTimestamp("backup_time") != null) {
            backup.setBackupTime(rs.getTimestamp("backup_time").toLocalDateTime());
        }

        backup.setBackupPath(rs.getString("backup_path"));
        backup.setBackupSize(rs.getLong("backup_size"));

        String status = rs.getString("backup_status");
        if (status != null) {
            backup.setBackupStatus(SystemBackupRecord.BackupStatus.valueOf(status));
        }

        backup.setBackupRemark(rs.getString("backup_remark"));

        Integer createdById = rs.getInt("created_by");
        if (createdById != null) {
            userRepository.findById(createdById).ifPresent(backup::setCreatedBy);
        }

        if (rs.getTimestamp("created_time") != null) {
            backup.setCreatedTime(rs.getTimestamp("created_time").toLocalDateTime());
        }

        backup.setRestoreCount(rs.getInt("restore_count"));

        return backup;
    };
    //判断 ID 是否为空。若为空则执行 INSERT 插入新备份记录；若不为空则执行 UPDATE 更新备份状态或路径
    public SystemBackupRecord save(SystemBackupRecord backup) {
        if (backup.getBackupId() == null) {
            String sql = "INSERT INTO system_backup_record (backup_name, backup_type, backup_time, " +
                    "backup_path, backup_size, backup_status, backup_remark, created_by, created_time, restore_count) " +
                    "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

            jdbcTemplate.update(sql,
                    backup.getBackupName(),
                    backup.getBackupType(),
                    backup.getBackupTime() != null ? java.sql.Timestamp.valueOf(backup.getBackupTime()) : null,
                    backup.getBackupPath(),
                    backup.getBackupSize(),
                    backup.getBackupStatus() != null ? backup.getBackupStatus().name() : SystemBackupRecord.BackupStatus.IN_PROGRESS.name(),
                    backup.getBackupRemark(),
                    backup.getCreatedBy().getUserId(),
                    backup.getCreatedTime() != null ? java.sql.Timestamp.valueOf(backup.getCreatedTime()) : null,
                    backup.getRestoreCount());

            Integer generatedId = jdbcTemplate.queryForObject("SELECT LAST_INSERT_ID()", Integer.class);
            backup.setBackupId(generatedId);
        } else {
            String sql = "UPDATE system_backup_record SET backup_name = ?, backup_type = ?, backup_time = ?, " +
                    "backup_path = ?, backup_size = ?, backup_status = ?, backup_remark = ?, " +
                    "created_by = ?, created_time = ?, restore_count = ? WHERE backup_id = ?";

            jdbcTemplate.update(sql,
                    backup.getBackupName(),
                    backup.getBackupType(),
                    backup.getBackupTime() != null ? java.sql.Timestamp.valueOf(backup.getBackupTime()) : null,
                    backup.getBackupPath(),
                    backup.getBackupSize(),
                    backup.getBackupStatus().name(),
                    backup.getBackupRemark(),
                    backup.getCreatedBy().getUserId(),
                    backup.getCreatedTime() != null ? java.sql.Timestamp.valueOf(backup.getCreatedTime()) : null,
                    backup.getRestoreCount(),
                    backup.getBackupId());
        }

        return backup;
    }
    //根据 ID 获取特定的备份详情
    public Optional<SystemBackupRecord> findById(Integer backupId) {
        String sql = "SELECT * FROM system_backup_record WHERE backup_id = ?";
        try {
            SystemBackupRecord backup = jdbcTemplate.queryForObject(sql, backupRowMapper, backupId);
            return Optional.ofNullable(backup);
        } catch (Exception e) {
            return Optional.empty();
        }
    }
    //获取所有备份记录
    public List<SystemBackupRecord> findAll() {
        String sql = "SELECT * FROM system_backup_record ORDER BY backup_time DESC";
        return jdbcTemplate.query(sql, backupRowMapper);
    }
    //查询“成功”、“失败”或“进行中”的记录，监控自动备份是否正常运行
    public List<SystemBackupRecord> findByStatus(SystemBackupRecord.BackupStatus status) {
        String sql = "SELECT * FROM system_backup_record WHERE backup_status = ? ORDER BY backup_time DESC";
        return jdbcTemplate.query(sql, backupRowMapper, status.name());
    }
    //区分“全量备份”或“增量备份”，方便管理不同规模的数据文件。
    public List<SystemBackupRecord> findByBackupType(String backupType) {
        String sql = "SELECT * FROM system_backup_record WHERE backup_type = ? ORDER BY backup_time DESC";
        return jdbcTemplate.query(sql, backupRowMapper, backupType);
    }
    //查找特定日期内的记录
    public List<SystemBackupRecord> findByDateRange(LocalDateTime startDate, LocalDateTime endDate) {
        String sql = "SELECT * FROM system_backup_record WHERE backup_time BETWEEN ? AND ? ORDER BY backup_time DESC";
        return jdbcTemplate.query(sql, backupRowMapper, startDate, endDate);
    }
    //计算所有成功备份文件占用的总磁盘空间
    public long getTotalBackupSize() {
        String sql = "SELECT COALESCE(SUM(backup_size), 0) FROM system_backup_record WHERE backup_status = 'COMPLETED'";
        return jdbcTemplate.queryForObject(sql, Long.class);
    }
    //从数据库中移除一条备份记录
    public void deleteById(Integer backupId) {
        String sql = "DELETE FROM system_backup_record WHERE backup_id = ?";
        jdbcTemplate.update(sql, backupId);
    }
    //每当管理员执行一次“系统还原”，该备份的使用次数就加 1
    public void incrementRestoreCount(Integer backupId) {
        String sql = "UPDATE system_backup_record SET restore_count = restore_count + 1 WHERE backup_id = ?";
        jdbcTemplate.update(sql, backupId);
    }
}