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
public class device_categoryRepository {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    // 检查分类名是否存在
    public boolean existsByCategory_name(String category_name) {
        String sql = "SELECT COUNT(*) > 0 as exists_flag FROM device_category WHERE category_name = ?";
        return jdbcTemplate.queryForObject(sql, Boolean.class, category_name);
    }

    // 按名称删除分类
    public void deleteByName(String name) {
        String sql = "DELETE FROM device_category WHERE category_name = ?";
        jdbcTemplate.update(sql, name);
    }

    // 按ID查找分类
    //使用Optional包装。如果查不到，返回 Optional.empty()，避免上层代码出现空指针异常。
    public Optional<device_category> findById(Long id) {
        try {
            String sql = "SELECT * FROM device_category WHERE category_id = ?";
            device_category category = jdbcTemplate.queryForObject(
                    sql,
                    new BeanPropertyRowMapper<>(device_category.class),
                    id
            );
            return Optional.ofNullable(category);
        } catch (EmptyResultDataAccessException e) {
            return Optional.empty();
        }
    }

    // 查找所有分类
    public List<device_category> findAll() {
        String sql = "SELECT * FROM device_category ORDER BY category_id";
        return jdbcTemplate.query(sql, new BeanPropertyRowMapper<>(device_category.class));
    }

    // save方法
    //判断 ID 是否存在，存在则执行 UPDATE（更新），不存在则调用 insert（新增）
    public device_category save(device_category category) {
        Long id = category.getCategory_id();

        if (id == null || id == 0L) {
            return insert(category);
        } else {
            // 更新
            String sql = "UPDATE device_category SET category_name = ?, description = ? WHERE category_id = ?";
            int rows = jdbcTemplate.update(sql,
                    category.getCategory_name(),
                    category.getDescription() != null ? category.getDescription() : "",
                    category.getCategory_id()
            );

            if (rows == 0) {
                throw new RuntimeException("更新失败，分类ID不存在: " + category.getCategory_id());
            }
            return category;
        }
    }

    // 专门用于插入新记录的方法
    private device_category insert(device_category category) {
        String sql = "INSERT INTO device_category (category_name, description) VALUES (?, ?)";
        //使用 GeneratedKeyHolder 获取自增主键
        KeyHolder keyHolder = new GeneratedKeyHolder();

        try {
            int rows = jdbcTemplate.update(connection -> {
                PreparedStatement ps = connection.prepareStatement(
                        sql,
                        new String[]{"category_id"} // 明确指定返回的列名
                );
                ps.setString(1, category.getCategory_name());
                ps.setString(2, category.getDescription() != null ? category.getDescription() : "");
                return ps;
            }, keyHolder);

            if (rows > 0 && keyHolder.getKey() != null) {
                Long generatedId = keyHolder.getKey().longValue();
                category.setCategory_id(generatedId);
                System.out.println("插入成功，生成的ID: " + generatedId);
            } else {
                // 如果keyHolder没拿到，尝试查询最后插入的ID
                Long lastId = jdbcTemplate.queryForObject(
                        "SELECT LAST_INSERT_ID()",
                        Long.class
                );
                if (lastId != null) {
                    category.setCategory_id(lastId);
                    System.out.println("使用LAST_INSERT_ID获取的ID: " + lastId);
                }
            }
        } catch (Exception e) {
            System.err.println("插入失败: " + e.getMessage());
            e.printStackTrace();
            throw new RuntimeException("插入分类失败: " + e.getMessage());
        }

        return category;
    }

    // 按ID删除分类
    public void deleteById(Long id) {
        String sql = "DELETE FROM device_category WHERE category_id = ?";
        jdbcTemplate.update(sql, id);
    }

    // 检查ID是否存在
    public boolean existsById(Long id) {
        String sql = "SELECT COUNT(*) > 0 as exists_flag FROM device_category WHERE category_id = ?";
        return jdbcTemplate.queryForObject(sql, Boolean.class, id);
    }

    // 按名称查找分类
    public Optional<device_category> findByCategory_name(String name) {
        try {
            String sql = "SELECT * FROM device_category WHERE category_name = ?";
            device_category category = jdbcTemplate.queryForObject(
                    sql,
                    new BeanPropertyRowMapper<>(device_category.class),
                    name
            );
            return Optional.ofNullable(category);
        } catch (EmptyResultDataAccessException e) {
            return Optional.empty();
        }
    }
}