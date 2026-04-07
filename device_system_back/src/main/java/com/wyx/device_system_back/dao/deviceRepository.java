package com.wyx.device_system_back.dao;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Repository
public class deviceRepository {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    // 自定义RowMapper
    private final RowMapper<device> deviceRowMapper = new RowMapper<device>() {
        @Override
        public device mapRow(ResultSet rs, int rowNum) throws SQLException {
            device d = new device();

            // 设置设备基本信息
            d.setDevice_id(rs.getString("device_id"));
            d.setDevice_name(rs.getString("device_name"));
            d.setModel(rs.getString("model"));
            d.setSpecification(rs.getString("specification"));

            // 处理日期字段
            java.sql.Date purchaseDate = rs.getDate("purchase_date");
            if (purchaseDate != null) {
                d.setPurchase_date(purchaseDate.toLocalDate());
            }

            d.setPrice(rs.getBigDecimal("price"));

            // 设置状态
            String statusStr = rs.getString("status");
            if (statusStr != null) {
                try {
                    d.setStatus(EquipmentStatus.valueOf(statusStr));
                } catch (IllegalArgumentException e) {
                    d.setStatus(EquipmentStatus.IN_STOCK);
                }
            } else {
                d.setStatus(EquipmentStatus.IN_STOCK);
            }

            d.setLocation(rs.getString("location"));
            d.setWarranty_period(rs.getLong("warranty_period"));

            // 处理时间字段
            java.sql.Date createdTime = rs.getDate("created_time");
            if (createdTime != null) {
                d.setCreated_time(createdTime.toLocalDate());
            } else {
                d.setCreated_time(LocalDate.now());
            }

            java.sql.Date updatedTime = rs.getDate("updated_time");
            if (updatedTime != null) {
                d.setUpdated_time(updatedTime.toLocalDate());
            } else {
                d.setUpdated_time(LocalDate.now());
            }

            // 设置分类信息
            Long categoryId = rs.getObject("category_id", Long.class);
            if (categoryId != null && !rs.wasNull()) {
                device_category category = new device_category();
                category.setCategory_id(categoryId);
                category.setCategory_name(rs.getString("category_name"));
                category.setDescription(rs.getString("description"));
                d.setDeviceCategory(category);
            } else {
                // 设置默认分类
                d.setDeviceCategory(createDefaultCategory());
            }

            // 设置制造商信息
            Long manufacturerId = rs.getObject("manufacturer_id", Long.class);
            if (manufacturerId != null && !rs.wasNull()) {
                manufacturer m = new manufacturer();
                m.setManufacturer_id(manufacturerId);
                m.setManufacturer_name(rs.getString("manufacturer_name"));
                m.setContact_person(rs.getString("contact_person"));
                m.setContact_phone(rs.getString("contact_phone"));
                m.setAddress(rs.getString("address"));
                d.setManufacturer(m);
            } else {
                // 设置默认制造商
                d.setManufacturer(createDefaultManufacturer());
            }

            return d;
        }
    };

    //根据id查询设备
    public Optional<device> findById(String id) {
        try {
            //使用 LEFT JOIN 解决 N+1 查询问题，一次请求拿回所有关联数据。
            String sql = """
                SELECT d.*, 
                       dc.category_name, 
                       dc.description,
                       m.manufacturer_name, 
                       m.contact_person, 
                       m.contact_phone, 
                       m.address
                FROM device d
                LEFT JOIN device_category dc ON d.category_id = dc.category_id
                LEFT JOIN manufacturer m ON d.manufacturer_id = m.manufacturer_id
                WHERE d.device_id = ?
                """;
            device d = jdbcTemplate.queryForObject(sql, deviceRowMapper, id);
            return Optional.ofNullable(d);
        } catch (EmptyResultDataAccessException e) {
            return Optional.empty();
        } catch (Exception e) {
            System.err.println("查询设备失败: " + e.getMessage());
            return Optional.empty();
        }
    }
    //查询所有设备
    public List<device> findAll() {
        try {
            String sql = """
                SELECT d.*, 
                       dc.category_name, 
                       dc.description,
                       m.manufacturer_name, 
                       m.contact_person, 
                       m.contact_phone, 
                       m.address
                FROM device d
                LEFT JOIN device_category dc ON d.category_id = dc.category_id
                LEFT JOIN manufacturer m ON d.manufacturer_id = m.manufacturer_id
                ORDER BY d.created_time DESC
                """;
            return jdbcTemplate.query(sql, deviceRowMapper);
        } catch (Exception e) {
            System.err.println("查询所有设备失败: " + e.getMessage());
            return new ArrayList<>();
        }
    }
    //查找设备是否存在
    public boolean existsById(String id) {
        try {
            String sql = "SELECT COUNT(*) FROM device WHERE device_id = ?";
            Integer count = jdbcTemplate.queryForObject(sql, Integer.class, id);
            return count != null && count > 0;
        } catch (Exception e) {
            System.err.println("检查设备存在性失败: " + e.getMessage());
            return false;
        }
    }
    //自动判断 device_id 是否存在，决定调用 insert 还是 update。
    public device save(device d) {
        if (existsById(d.getDevice_id())) {
            return update(d);
        } else {
            return insert(d);
        }
    }
    //删除设备
    public void deleteById(String id) {
        try {
            String sql = "DELETE FROM device WHERE device_id = ?";
            int rows = jdbcTemplate.update(sql, id);
            if (rows == 0) {
                throw new RuntimeException("删除失败，设备ID不存在: " + id);
            }
        } catch (Exception e) {
            throw new RuntimeException("删除设备失败: " + e.getMessage());
        }
    }

    //通过分类id查找设备
    public List<device> findByCategoryId(Long categoryId) {
        try {
            String sql = """
                SELECT d.*, 
                       dc.category_name, 
                       dc.description,
                       m.manufacturer_name, 
                       m.contact_person, 
                       m.contact_phone, 
                       m.address
                FROM device d
                LEFT JOIN device_category dc ON d.category_id = dc.category_id
                LEFT JOIN manufacturer m ON d.manufacturer_id = m.manufacturer_id
                WHERE d.category_id = ?
                ORDER BY d.device_name
                """;
            return jdbcTemplate.query(sql, deviceRowMapper, categoryId);
        } catch (Exception e) {
            System.err.println("按分类查询设备失败: " + e.getMessage());
            return new ArrayList<>();
        }
    }
    //通过制造商id查找
    public List<device> findByManufacturerId(Long manufacturerId) {
        try {
            String sql = """
                SELECT d.*, 
                       dc.category_name, 
                       dc.description,
                       m.manufacturer_name, 
                       m.contact_person, 
                       m.contact_phone, 
                       m.address
                FROM device d
                LEFT JOIN device_category dc ON d.category_id = dc.category_id
                LEFT JOIN manufacturer m ON d.manufacturer_id = m.manufacturer_id
                WHERE d.manufacturer_id = ?
                ORDER BY d.device_name
                """;
            return jdbcTemplate.query(sql, deviceRowMapper, manufacturerId);
        } catch (Exception e) {
            System.err.println("按制造商查询设备失败: " + e.getMessage());
            return new ArrayList<>();
        }
    }
    //通过状态查找
    public List<device> findByStatus(String status) {
        try {
            String sql = """
                SELECT d.*, 
                       dc.category_name, 
                       dc.description,
                       m.manufacturer_name, 
                       m.contact_person, 
                       m.contact_phone, 
                       m.address
                FROM device d
                LEFT JOIN device_category dc ON d.category_id = dc.category_id
                LEFT JOIN manufacturer m ON d.manufacturer_id = m.manufacturer_id
                WHERE d.status = ?
                ORDER BY d.created_time DESC
                """;
            return jdbcTemplate.query(sql, deviceRowMapper, status);
        } catch (Exception e) {
            System.err.println("按状态查询设备失败: " + e.getMessage());
            return new ArrayList<>();
        }
    }
    //模糊查找
    //对名称、型号、规格、位置四个字段进行模糊匹配
    public List<device> searchDevices(String keyword) {
        try {
            String sql = """
                SELECT d.*, 
                       dc.category_name, 
                       dc.description,
                       m.manufacturer_name, 
                       m.contact_person, 
                       m.contact_phone, 
                       m.address
                FROM device d
                LEFT JOIN device_category dc ON d.category_id = dc.category_id
                LEFT JOIN manufacturer m ON d.manufacturer_id = m.manufacturer_id
                WHERE d.device_name LIKE CONCAT('%', ?, '%') 
                   OR d.model LIKE CONCAT('%', ?, '%')
                   OR d.specification LIKE CONCAT('%', ?, '%')
                   OR d.location LIKE CONCAT('%', ?, '%')
                ORDER BY d.device_name
                """;
            return jdbcTemplate.query(sql, deviceRowMapper, keyword, keyword, keyword, keyword);
        } catch (Exception e) {
            System.err.println("搜索设备失败: " + e.getMessage());
            return new ArrayList<>();
        }
    }
    //大批量数据展示
    //使用SQL的LIMIT和OFFSET，防止内存溢出。
    public List<device> findAllWithPagination(int page, int size) {
        try {
            int offset = page * size;
            String sql = """
                SELECT d.*, 
                       dc.category_name, 
                       dc.description,
                       m.manufacturer_name, 
                       m.contact_person, 
                       m.contact_phone, 
                       m.address
                FROM device d
                LEFT JOIN device_category dc ON d.category_id = dc.category_id
                LEFT JOIN manufacturer m ON d.manufacturer_id = m.manufacturer_id
                ORDER BY d.created_time DESC
                LIMIT ? OFFSET ?
                """;
            return jdbcTemplate.query(sql, deviceRowMapper, size, offset);
        } catch (Exception e) {
            System.err.println("分页查询设备失败: " + e.getMessage());
            return new ArrayList<>();
        }
    }
    //统计设备数量
    public long count() {
        try {
            String sql = "SELECT COUNT(*) FROM device";
            return jdbcTemplate.queryForObject(sql, Long.class);
        } catch (Exception e) {
            System.err.println("统计设备数量失败: " + e.getMessage());
            return 0L;
        }
    }
    //更新设备状态
    public int updateDeviceStatus(String deviceId, String status) {
        try {
            String sql = "UPDATE device SET status = ?, updated_time = ? WHERE device_id = ?";
            return jdbcTemplate.update(sql, status, LocalDate.now(), deviceId);
        } catch (Exception e) {
            System.err.println("更新设备状态失败: " + e.getMessage());
            throw new RuntimeException("更新设备状态失败: " + e.getMessage());
        }
    }

    //按分类统计设备
    public Long countByCategory(Long categoryId) {
        try {
            String sql = "SELECT COUNT(*) FROM device WHERE category_id = ?";
            return jdbcTemplate.queryForObject(sql, Long.class, categoryId);
        } catch (Exception e) {
            System.err.println("按分类统计设备失败: " + e.getMessage());
            return 0L;
        }
    }
    //按制造商统计设备
    public Long countByManufacturer(Long manufacturerId) {
        try {
            String sql = "SELECT COUNT(*) FROM device WHERE manufacturer_id = ?";
            return jdbcTemplate.queryForObject(sql, Long.class, manufacturerId);
        } catch (Exception e) {
            System.err.println("按制造商统计设备失败: " + e.getMessage());
            return 0L;
        }
    }
    //按状态统计设备
    public Long countByStatus(String status) {
        try {
            String sql = "SELECT COUNT(*) FROM device WHERE status = ?";
            return jdbcTemplate.queryForObject(sql, Long.class, status);
        } catch (Exception e) {
            System.err.println("按状态统计设备失败: " + e.getMessage());
            return 0L;
        }
    }

    //插入方法
    private device insert(device d) {
        try {
            String sql = """
                INSERT INTO device (
                    device_id, device_name, category_id, model, specification, 
                    manufacturer_id, purchase_date, price, status, location, 
                    warranty_period, created_time, updated_time
                ) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                """;

            Long categoryId = d.getDeviceCategory() != null ? d.getDeviceCategory().getCategory_id() : null;
            Long manufacturerId = d.getManufacturer() != null ? d.getManufacturer().getManufacturer_id() : null;
            String status = d.getStatus() != null ? d.getStatus().name() : EquipmentStatus.IN_STOCK.name();

            jdbcTemplate.update(sql,
                    d.getDevice_id(),
                    d.getDevice_name(),
                    categoryId,
                    d.getModel(),
                    d.getSpecification(),
                    manufacturerId,
                    d.getPurchase_date(),
                    d.getPrice(),
                    status,
                    d.getLocation(),
                    d.getWarranty_period(),
                    d.getCreated_time(),
                    d.getUpdated_time()
            );

            return d;
        } catch (Exception e) {
            throw new RuntimeException("插入设备失败: " + e.getMessage());
        }
    }
    //更新方法
    private device update(device d) {
        try {
            String sql = """
                UPDATE device SET
                    device_name = ?,
                    category_id = ?,
                    model = ?,
                    specification = ?,
                    manufacturer_id = ?,
                    purchase_date = ?,
                    price = ?,
                    status = ?,
                    location = ?,
                    warranty_period = ?,
                    updated_time = ?
                WHERE device_id = ?
                """;

            Long categoryId = d.getDeviceCategory() != null ? d.getDeviceCategory().getCategory_id() : null;
            Long manufacturerId = d.getManufacturer() != null ? d.getManufacturer().getManufacturer_id() : null;
            String status = d.getStatus() != null ? d.getStatus().name() : EquipmentStatus.IN_STOCK.name();

            int rows = jdbcTemplate.update(sql,
                    d.getDevice_name(),
                    categoryId,
                    d.getModel(),
                    d.getSpecification(),
                    manufacturerId,
                    d.getPurchase_date(),
                    d.getPrice(),
                    status,
                    d.getLocation(),
                    d.getWarranty_period(),
                    LocalDate.now(),
                    d.getDevice_id()
            );

            if (rows == 0) {
                throw new RuntimeException("更新失败，设备ID不存在: " + d.getDevice_id());
            }

            return d;
        } catch (Exception e) {
            throw new RuntimeException("更新设备失败: " + e.getMessage());
        }
    }
    //默认分类
    private device_category createDefaultCategory() {
        device_category category = new device_category();
        category.setCategory_id(0L);
        category.setCategory_name("未分类");
        category.setDescription("分类信息缺失");
        return category;
    }
    //默认制造商
    private manufacturer createDefaultManufacturer() {
        manufacturer m = new manufacturer();
        m.setManufacturer_id(0L);
        m.setManufacturer_name("未知厂商");
        m.setContact_person("未知");
        m.setContact_phone("未知");
        m.setAddress("未知");
        return m;
    }

    //通过制造商查找
    public List<device> findByManufacturerName(String manufacturerName) {
        try {
            String sql = """
                SELECT d.*, 
                       dc.category_name, 
                       dc.description,
                       m.manufacturer_name, 
                       m.contact_person, 
                       m.contact_phone, 
                       m.address
                FROM device d
                LEFT JOIN device_category dc ON d.category_id = dc.category_id
                LEFT JOIN manufacturer m ON d.manufacturer_id = m.manufacturer_id
                WHERE m.manufacturer_name LIKE CONCAT('%', ?, '%')
                ORDER BY d.device_name
                """;
            return jdbcTemplate.query(sql, deviceRowMapper, manufacturerName);
        } catch (Exception e) {
            System.err.println("按制造商名称查询设备失败: " + e.getMessage());
            return new ArrayList<>();
        }
    }
    //通过分类查找
    public List<device> findByCategoryName(String categoryName) {
        try {
            String sql = """
                SELECT d.*, 
                       dc.category_name, 
                       dc.description,
                       m.manufacturer_name, 
                       m.contact_person, 
                       m.contact_phone, 
                       m.address
                FROM device d
                LEFT JOIN device_category dc ON d.category_id = dc.category_id
                LEFT JOIN manufacturer m ON d.manufacturer_id = m.manufacturer_id
                WHERE dc.category_name LIKE CONCAT('%', ?, '%')
                ORDER BY d.device_name
                """;
            return jdbcTemplate.query(sql, deviceRowMapper, categoryName);
        } catch (Exception e) {
            System.err.println("按分类名称查询设备失败: " + e.getMessage());
            return new ArrayList<>();
        }
    }

    // 获取即将过保的设备
    public List<device> findWarrantyExpiringSoon(int days) {
        try {
            String sql = """
                SELECT d.*, 
                       dc.category_name, 
                       dc.description,
                       m.manufacturer_name, 
                       m.contact_person, 
                       m.contact_phone, 
                       m.address
                FROM device d
                LEFT JOIN device_category dc ON d.category_id = dc.category_id
                LEFT JOIN manufacturer m ON d.manufacturer_id = m.manufacturer_id
                WHERE DATE_ADD(purchase_date, INTERVAL warranty_period MONTH) 
                      BETWEEN CURDATE() AND DATE_ADD(CURDATE(), INTERVAL ? DAY)
                ORDER BY DATE_ADD(purchase_date, INTERVAL warranty_period MONTH)
                """;
            return jdbcTemplate.query(sql, deviceRowMapper, days);
        } catch (Exception e) {
            System.err.println("查询即将过保设备失败: " + e.getMessage());
            return new ArrayList<>();
        }
    }
}