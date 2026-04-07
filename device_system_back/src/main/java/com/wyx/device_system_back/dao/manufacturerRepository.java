package com.wyx.device_system_back.dao;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.util.List;
import java.util.Optional;

@Repository
public class manufacturerRepository {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    //按ID查询厂商
    public Optional<manufacturer> findById(Long id) {
        try {
            String sql = "SELECT * FROM manufacturer WHERE manufacturer_id = ?";
            manufacturer m = jdbcTemplate.queryForObject(
                    sql,
                    new BeanPropertyRowMapper<>(manufacturer.class),
                    id
            );
            return Optional.ofNullable(m);
        } catch (EmptyResultDataAccessException e) {
            return Optional.empty();
        }
    }

    //查询所有厂商
    public List<manufacturer> findAll() {
        String sql = "SELECT * FROM manufacturer ORDER BY manufacturer_id";
        return jdbcTemplate.query(sql, new BeanPropertyRowMapper<>(manufacturer.class));
    }

    //保存厂商（插入或更新）
    public manufacturer save(manufacturer m) {
        if (m.getManufacturer_id() == null || m.getManufacturer_id() == 0L) {
            return insert(m);
        } else {
            return update(m);
        }
    }

    //插入方法
    private manufacturer insert(manufacturer m) {
        String sql = "INSERT INTO manufacturer (manufacturer_name, contact_person, contact_phone, address) VALUES (?, ?, ?, ?)";

        KeyHolder keyHolder = new GeneratedKeyHolder();

        jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setString(1, m.getManufacturer_name());
            ps.setString(2, m.getContact_person());
            ps.setString(3, m.getContact_phone());
            ps.setString(4, m.getAddress());
            return ps;
        }, keyHolder);

        // 获取生成的ID
        Number key = keyHolder.getKey();
        if (key != null) {
            m.setManufacturer_id(key.longValue());
        }

        return m;
    }

    //更新厂商
    private manufacturer update(manufacturer m) {
        String sql = "UPDATE manufacturer SET manufacturer_name = ?, contact_person = ?, contact_phone = ?, address = ? WHERE manufacturer_id = ?";

        int rows = jdbcTemplate.update(sql,
                m.getManufacturer_name(),
                m.getContact_person(),
                m.getContact_phone(),
                m.getAddress(),
                m.getManufacturer_id()
        );

        if (rows == 0) {
            throw new RuntimeException("更新失败，厂商ID不存在: " + m.getManufacturer_id());
        }

        return m;
    }

    //删除厂商
    public void deleteById(Long id) {
        // 检查是否有设备关联
        String checkSql = "SELECT COUNT(*) FROM device WHERE manufacturer_id = ?";
        Integer count = jdbcTemplate.queryForObject(checkSql, Integer.class, id);

        if (count != null && count > 0) {
            throw new RuntimeException("无法删除厂商，存在 " + count + " 个关联的设备");
        }

        String sql = "DELETE FROM manufacturer WHERE manufacturer_id = ?";
        int rows = jdbcTemplate.update(sql, id);

        if (rows == 0) {
            throw new RuntimeException("删除失败，厂商ID不存在: " + id);
        }
    }

    //检查厂商名称是否存在
    public boolean existsByName(String manufacturer_name) {
        String sql = "SELECT COUNT(*) > 0 FROM manufacturer WHERE manufacturer_name = ?";
        return jdbcTemplate.queryForObject(sql, Boolean.class, manufacturer_name);
    }

    //按名称查询厂商
    public Optional<manufacturer> findByManufacturerName(String name) {
        try {
            String sql = "SELECT * FROM manufacturer WHERE manufacturer_name = ?";
            manufacturer m = jdbcTemplate.queryForObject(
                    sql,
                    new BeanPropertyRowMapper<>(manufacturer.class),
                    name
            );
            return Optional.ofNullable(m);
        } catch (EmptyResultDataAccessException e) {
            return Optional.empty();
        }
    }

    //检查ID是否存在
    public boolean existsById(Long id) {
        String sql = "SELECT COUNT(*) > 0 FROM manufacturer WHERE manufacturer_id = ?";
        return jdbcTemplate.queryForObject(sql, Boolean.class, id);
    }

    //分页查询
    public List<manufacturer> findAllWithPagination(int page, int size) {
        int offset = page * size;
        String sql = "SELECT * FROM manufacturer ORDER BY manufacturer_id LIMIT ? OFFSET ?";
        return jdbcTemplate.query(sql,
                new BeanPropertyRowMapper<>(manufacturer.class),
                size, offset
        );
    }

    //统计总数
    public long count() {
        String sql = "SELECT COUNT(*) FROM manufacturer";
        return jdbcTemplate.queryForObject(sql, Long.class);
    }
}