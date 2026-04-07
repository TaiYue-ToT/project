package com.wyx.device_system_back.service;

import com.wyx.device_system_back.converter.MaintenanceRecordConverter;
import com.wyx.device_system_back.dao.device;
import com.wyx.device_system_back.dao.deviceRepository;
import com.wyx.device_system_back.dao.MaintenanceRecord;
import com.wyx.device_system_back.dao.MaintenanceRecordRepository;
import com.wyx.device_system_back.dao.User;
import com.wyx.device_system_back.dao.UserRepository;
import com.wyx.device_system_back.dto.MaintenanceRecordDTO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
@Transactional
public class MaintenanceRecordServiceImpl implements MaintenanceRecordService {

    @Autowired
    private MaintenanceRecordRepository maintenanceRecordRepository;

    @Autowired
    private deviceRepository deviceRepository;

    @Autowired
    private UserRepository userRepository;

    @Override
    public MaintenanceRecordDTO getMaintenanceRecordById(Long id) {
        try {
            System.out.println("=== 开始查询维修记录 ===");
            System.out.println("维修记录ID: " + id);

            MaintenanceRecord record = maintenanceRecordRepository.findById(id)
                    .orElseThrow(() -> new RuntimeException("维修记录ID " + id + " 不存在"));

            System.out.println("查询到维修记录: " + record.getMaintenanceId());

            return MaintenanceRecordConverter.convertToDTO(record);

        } catch (RuntimeException e) {
            System.err.println("查询错误: " + e.getMessage());
            throw e;
        } catch (Exception e) {
            System.err.println("查询失败: " + e.getMessage());
            throw new RuntimeException("查询维修记录失败: " + e.getMessage());
        }
    }

    @Override
    public List<MaintenanceRecordDTO> getAllMaintenanceRecords() {
        try {
            System.out.println("=== 开始查询所有维修记录 ===");

            List<MaintenanceRecord> records = maintenanceRecordRepository.findAll();

            System.out.println("查询到 " + records.size() + " 条记录");

            List<MaintenanceRecordDTO> dtos = new ArrayList<>();
            for (MaintenanceRecord record : records) {
                dtos.add(MaintenanceRecordConverter.convertToDTO(record));
            }

            return dtos;

        } catch (Exception e) {
            System.err.println("查询失败: " + e.getMessage());
            throw new RuntimeException("查询所有维修记录失败: " + e.getMessage());
        }
    }

    @Override
    public List<MaintenanceRecordDTO> getMaintenanceRecordsByDevice(String deviceId) {
        try {
            System.out.println("=== 开始按设备查询维修记录 ===");
            System.out.println("设备ID: " + deviceId);

            // 检查设备是否存在
            if (!deviceRepository.existsById(deviceId)) {
                throw new RuntimeException("设备ID " + deviceId + " 不存在");
            }

            List<MaintenanceRecord> records = maintenanceRecordRepository.findByDeviceDeviceId(deviceId);

            System.out.println("查询到 " + records.size() + " 条记录");

            List<MaintenanceRecordDTO> dtos = new ArrayList<>();
            for (MaintenanceRecord record : records) {
                dtos.add(MaintenanceRecordConverter.convertToDTO(record));
            }

            return dtos;

        } catch (RuntimeException e) {
            System.err.println("查询错误: " + e.getMessage());
            throw e;
        } catch (Exception e) {
            System.err.println("查询失败: " + e.getMessage());
            throw new RuntimeException("按设备查询维修记录失败: " + e.getMessage());
        }
    }

    @Override
    public List<MaintenanceRecordDTO> getMaintenanceRecordsByUser(Long userId) {
        try {
            System.out.println("=== 开始按用户查询维修记录 ===");
            System.out.println("用户ID: " + userId);

            // 检查用户是否存在 - 将Long转换为Integer
            Integer intUserId = userId != null ? userId.intValue() : null;
            if (intUserId != null && !userRepository.existsById(intUserId)) {
                throw new RuntimeException("用户ID " + userId + " 不存在");
            }

            List<MaintenanceRecord> records = maintenanceRecordRepository.findByReportUserUserId(userId);

            System.out.println("查询到 " + records.size() + " 条记录");

            List<MaintenanceRecordDTO> dtos = new ArrayList<>();
            for (MaintenanceRecord record : records) {
                dtos.add(MaintenanceRecordConverter.convertToDTO(record));
            }

            return dtos;

        } catch (RuntimeException e) {
            System.err.println("查询错误: " + e.getMessage());
            throw e;
        } catch (Exception e) {
            System.err.println("查询失败: " + e.getMessage());
            throw new RuntimeException("按用户查询维修记录失败: " + e.getMessage());
        }
    }

    @Override
    public List<MaintenanceRecordDTO> getMaintenanceRecordsByStatus(String status) {
        try {
            System.out.println("=== 开始按状态查询维修记录 ===");
            System.out.println("状态: " + status);

            MaintenanceRecord.MaintenanceStatus maintenanceStatus = parseMaintenanceStatus(status);

            List<MaintenanceRecord> records = maintenanceRecordRepository.findByMaintenanceStatus(maintenanceStatus);

            System.out.println("查询到 " + records.size() + " 条记录");

            List<MaintenanceRecordDTO> dtos = new ArrayList<>();
            for (MaintenanceRecord record : records) {
                dtos.add(MaintenanceRecordConverter.convertToDTO(record));
            }

            return dtos;

        } catch (RuntimeException e) {
            System.err.println("查询错误: " + e.getMessage());
            throw e;
        } catch (Exception e) {
            System.err.println("查询失败: " + e.getMessage());
            throw new RuntimeException("按状态查询维修记录失败: " + e.getMessage());
        }
    }

    @Override
    public MaintenanceRecord createMaintenanceRecord(MaintenanceRecordDTO maintenanceRecordDTO) {
        try {
            System.out.println("=== 开始创建维修记录 ===");

            // 1. 检查设备是否存在
            device deviceEntity = deviceRepository.findById(maintenanceRecordDTO.getDeviceId())
                    .orElseThrow(() -> new RuntimeException("设备ID " + maintenanceRecordDTO.getDeviceId() + " 不存在"));

            System.out.println("设备验证通过: " + deviceEntity.getDevice_name());

            // 2. 检查用户是否存在
            Integer userId = maintenanceRecordDTO.getReportUserId();
            if (userId == null) {
                throw new RuntimeException("用户ID不能为空");
            }

            User reportUser = userRepository.findById(userId)
                    .orElseThrow(() -> new RuntimeException("用户ID " + userId + " 不存在"));

            System.out.println("用户验证通过: " + reportUser.getUsername());

            // 3. 创建维修记录实体
            MaintenanceRecord record = new MaintenanceRecord();
            record.setDevice(deviceEntity);
            record.setReportUser(reportUser);
            record.setFaultDescription(maintenanceRecordDTO.getFaultDescription());
            record.setReportTime(LocalDateTime.now());
            record.setMaintenanceStatus(MaintenanceRecord.MaintenanceStatus.REPORTED);

            // 4. 保存维修记录
            MaintenanceRecord savedRecord = maintenanceRecordRepository.save(record);

            System.out.println("维修记录创建成功，ID: " + savedRecord.getMaintenanceId());
            System.out.println("=== 维修记录创建结束 ===");

            return savedRecord;

        } catch (RuntimeException e) {
            System.err.println("创建错误: " + e.getMessage());
            throw e;
        } catch (Exception e) {
            System.err.println("创建失败: " + e.getMessage());
            throw new RuntimeException("创建维修记录失败: " + e.getMessage());
        }
    }

    @Override
    public MaintenanceRecord updateMaintenanceRecord(Long id, MaintenanceRecordDTO maintenanceRecordDTO) {
        try {
            System.out.println("=== 开始更新维修记录 ===");
            System.out.println("维修记录ID: " + id);

            // 1. 检查维修记录是否存在
            MaintenanceRecord recordInDB = maintenanceRecordRepository.findById(id)
                    .orElseThrow(() -> new RuntimeException("维修记录ID " + id + " 不存在"));

            System.out.println("找到现有维修记录");

            boolean isUpdated = false;

            // 2. 更新故障描述
            if (maintenanceRecordDTO.getFaultDescription() != null) {
                recordInDB.setFaultDescription(maintenanceRecordDTO.getFaultDescription());
                isUpdated = true;
                System.out.println("更新故障描述");
            }

            // 3. 更新维修结果
            if (maintenanceRecordDTO.getMaintenanceResult() != null) {
                recordInDB.setMaintenanceResult(maintenanceRecordDTO.getMaintenanceResult());
                isUpdated = true;
                System.out.println("更新维修结果");
            }

            // 4. 更新费用
            if (maintenanceRecordDTO.getCost() != null) {
                recordInDB.setCost(maintenanceRecordDTO.getCost());
                isUpdated = true;
                System.out.println("更新费用");
            }

            // 5. 更新维修人员
            if (maintenanceRecordDTO.getMaintenancePerson() != null) {
                recordInDB.setMaintenancePerson(maintenanceRecordDTO.getMaintenancePerson());
                isUpdated = true;
                System.out.println("更新维修人员");
            }

            // 6. 更新联系信息
            if (maintenanceRecordDTO.getContactInfo() != null) {
                recordInDB.setContactInfo(maintenanceRecordDTO.getContactInfo());
                isUpdated = true;
                System.out.println("更新联系信息");
            }

            // 7. 如果没有更新，直接返回
            if (!isUpdated) {
                System.out.println("没有需要更新的字段");
                return recordInDB;
            }

            // 8. 保存更新
            MaintenanceRecord updatedRecord = maintenanceRecordRepository.save(recordInDB);

            System.out.println("维修记录更新成功");
            System.out.println("=== 维修记录更新结束 ===");

            return updatedRecord;

        } catch (RuntimeException e) {
            System.err.println("更新错误: " + e.getMessage());
            throw e;
        } catch (Exception e) {
            System.err.println("更新失败: " + e.getMessage());
            throw new RuntimeException("更新维修记录失败: " + e.getMessage());
        }
    }

    @Override
    public void deleteMaintenanceRecord(Long id) {
        try {
            System.out.println("=== 开始删除维修记录 ===");
            System.out.println("维修记录ID: " + id);

            // 1. 检查维修记录是否存在
            if (!maintenanceRecordRepository.existsById(id)) {
                throw new RuntimeException("维修记录ID " + id + " 不存在");
            }

            // 2. 删除维修记录
            maintenanceRecordRepository.deleteById(id);

            System.out.println("维修记录删除成功");
            System.out.println("=== 维修记录删除结束 ===");

        } catch (RuntimeException e) {
            System.err.println("删除错误: " + e.getMessage());
            throw e;
        } catch (Exception e) {
            System.err.println("删除失败: " + e.getMessage());
            throw new RuntimeException("删除维修记录失败: " + e.getMessage());
        }
    }

    @Override
    public MaintenanceRecord updateMaintenanceStatus(Long id, String status) {
        try {
            System.out.println("=== 开始更新维修状态 ===");
            System.out.println("维修记录ID: " + id);
            System.out.println("新状态: " + status);

            // 1. 检查维修记录是否存在
            MaintenanceRecord recordInDB = maintenanceRecordRepository.findById(id)
                    .orElseThrow(() -> new RuntimeException("维修记录ID " + id + " 不存在"));

            System.out.println("当前状态: " + recordInDB.getMaintenanceStatus().name());

            // 2. 验证状态
            MaintenanceRecord.MaintenanceStatus maintenanceStatus = parseMaintenanceStatus(status);

            // 3. 如果状态相同，直接返回
            if (recordInDB.getMaintenanceStatus() == maintenanceStatus) {
                System.out.println("状态相同，无需更新");
                return recordInDB;
            }

            // 4. 更新状态
            recordInDB.setMaintenanceStatus(maintenanceStatus);

            // 5. 如果状态更新为已完成，设置完成时间
            if (maintenanceStatus == MaintenanceRecord.MaintenanceStatus.COMPLETED) {
                recordInDB.setFinishTime(LocalDateTime.now());
                System.out.println("设置完成时间");
            }

            // 6. 保存更新
            MaintenanceRecord updatedRecord = maintenanceRecordRepository.save(recordInDB);

            System.out.println("维修状态更新成功");
            System.out.println("=== 维修状态更新结束 ===");

            return updatedRecord;

        } catch (RuntimeException e) {
            System.err.println("更新错误: " + e.getMessage());
            throw e;
        } catch (Exception e) {
            System.err.println("更新失败: " + e.getMessage());
            throw new RuntimeException("更新维修状态失败: " + e.getMessage());
        }
    }

    @Override
    public MaintenanceRecord updateMaintenanceResult(Long id, String result, BigDecimal cost, String maintenancePerson) {
        try {
            System.out.println("=== 开始更新维修结果 ===");
            System.out.println("维修记录ID: " + id);

            // 1. 检查维修记录是否存在
            MaintenanceRecord recordInDB = maintenanceRecordRepository.findById(id)
                    .orElseThrow(() -> new RuntimeException("维修记录ID " + id + " 不存在"));

            // 2. 更新维修结果
            recordInDB.setMaintenanceResult(result);
            recordInDB.setCost(cost);
            recordInDB.setMaintenancePerson(maintenancePerson);
            recordInDB.setMaintenanceStatus(MaintenanceRecord.MaintenanceStatus.COMPLETED);
            recordInDB.setFinishTime(LocalDateTime.now());

            System.out.println("设置维修结果: " + result);
            System.out.println("设置费用: " + cost);
            System.out.println("设置维修人员: " + maintenancePerson);
            System.out.println("状态更新为: COMPLETED");

            // 3. 保存更新
            MaintenanceRecord updatedRecord = maintenanceRecordRepository.save(recordInDB);

            System.out.println("维修结果更新成功");
            System.out.println("=== 维修结果更新结束 ===");

            return updatedRecord;

        } catch (RuntimeException e) {
            System.err.println("更新错误: " + e.getMessage());
            throw e;
        } catch (Exception e) {
            System.err.println("更新失败: " + e.getMessage());
            throw new RuntimeException("更新维修结果失败: " + e.getMessage());
        }
    }

    private MaintenanceRecord.MaintenanceStatus parseMaintenanceStatus(String status) {
        try {
            return MaintenanceRecord.MaintenanceStatus.valueOf(status.toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new RuntimeException("无效的维修状态: " + status + "，有效状态为: REPORTED, IN_PROGRESS, COMPLETED");
        }
    }

    // 按设备和状态查询
    public List<MaintenanceRecordDTO> getMaintenanceRecordsByDeviceAndStatus(String deviceId, String status) {
        try {
            System.out.println("=== 开始按设备和状态查询维修记录 ===");
            System.out.println("设备ID: " + deviceId);
            System.out.println("状态: " + status);

            MaintenanceRecord.MaintenanceStatus maintenanceStatus = parseMaintenanceStatus(status);

            List<MaintenanceRecord> records = maintenanceRecordRepository.findByDeviceAndStatus(deviceId, maintenanceStatus);

            System.out.println("查询到 " + records.size() + " 条记录");

            List<MaintenanceRecordDTO> dtos = new ArrayList<>();
            for (MaintenanceRecord record : records) {
                dtos.add(MaintenanceRecordConverter.convertToDTO(record));
            }

            return dtos;

        } catch (RuntimeException e) {
            System.err.println("查询错误: " + e.getMessage());
            throw e;
        } catch (Exception e) {
            System.err.println("查询失败: " + e.getMessage());
            throw new RuntimeException("按设备和状态查询维修记录失败: " + e.getMessage());
        }
    }
}