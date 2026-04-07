package com.wyx.device_system_back.service;

import com.wyx.device_system_back.converter.deviceConverter;
import com.wyx.device_system_back.dao.*;
import com.wyx.device_system_back.dto.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Service
public class deviceServiceImpl implements deviceService {

    @Autowired
    private deviceRepository deviceRepository;

    @Autowired
    private device_categoryRepository deviceCategoryRepository;

    @Autowired
    private manufacturerRepository manufacturerRepository;

    @Override
    public deviceDTO_forUser getDeviceById(String id) {
        try {
            device d = deviceRepository.findById(id)
                    .orElseThrow(() -> new RuntimeException("设备ID " + id + " 不存在"));
            return deviceConverter.deviceForConverter(d);
        } catch (RuntimeException e) {
            throw e;
        } catch (Exception e) {
            throw new RuntimeException("查询设备失败: " + e.getMessage());
        }
    }

    @Override
    public List<deviceDTO_forUser> getDeviceAll() {
        try {
            List<device> devices = deviceRepository.findAll();
            List<deviceDTO_forUser> deviceDTO_forUsers = new ArrayList<>();
            for (device d : devices) {
                deviceDTO_forUsers.add(deviceConverter.deviceForConverter(d));
            }
            return deviceDTO_forUsers;
        } catch (Exception e) {
            throw new RuntimeException("获取所有设备失败: " + e.getMessage());
        }
    }

    @Override
    public deviceDTO_forAdmin getDeviceByIdAdmin(String id) {
        try {
            device d = deviceRepository.findById(id)
                    .orElseThrow(() -> new RuntimeException("设备ID " + id + " 不存在"));
            return deviceConverter.deviceForConverterAdmin(d);
        } catch (RuntimeException e) {
            throw e;
        } catch (Exception e) {
            throw new RuntimeException("查询设备(管理员)失败: " + e.getMessage());
        }
    }

    @Override
    public List<deviceDTO_forAdmin> getDeviceAllAdmin() {
        try {
            List<device> devices = deviceRepository.findAll();
            List<deviceDTO_forAdmin> deviceDTOForAdmins = new ArrayList<>();
            for (device d : devices) {
                deviceDTOForAdmins.add(deviceConverter.deviceForConverterAdmin(d));
            }
            return deviceDTOForAdmins;
        } catch (Exception e) {
            throw new RuntimeException("获取所有设备(管理员)失败: " + e.getMessage());
        }
    }

    @Override
    public deviceDTO_forUser_Simple getDeviceByIdSim(String id) {
        try {
            device d = deviceRepository.findById(id)
                    .orElseThrow(() -> new RuntimeException("设备ID " + id + " 不存在"));
            return deviceConverter.deviceDTOForUserSimpleConverter(d);
        } catch (RuntimeException e) {
            throw e;
        } catch (Exception e) {
            throw new RuntimeException("查询设备(简化版)失败: " + e.getMessage());
        }
    }

    @Override
    public List<deviceDTO_forUser_Simple> getDeviceAllSim() {
        try {
            List<device> devices = deviceRepository.findAll();
            List<deviceDTO_forUser_Simple> deviceDTO_forUsers = new ArrayList<>();
            for (device d : devices) {
                deviceDTO_forUsers.add(deviceConverter.deviceDTOForUserSimpleConverter(d));
            }
            return deviceDTO_forUsers;
        } catch (Exception e) {
            throw new RuntimeException("获取所有设备(简化版)失败: " + e.getMessage());
        }
    }

    @Override
    public deviceDTO_forAdmin_Simple getDeviceByIdAdminSim(String id) {
        try {
            device d = deviceRepository.findById(id)
                    .orElseThrow(() -> new RuntimeException("设备ID " + id + " 不存在"));
            return deviceConverter.deviceDTOForAdminSimpleConverter(d);
        } catch (RuntimeException e) {
            throw e;
        } catch (Exception e) {
            throw new RuntimeException("查询设备(管理员简化版)失败: " + e.getMessage());
        }
    }

    @Override
    public List<deviceDTO_forAdmin_Simple> getDeviceAllAdminSim() {
        try {
            List<device> devices = deviceRepository.findAll();
            List<deviceDTO_forAdmin_Simple> deviceDTOForAdmins = new ArrayList<>();
            for (device d : devices) {
                deviceDTOForAdmins.add(deviceConverter.deviceDTOForAdminSimpleConverter(d));
            }
            return deviceDTOForAdmins;
        } catch (Exception e) {
            throw new RuntimeException("获取所有设备(管理员简化版)失败: " + e.getMessage());
        }
    }

    @Override
    @Transactional
    public device createDevice(deviceDTO deviceDTO) {
        try {
            System.out.println("=== 开始创建设备 ===");

            // 1. 验证设备ID是否已存在
            if (deviceRepository.existsById(deviceDTO.getDevice_id())) {
                throw new IllegalArgumentException("设备ID " + deviceDTO.getDevice_id() + " 已存在");
            }

            // 2. 验证必填字段
            if (deviceDTO.getDevice_name() == null || deviceDTO.getDevice_name().trim().isEmpty()) {
                throw new IllegalArgumentException("设备名称不能为空");
            }

            if (deviceDTO.getModel() == null || deviceDTO.getModel().trim().isEmpty()) {
                throw new IllegalArgumentException("设备型号不能为空");
            }

            // 3. 查找分类
            device_category category = deviceCategoryRepository.findById(deviceDTO.getCategory_id())
                    .orElseThrow(() -> new IllegalArgumentException("分类ID " + deviceDTO.getCategory_id() + " 不存在"));

            System.out.println("找到分类: " + category.getCategory_name());

            // 4. 查找制造商
            manufacturer manufacturer = manufacturerRepository.findById(deviceDTO.getManufacturer_id())
                    .orElseThrow(() -> new IllegalArgumentException("制造商ID " + deviceDTO.getManufacturer_id() + " 不存在"));

            System.out.println("找到制造商: " + manufacturer.getManufacturer_name());

            // 5. 创建设备实体
            device newDevice = new device();
            newDevice.setDevice_id(deviceDTO.getDevice_id());
            newDevice.setDevice_name(deviceDTO.getDevice_name());
            newDevice.setDeviceCategory(category);
            newDevice.setManufacturer(manufacturer);
            newDevice.setModel(deviceDTO.getModel());
            newDevice.setSpecification(deviceDTO.getSpecification());
            newDevice.setPurchase_date(deviceDTO.getPurchase_date());
            newDevice.setPrice(deviceDTO.getPrice());
            newDevice.setLocation(deviceDTO.getLocation());
            newDevice.setWarranty_period(deviceDTO.getWarranty_period());

            // 6. 设置设备状态
            if (deviceDTO.getStatus() != null && !deviceDTO.getStatus().trim().isEmpty()) {
                try {
                    EquipmentStatus status = EquipmentStatus.valueOf(deviceDTO.getStatus().toUpperCase());
                    newDevice.setStatus(status);
                } catch (IllegalArgumentException e) {
                    throw new IllegalArgumentException("无效的设备状态: " + deviceDTO.getStatus() +
                            "，有效状态为: IN_STOCK, BORROWED, MAINTENANCE, SCRAPPED");
                }
            } else {
                newDevice.setStatus(EquipmentStatus.IN_STOCK);
            }

            // 7. 设置时间
            newDevice.setCreated_time(LocalDate.now());
            newDevice.setUpdated_time(LocalDate.now());

            System.out.println("设备实体准备完成，开始保存...");

            // 8. 保存设备
            device savedDevice = deviceRepository.save(newDevice);

            System.out.println("设备保存成功，ID: " + savedDevice.getDevice_id());
            System.out.println("=== 设备创建结束 ===");

            return savedDevice;

        } catch (IllegalArgumentException e) {
            System.err.println("参数错误: " + e.getMessage());
            throw e;
        } catch (Exception e) {
            System.err.println("创建设备失败: " + e.getMessage());
            e.printStackTrace();
            throw new RuntimeException("创建设备失败: " + e.getMessage());
        }
    }

    @Override
    @Transactional
    public device updateDevice(String id, deviceDTO deviceDTO) {
        try {
            System.out.println("=== 开始更新设备 ===");
            System.out.println("设备ID: " + id);

            // 1. 查找现有设备
            device existingDevice = deviceRepository.findById(id)
                    .orElseThrow(() -> new IllegalArgumentException("设备ID " + id + " 不存在"));

            System.out.println("找到现有设备: " + existingDevice.getDevice_name());

            boolean isUpdated = false;

            // 2. 更新设备名称
            if (deviceDTO.getDevice_name() != null && !deviceDTO.getDevice_name().trim().isEmpty()) {
                if (!deviceDTO.getDevice_name().equals(existingDevice.getDevice_name())) {
                    existingDevice.setDevice_name(deviceDTO.getDevice_name());
                    isUpdated = true;
                    System.out.println("更新设备名称: " + deviceDTO.getDevice_name());
                }
            }

            // 3. 更新型号
            if (deviceDTO.getModel() != null && !deviceDTO.getModel().trim().isEmpty()) {
                if (!deviceDTO.getModel().equals(existingDevice.getModel())) {
                    existingDevice.setModel(deviceDTO.getModel());
                    isUpdated = true;
                    System.out.println("更新型号: " + deviceDTO.getModel());
                }
            }

            // 4. 更新规格
            if (deviceDTO.getSpecification() != null) {
                if (!deviceDTO.getSpecification().equals(existingDevice.getSpecification())) {
                    existingDevice.setSpecification(deviceDTO.getSpecification());
                    isUpdated = true;
                    System.out.println("更新规格");
                }
            }

            // 5. 更新购买日期
            if (deviceDTO.getPurchase_date() != null) {
                if (!deviceDTO.getPurchase_date().equals(existingDevice.getPurchase_date())) {
                    existingDevice.setPurchase_date(deviceDTO.getPurchase_date());
                    isUpdated = true;
                    System.out.println("更新购买日期: " + deviceDTO.getPurchase_date());
                }
            }

            // 6. 更新价格
            if (deviceDTO.getPrice() != null) {
                if (!deviceDTO.getPrice().equals(existingDevice.getPrice())) {
                    existingDevice.setPrice(deviceDTO.getPrice());
                    isUpdated = true;
                    System.out.println("更新价格: " + deviceDTO.getPrice());
                }
            }

            // 7. 更新位置
            if (deviceDTO.getLocation() != null) {
                if (!deviceDTO.getLocation().equals(existingDevice.getLocation())) {
                    existingDevice.setLocation(deviceDTO.getLocation());
                    isUpdated = true;
                    System.out.println("更新位置: " + deviceDTO.getLocation());
                }
            }

            // 8. 更新保修期
            if (deviceDTO.getWarranty_period() != 0) {
                if (deviceDTO.getWarranty_period() != existingDevice.getWarranty_period()) {
                    existingDevice.setWarranty_period(deviceDTO.getWarranty_period());
                    isUpdated = true;
                    System.out.println("更新保修期: " + deviceDTO.getWarranty_period() + "个月");
                }
            }

            // 9. 更新分类
            if (deviceDTO.getCategory_id() != 0) {
                if (existingDevice.getDeviceCategory() == null ||
                        deviceDTO.getCategory_id() != existingDevice.getDeviceCategory().getCategory_id()) {

                    device_category category = deviceCategoryRepository.findById(deviceDTO.getCategory_id())
                            .orElseThrow(() -> new IllegalArgumentException("分类ID " + deviceDTO.getCategory_id() + " 不存在"));

                    existingDevice.setDeviceCategory(category);
                    isUpdated = true;
                    System.out.println("更新分类: " + category.getCategory_name());
                }
            }

            // 10. 更新制造商
            if (deviceDTO.getManufacturer_id() != 0) {
                if (existingDevice.getManufacturer() == null ||
                        deviceDTO.getManufacturer_id() != existingDevice.getManufacturer().getManufacturer_id()) {

                    manufacturer manufacturer = manufacturerRepository.findById(deviceDTO.getManufacturer_id())
                            .orElseThrow(() -> new IllegalArgumentException("制造商ID " + deviceDTO.getManufacturer_id() + " 不存在"));

                    existingDevice.setManufacturer(manufacturer);
                    isUpdated = true;
                    System.out.println("更新制造商: " + manufacturer.getManufacturer_name());
                }
            }

            // 11. 更新状态
            if (deviceDTO.getStatus() != null && !deviceDTO.getStatus().trim().isEmpty()) {
                try {
                    EquipmentStatus newStatus = EquipmentStatus.valueOf(deviceDTO.getStatus().toUpperCase());
                    if (existingDevice.getStatus() != newStatus) {
                        existingDevice.setStatus(newStatus);
                        isUpdated = true;
                        System.out.println("更新状态: " + newStatus.getChineseName());
                    }
                } catch (IllegalArgumentException e) {
                    throw new IllegalArgumentException("无效的设备状态: " + deviceDTO.getStatus() +
                            "，有效状态为: IN_STOCK, BORROWED, MAINTENANCE, SCRAPPED");
                }
            }

            // 12. 如果没有任何更新，直接返回现有设备
            if (!isUpdated) {
                System.out.println("没有需要更新的字段");
                return existingDevice;
            }

            // 13. 更新修改时间
            existingDevice.setUpdated_time(LocalDate.now());
            System.out.println("更新修改时间: " + existingDevice.getUpdated_time());

            // 14. 保存更新
            device updatedDevice = deviceRepository.save(existingDevice);

            System.out.println("设备更新成功");
            System.out.println("=== 设备更新结束 ===");

            return updatedDevice;

        } catch (IllegalArgumentException e) {
            System.err.println("参数错误: " + e.getMessage());
            throw e;
        } catch (Exception e) {
            System.err.println("更新设备失败: " + e.getMessage());
            e.printStackTrace();
            throw new RuntimeException("更新设备失败: " + e.getMessage());
        }
    }

    @Override
    @Transactional
    public void deleteDevice(String id) {
        try {
            System.out.println("=== 开始删除设备 ===");
            System.out.println("设备ID: " + id);

            // 1. 检查设备是否存在
            if (!deviceRepository.existsById(id)) {
                throw new IllegalArgumentException("设备ID " + id + " 不存在");
            }

            // 2. 删除设备
            deviceRepository.deleteById(id);

            System.out.println("设备删除成功");
            System.out.println("=== 设备删除结束 ===");

        } catch (IllegalArgumentException e) {
            System.err.println("参数错误: " + e.getMessage());
            throw e;
        } catch (Exception e) {
            System.err.println("删除设备失败: " + e.getMessage());
            e.printStackTrace();
            throw new RuntimeException("删除设备失败: " + e.getMessage());
        }
    }

    @Override
    @Transactional
    public device updateDeviceStatus(String id, String status) {
        try {
            System.out.println("=== 开始更新设备状态 ===");
            System.out.println("设备ID: " + id);
            System.out.println("新状态: " + status);

            // 1. 查找现有设备
            device existingDevice = deviceRepository.findById(id)
                    .orElseThrow(() -> new IllegalArgumentException("设备ID " + id + " 不存在"));

            System.out.println("当前状态: " + existingDevice.getStatus().getChineseName());

            // 2. 验证状态
            EquipmentStatus newStatus;
            try {
                newStatus = EquipmentStatus.valueOf(status.toUpperCase());
            } catch (IllegalArgumentException e) {
                throw new IllegalArgumentException("无效的设备状态: " + status +
                        "，有效状态为: IN_STOCK, BORROWED, MAINTENANCE, SCRAPPED");
            }

            // 3. 如果状态相同，直接返回
            if (existingDevice.getStatus() == newStatus) {
                System.out.println("状态相同，无需更新");
                return existingDevice;
            }

            // 4. 更新状态
            existingDevice.setStatus(newStatus);
            existingDevice.setUpdated_time(LocalDate.now());

            System.out.println("状态更新为: " + newStatus.getChineseName());

            // 5. 保存更新
            device updatedDevice = deviceRepository.save(existingDevice);

            System.out.println("设备状态更新成功");
            System.out.println("=== 设备状态更新结束 ===");

            return updatedDevice;

        } catch (IllegalArgumentException e) {
            System.err.println("参数错误: " + e.getMessage());
            throw e;
        } catch (Exception e) {
            System.err.println("更新设备状态失败: " + e.getMessage());
            e.printStackTrace();
            throw new RuntimeException("更新设备状态失败: " + e.getMessage());
        }
    }

    //按分类查询设备
    public List<deviceDTO_forUser> getDevicesByCategoryId(Long categoryId) {
        try {
            List<device> devices = deviceRepository.findByCategoryId(categoryId);
            List<deviceDTO_forUser> deviceDTO_forUsers = new ArrayList<>();
            for (device d : devices) {
                deviceDTO_forUsers.add(deviceConverter.deviceForConverter(d));
            }
            return deviceDTO_forUsers;
        } catch (Exception e) {
            throw new RuntimeException("按分类查询设备失败: " + e.getMessage());
        }
    }

    //按制造商查询设备
    public List<deviceDTO_forUser> getDevicesByManufacturerId(Long manufacturerId) {
        try {
            List<device> devices = deviceRepository.findByManufacturerId(manufacturerId);
            List<deviceDTO_forUser> deviceDTO_forUsers = new ArrayList<>();
            for (device d : devices) {
                deviceDTO_forUsers.add(deviceConverter.deviceForConverter(d));
            }
            return deviceDTO_forUsers;
        } catch (Exception e) {
            throw new RuntimeException("按制造商查询设备失败: " + e.getMessage());
        }
    }

    //按状态查询设备
    public List<deviceDTO_forUser> getDevicesByStatus(String status) {
        try {
            List<device> devices = deviceRepository.findByStatus(status);
            List<deviceDTO_forUser> deviceDTO_forUsers = new ArrayList<>();
            for (device d : devices) {
                deviceDTO_forUsers.add(deviceConverter.deviceForConverter(d));
            }
            return deviceDTO_forUsers;
        } catch (Exception e) {
            throw new RuntimeException("按状态查询设备失败: " + e.getMessage());
        }
    }

    //搜索设备
    public List<deviceDTO_forUser> searchDevices(String keyword) {
        try {
            List<device> devices = deviceRepository.searchDevices(keyword);
            List<deviceDTO_forUser> deviceDTO_forUsers = new ArrayList<>();
            for (device d : devices) {
                deviceDTO_forUsers.add(deviceConverter.deviceForConverter(d));
            }
            return deviceDTO_forUsers;
        } catch (Exception e) {
            throw new RuntimeException("搜索设备失败: " + e.getMessage());
        }
    }

    //分页查询设备
    public List<deviceDTO_forUser> getDevicesWithPagination(int page, int size) {
        try {
            List<device> devices = deviceRepository.findAllWithPagination(page, size);
            List<deviceDTO_forUser> deviceDTO_forUsers = new ArrayList<>();
            for (device d : devices) {
                deviceDTO_forUsers.add(deviceConverter.deviceForConverter(d));
            }
            return deviceDTO_forUsers;
        } catch (Exception e) {
            throw new RuntimeException("分页查询设备失败: " + e.getMessage());
        }
    }

    //统计设备总数
    public long getDeviceCount() {
        try {
            return deviceRepository.count();
        } catch (Exception e) {
            throw new RuntimeException("统计设备数量失败: " + e.getMessage());
        }
    }
}