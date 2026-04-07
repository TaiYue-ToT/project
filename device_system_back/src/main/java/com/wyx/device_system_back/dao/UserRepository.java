package com.wyx.device_system_back.dao;

import com.wyx.device_system_back.dto.UserDTO;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.jdbc.core.BeanPropertyRowMapper;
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
public class UserRepository {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    // 自定义RowMapper来处理User对象
    private final RowMapper<User> userRowMapper = new RowMapper<User>() {
        @Override
        public User mapRow(ResultSet rs, int rowNum) throws SQLException {
            User user = new User();

            user.setUserId(rs.getInt("user_id"));
            user.setUsername(rs.getString("username"));
            user.setPassword(rs.getString("password"));
            user.setRealName(rs.getString("real_name"));

            // 处理角色
            String roleStr = rs.getString("role");
            if (roleStr != null) {
                try {
                    user.setRole(UserRole.valueOf(roleStr));
                } catch (IllegalArgumentException e) {
                    user.setRole(UserRole.STUDENT);
                }
            } else {
                user.setRole(UserRole.STUDENT);
            }

            user.setDepartment(rs.getString("department"));
            user.setPhone(rs.getString("phone"));
            user.setEmail(rs.getString("email"));

            return user;
        }
    };

    //根据用户名查找用户
    public Optional<User> findByUsername(String username) {
        try {
            String sql = "SELECT * FROM user WHERE username = ?";
            User user = jdbcTemplate.queryForObject(sql, userRowMapper, username);
            return Optional.ofNullable(user);
        } catch (EmptyResultDataAccessException e) {
            return Optional.empty();
        } catch (Exception e) {
            System.err.println("根据用户名查询用户失败: " + e.getMessage());
            return Optional.empty();
        }
    }

    //根据ID查找用户
    public Optional<User> findById(Integer userId) {
        try {
            String sql = "SELECT * FROM user WHERE user_id = ?";
            User user = jdbcTemplate.queryForObject(sql, userRowMapper, userId);
            return Optional.ofNullable(user);
        } catch (EmptyResultDataAccessException e) {
            return Optional.empty();
        } catch (Exception e) {
            System.err.println("根据ID查询用户失败: " + e.getMessage());
            return Optional.empty();
        }
    }

    //查找所有用户
    public List<User> findAll() {
        try {
            String sql = "SELECT * FROM user WHERE status = 1 ORDER BY user_id ";
            return jdbcTemplate.query(sql, userRowMapper);
        } catch (Exception e) {
            System.err.println("查询所有用户失败: " + e.getMessage());
            return new ArrayList<>();
        }
    }

    //保存用户（插入或更新）
    public User save(User user) {
        if (user.getUserId() == null) {
            return insert(user);
        } else {
            return update(user);
        }
    }

    //删除用户
    public void deleteById(Integer userId) {
        try {
            String sql = "DELETE FROM user WHERE user_id = ?";
            int rows = jdbcTemplate.update(sql, userId);
            if (rows == 0) {
                throw new RuntimeException("删除失败，用户ID不存在: " + userId);
            }
        } catch (Exception e) {
            throw new RuntimeException("删除用户失败: " + e.getMessage());
        }
    }

    //检查用户名是否存在
    public boolean existsByUsername(String username) {
        try {
            String sql = "SELECT COUNT(*) FROM user WHERE username = ?";
            Integer count = jdbcTemplate.queryForObject(sql, Integer.class, username);
            return count != null && count > 0;
        } catch (Exception e) {
            System.err.println("检查用户名存在性失败: " + e.getMessage());
            return false;
        }
    }

    //根据角色查找用户
    public List<User> findByRole(UserRole role) {
        try {
            String sql = "SELECT * FROM user WHERE role = ? ORDER BY real_name";
            return jdbcTemplate.query(sql, userRowMapper, role.name());
        } catch (Exception e) {
            System.err.println("根据角色查询用户失败: " + e.getMessage());
            return new ArrayList<>();
        }
    }

    //根据院系查找用户
    public List<User> findByDepartment(String department) {
        try {
            String sql = "SELECT * FROM user WHERE department = ? ORDER BY real_name";
            return jdbcTemplate.query(sql, userRowMapper, department);
        } catch (Exception e) {
            System.err.println("根据院系查询用户失败: " + e.getMessage());
            return new ArrayList<>();
        }
    }

    //根据角色和院系查找用户
    public List<User> findByRoleAndDepartment(UserRole role, String department) {
        try {
            String sql = "SELECT * FROM user WHERE role = ? AND department = ? ORDER BY real_name";
            return jdbcTemplate.query(sql, userRowMapper, role.name(), department);
        } catch (Exception e) {
            System.err.println("根据角色和院系查询用户失败: " + e.getMessage());
            return new ArrayList<>();
        }
    }

    //根据用户名或真实姓名搜索（模糊查询）
    public List<User> findByUsernameOrRealNameContaining(String keyword) {
        try {
            String sql = """
                SELECT * FROM user 
                WHERE username LIKE CONCAT('%', ?, '%') 
                   OR real_name LIKE CONCAT('%', ?, '%')
                ORDER BY real_name
                """;
            return jdbcTemplate.query(sql, userRowMapper, keyword, keyword);
        } catch (Exception e) {
            System.err.println("搜索用户失败: " + e.getMessage());
            return new ArrayList<>();
        }
    }

    //根据邮箱查找用户
    public Optional<User> findByEmail(String email) {
        try {
            String sql = "SELECT * FROM user WHERE email = ?";
            User user = jdbcTemplate.queryForObject(sql, userRowMapper, email);
            return Optional.ofNullable(user);
        } catch (EmptyResultDataAccessException e) {
            return Optional.empty();
        } catch (Exception e) {
            System.err.println("根据邮箱查询用户失败: " + e.getMessage());
            return Optional.empty();
        }
    }

    //检查邮箱是否存在
    public boolean existsByEmail(String email) {
        try {
            String sql = "SELECT COUNT(*) FROM user WHERE email = ?";
            Integer count = jdbcTemplate.queryForObject(sql, Integer.class, email);
            return count != null && count > 0;
        } catch (Exception e) {
            System.err.println("检查邮箱存在性失败: " + e.getMessage());
            return false;
        }
    }

    //根据手机号查找用户
    public Optional<User> findByPhone(String phone) {
        try {
            String sql = "SELECT * FROM user WHERE phone = ?";
            User user = jdbcTemplate.queryForObject(sql, userRowMapper, phone);
            return Optional.ofNullable(user);
        } catch (EmptyResultDataAccessException e) {
            return Optional.empty();
        } catch (Exception e) {
            System.err.println("根据手机号查询用户失败: " + e.getMessage());
            return Optional.empty();
        }
    }

    //检查手机号是否存在
    public boolean existsByPhone(String phone) {
        try {
            String sql = "SELECT COUNT(*) FROM user WHERE phone = ?";
            Integer count = jdbcTemplate.queryForObject(sql, Integer.class, phone);
            return count != null && count > 0;
        } catch (Exception e) {
            System.err.println("检查手机号存在性失败: " + e.getMessage());
            return false;
        }
    }

    //检查ID是否存在
    public boolean existsById(Integer userId) {
        try {
            String sql = "SELECT COUNT(*) FROM user WHERE user_id = ?";
            Integer count = jdbcTemplate.queryForObject(sql, Integer.class, userId);
            return count != null && count > 0;
        } catch (Exception e) {
            System.err.println("检查用户ID存在性失败: " + e.getMessage());
            return false;
        }
    }

    //统计用户总数
    public long count() {
        try {
            String sql = "SELECT COUNT(*) FROM user";
            return jdbcTemplate.queryForObject(sql, Long.class);
        } catch (Exception e) {
            System.err.println("统计用户总数失败: " + e.getMessage());
            return 0L;
        }
    }

    //按角色统计用户数
    public long countByRole(UserRole role) {
        try {
            String sql = "SELECT COUNT(*) FROM user WHERE role = ?";
            return jdbcTemplate.queryForObject(sql, Long.class, role.name());
        } catch (Exception e) {
            System.err.println("按角色统计用户数失败: " + e.getMessage());
            return 0L;
        }
    }

    //按院系统计用户数
    public long countByDepartment(String department) {
        try {
            String sql = "SELECT COUNT(*) FROM user WHERE department = ?";
            return jdbcTemplate.queryForObject(sql, Long.class, department);
        } catch (Exception e) {
            System.err.println("按院系统计用户数失败: " + e.getMessage());
            return 0L;
        }
    }

    //分页查询所有用户
    public List<User> findAllWithPagination(int page, int size) {
        try {
            int offset = page * size;
            String sql = "SELECT * FROM user ORDER BY user_id LIMIT ? OFFSET ?";
            return jdbcTemplate.query(sql, userRowMapper, size, offset);
        } catch (Exception e) {
            System.err.println("分页查询用户失败: " + e.getMessage());
            return new ArrayList<>();
        }
    }

    //插入新用户
    private User insert(User user) {
        try {
            String sql = """
                INSERT INTO user (
                    username, password, real_name, role, 
                    department, phone, email
                ) VALUES (?, ?, ?, ?, ?, ?, ?)
                """;

            jdbcTemplate.update(sql,
                    user.getUsername(),
                    user.getPassword(),
                    user.getRealName(),
                    user.getRole() != null ? user.getRole().name() : UserRole.STUDENT.name(),
                    user.getDepartment(),
                    user.getPhone(),
                    user.getEmail()
            );

            // 获取生成的ID
            String getIdSql = "SELECT LAST_INSERT_ID()";
            Integer generatedId = jdbcTemplate.queryForObject(getIdSql, Integer.class);
            if (generatedId != null) {
                user.setUserId(generatedId);
            }

            return user;
        } catch (Exception e) {
            throw new RuntimeException("插入用户失败: " + e.getMessage());
        }
    }

    //更新用户
    private User update(User user) {
        try {
            String sql = """
                UPDATE user SET
                    username = ?,
                    password = ?,
                    real_name = ?,
                    role = ?,
                    department = ?,
                    phone = ?,
                    email = ?
                WHERE user_id = ?
                """;

            int rows = jdbcTemplate.update(sql,
                    user.getUsername(),
                    user.getPassword(),
                    user.getRealName(),
                    user.getRole() != null ? user.getRole().name() : UserRole.STUDENT.name(),
                    user.getDepartment(),
                    user.getPhone(),
                    user.getEmail(),
                    user.getUserId()
            );

            if (rows == 0) {
                throw new RuntimeException("更新失败，用户ID不存在: " + user.getUserId());
            }

            return user;
        } catch (Exception e) {
            throw new RuntimeException("更新用户失败: " + e.getMessage());
        }
    }

    //更新用户密码
    public int updatePassword(Integer userId, String newPassword) {
        try {
            String sql = "UPDATE user SET password = ? WHERE user_id = ?";
            return jdbcTemplate.update(sql, newPassword, userId);
        } catch (Exception e) {
            throw new RuntimeException("更新密码失败: " + e.getMessage());
        }
    }

    //批量删除用户
    public int deleteUsersByIds(List<Integer> userIds) {
        try {
            if (userIds == null || userIds.isEmpty()) {
                return 0;
            }

            // 构建IN语句
            String inClause = userIds.stream()
                    .map(String::valueOf)
                    .collect(java.util.stream.Collectors.joining(",", "(", ")"));

            String sql = "DELETE FROM user WHERE user_id IN " + inClause;
            return jdbcTemplate.update(sql);
        } catch (Exception e) {
            throw new RuntimeException("批量删除用户失败: " + e.getMessage());
        }
    }

    //获取所有院系列表
    public List<String> getAllDepartments() {
        try {
            String sql = "SELECT DISTINCT department FROM user WHERE department IS NOT NULL ORDER BY department";
            return jdbcTemplate.queryForList(sql, String.class);
        } catch (Exception e) {
            System.err.println("获取院系列表失败: " + e.getMessage());
            return new ArrayList<>();
        }
    }

    //逻辑删除用户
    @Transactional
    public void deleteUser(Integer userId) {
        // 1. 检查用户是否存在（JDBC 方式）
        String checkSql = "SELECT COUNT(*) FROM user WHERE user_id = ? AND status = 1";
        Integer count = jdbcTemplate.queryForObject(checkSql, Integer.class, userId);

        if (count == null || count == 0) {
            throw new RuntimeException("操作失败：用户不存在或已被删除");
        }

        // 2. 执行逻辑删除（SQL 更新语句）
        String updateSql = "UPDATE user SET status = 0 WHERE user_id = ?";
        int rowsAffected = jdbcTemplate.update(updateSql, userId);

        if (rowsAffected == 0) {
            throw new RuntimeException("删除失败：数据库更新异常");
        }
    }


    //获取所有活跃用户（状态为 1）
    public List<UserDTO> findAllActiveUsers() {
        String sql = "SELECT * FROM user WHERE status = 1";

        return jdbcTemplate.query(sql, new BeanPropertyRowMapper<>(UserDTO.class));
    }
}