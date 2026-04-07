package com.wyx.device_system_back.dao;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
/*
 借用记录持久层
 直接使用 JdbcTemplate 操作 SQL 语句，实现对借用记录表的增删改查。
 */
@Repository
public class BorrowRecordRepository {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private UserRepository userRepository;

    // 映射器：将结果集(ResultSet)转换为对象
    private final RowMapper<BorrowRecord> borrowRecordRowMapper = (rs, rowNum) -> {
        BorrowRecord record = new BorrowRecord();
        record.setRecordId(rs.getInt("record_id"));
        record.setDeviceId(rs.getString("device_id"));

        // 设置用户对象 延迟加载用户信息
        Integer userId = rs.getInt("user_id");
        if (userId != null) {
            Optional<User> user = userRepository.findById(userId);
            user.ifPresent(record::setUser);
        }

        // 设置时间字段 将 SQL Timestamp 转换为 Java LocalDateTime
        if (rs.getTimestamp("borrow_time") != null) {
            record.setBorrowTime(rs.getTimestamp("borrow_time").toLocalDateTime());
        }

        if (rs.getDate("expected_time") != null) {
            record.setExpectedReturn(rs.getDate("expected_time").toLocalDate());
        }

        if (rs.getTimestamp("actual_return") != null) {
            record.setActualReturn(rs.getTimestamp("actual_return").toLocalDateTime());
        }

        // 设置借用状态 - 数据库中是英文枚举值
        String status = rs.getString("borrow_status");
        if (status != null) {
            try {
                record.setBorrowStatus(BorrowStatus.valueOf(status));
            } catch (IllegalArgumentException e) {
                // 如果状态值异常，使用默认值
                record.setBorrowStatus(BorrowStatus.BORROWING);
            }
        }

        record.setPurpose(rs.getString("purpose"));


        return record;
    };

    // 保存借用记录 如果 ID 为空则插入（INSERT），如果不为空则更新（UPDATE）。
    public BorrowRecord save(BorrowRecord borrowRecord) {
        if (borrowRecord.getRecordId() == null) {
            // 插入新记录 - 根据实际数据库表结构
            String sql = "INSERT INTO borrow_record (device_id, user_id, borrow_time, expected_time, " +
                    "borrow_status, purpose) VALUES (?, ?, ?, ?, ?, ?)";

            System.out.println("执行SQL: " + sql);
            System.out.println("参数: device_id=" + borrowRecord.getDeviceId() +
                    ", user_id=" + borrowRecord.getUser().getUserId() +
                    ", expected_time=" + borrowRecord.getExpectedReturn());

            KeyHolder keyHolder = new GeneratedKeyHolder();

            try {
                jdbcTemplate.update(connection -> {
                    PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
                    ps.setString(1, borrowRecord.getDeviceId());

                    // user_id 用户ID关联
                    if (borrowRecord.getUser() != null) {
                        ps.setInt(2, borrowRecord.getUser().getUserId());
                    } else {
                        throw new SQLException("用户不能为空");
                    }

                    // borrow_time - 设置为null让数据库使用默认值
                    if (borrowRecord.getBorrowTime() != null) {
                        ps.setTimestamp(3, Timestamp.valueOf(borrowRecord.getBorrowTime()));
                    } else {
                        ps.setNull(3, Types.TIMESTAMP);
                    }

                    // expected_time - 数据库字段名 name() 获取枚举英文名
                    if (borrowRecord.getExpectedReturn() != null) {
                        ps.setDate(4, Date.valueOf(borrowRecord.getExpectedReturn()));
                    } else {
                        throw new SQLException("预计归还日期不能为空");
                    }

                    // borrow_status - 数据库中是英文值
                    if (borrowRecord.getBorrowStatus() != null) {
                        ps.setString(5, borrowRecord.getBorrowStatus().name());
                    } else {
                        ps.setString(5, BorrowStatus.BORROWING.name());
                    }

                    // purpose
                    if (borrowRecord.getPurpose() != null) {
                        ps.setString(6, borrowRecord.getPurpose());
                    } else {
                        ps.setString(6, "");
                    }


                    return ps;
                }, keyHolder);

                System.out.println("插入成功");

                // 获取生成的ID
                if (keyHolder.getKey() != null) {
                    Integer newId = keyHolder.getKey().intValue();
                    borrowRecord.setRecordId(newId);
                    System.out.println("生成的记录ID: " + newId);
                }
            } catch (Exception e) {
                System.err.println("插入失败: " + e.getMessage());
                e.printStackTrace();
                throw e;//// 抛出异常由 Service 层的 @Transactional 处理回滚
            }
        } else {
            // 更新记录
            String sql = "UPDATE borrow_record SET device_id = ?, user_id = ?, borrow_time = ?, " +
                    "expected_time = ?, actual_return = ?, borrow_status = ?, purpose = ? " +
                    "WHERE record_id = ?";

            System.out.println("执行更新SQL: " + sql);

            jdbcTemplate.update(sql,
                    borrowRecord.getDeviceId(),
                    borrowRecord.getUser().getUserId(),
                    borrowRecord.getBorrowTime() != null ? Timestamp.valueOf(borrowRecord.getBorrowTime()) : null,
                    borrowRecord.getExpectedReturn() != null ? Date.valueOf(borrowRecord.getExpectedReturn()) : null,
                    borrowRecord.getActualReturn() != null ? Timestamp.valueOf(borrowRecord.getActualReturn()) : null,
                    borrowRecord.getBorrowStatus() != null ? borrowRecord.getBorrowStatus().name() : BorrowStatus.BORROWING.name(),
                    borrowRecord.getPurpose(),
                    borrowRecord.getRecordId()
            );
        }
        return borrowRecord;
    }

    // 查找所有记录
    //在查询记录的同时，直接把 device 表中的“设备名称”一并查出来。
    //这样前端在显示列表时，不需要再次发起查询请求去问 device_id 对应什么名字。
    public List<BorrowRecord> findAll() {
        String sql = "SELECT br.*, d.device_name " +
                "FROM borrow_record br " +
                "LEFT JOIN device d ON br.device_id = d.device_id " +
                "ORDER BY br.borrow_time DESC";

        return jdbcTemplate.query(sql, new RowMapper<BorrowRecord>() {
            @Override
            public BorrowRecord mapRow(ResultSet rs, int rowNum) throws SQLException {
                BorrowRecord record = borrowRecordRowMapper.mapRow(rs, rowNum);

                // 封装关联的设备对象
                if (record != null && rs.getString("device_name") != null) {
                    device dev = new device();
                    dev.setDevice_id(record.getDeviceId());
                    dev.setDevice_name(rs.getString("device_name"));
                    record.setDevice(dev);
                }

                return record;
            }
        });
    }

    // 根据ID查找
    public Optional<BorrowRecord> findById(Integer recordId) {
        String sql = "SELECT br.*, d.device_name " +
                "FROM borrow_record br " +
                "LEFT JOIN device d ON br.device_id = d.device_id " +
                "WHERE br.record_id = ?";

        try {
            BorrowRecord record = jdbcTemplate.queryForObject(sql, new RowMapper<BorrowRecord>() {
                @Override
                public BorrowRecord mapRow(ResultSet rs, int rowNum) throws SQLException {
                    BorrowRecord record = borrowRecordRowMapper.mapRow(rs, rowNum);

                    if (record != null && rs.getString("device_name") != null) {
                        device dev = new device();
                        dev.setDevice_id(record.getDeviceId());
                        dev.setDevice_name(rs.getString("device_name"));
                        record.setDevice(dev);
                    }

                    return record;
                }
            }, recordId);

            return Optional.ofNullable(record);
        } catch (Exception e) {
            return Optional.empty();
        }
    }

    // 根据设备ID查找借用记录
    public List<BorrowRecord> findByDeviceId(String deviceId) {
        String sql = "SELECT * FROM borrow_record WHERE device_id = ? ORDER BY borrow_time DESC";
        return jdbcTemplate.query(sql, borrowRecordRowMapper, deviceId);
    }

    // 根据用户ID查找借用记录
    public List<BorrowRecord> findByUserUserId(Integer userId) {
        String sql = "SELECT * FROM borrow_record WHERE user_id = ? ORDER BY borrow_time DESC";
        return jdbcTemplate.query(sql, borrowRecordRowMapper, userId);
    }

    // 根据借用状态查找记录
    public List<BorrowRecord> findByBorrowStatus(BorrowStatus borrowStatus) {
        // 数据库中是英文值
        String sql = "SELECT * FROM borrow_record WHERE borrow_status = ? ORDER BY borrow_time DESC";
        return jdbcTemplate.query(sql, borrowRecordRowMapper, borrowStatus.name());
    }

    // 查找超期未归还的记录
    public List<BorrowRecord> findOverdueRecords(LocalDate currentDate) {
        String sql = "SELECT * FROM borrow_record WHERE expected_time < ? AND borrow_status = 'BORROWING' ORDER BY expected_time ASC";
        return jdbcTemplate.query(sql, borrowRecordRowMapper, currentDate);
    }

    // 查找用户正在借用的设备
    public List<BorrowRecord> findUserBorrowingRecords(Integer userId) {
        String sql = "SELECT * FROM borrow_record WHERE user_id = ? AND borrow_status = 'BORROWING' ORDER BY borrow_time DESC";
        return jdbcTemplate.query(sql, borrowRecordRowMapper, userId);
    }

    // 检查设备是否正在被借用
    public boolean isDeviceBorrowed(String deviceId) {
        String sql = "SELECT COUNT(*) FROM borrow_record WHERE device_id = ? AND borrow_status = 'BORROWING'";
        try {
            Integer count = jdbcTemplate.queryForObject(sql, Integer.class, deviceId);
            return count != null && count > 0;
        } catch (Exception e) {
            return false;
        }
    }

    // 根据设备和用户查找借用记录
    public Optional<BorrowRecord> findByDeviceIdAndUserUserId(String deviceId, Integer userId) {
        String sql = "SELECT * FROM borrow_record WHERE device_id = ? AND user_id = ? ORDER BY borrow_time DESC LIMIT 1";
        try {
            BorrowRecord record = jdbcTemplate.queryForObject(sql, borrowRecordRowMapper, deviceId, userId);
            return Optional.ofNullable(record);
        } catch (Exception e) {
            return Optional.empty();
        }
    }


    // 删除记录
    public void deleteById(Integer recordId) {
        String sql = "DELETE FROM borrow_record WHERE record_id = ?";
        jdbcTemplate.update(sql, recordId);
    }

    // 检查记录是否存在
    public boolean existsById(Integer recordId) {
        String sql = "SELECT COUNT(*) FROM borrow_record WHERE record_id = ?";
        try {
            Integer count = jdbcTemplate.queryForObject(sql, Integer.class, recordId);
            return count != null && count > 0;
        } catch (Exception e) {
            return false;
        }
    }
}