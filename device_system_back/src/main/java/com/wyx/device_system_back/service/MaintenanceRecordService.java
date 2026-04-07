package com.wyx.device_system_back.service;

import com.wyx.device_system_back.dao.MaintenanceRecord;
import com.wyx.device_system_back.dto.MaintenanceRecordDTO;

import java.math.BigDecimal;
import java.util.List;

public interface MaintenanceRecordService {
    //通过id查询
    MaintenanceRecordDTO getMaintenanceRecordById(Long id);
    //获取所有
    List<MaintenanceRecordDTO> getAllMaintenanceRecords();
    //通过设备查询
    List<MaintenanceRecordDTO> getMaintenanceRecordsByDevice(String deviceId);
    //通过用户查询
    List<MaintenanceRecordDTO> getMaintenanceRecordsByUser(Long userId);
    //通过状态查询
    List<MaintenanceRecordDTO> getMaintenanceRecordsByStatus(String status);
    //添加
    MaintenanceRecord createMaintenanceRecord(MaintenanceRecordDTO maintenanceRecordDTO);
    //更新
    MaintenanceRecord updateMaintenanceRecord(Long id, MaintenanceRecordDTO maintenanceRecordDTO);
    //删除
    void deleteMaintenanceRecord(Long id);
    //更新状态
    MaintenanceRecord updateMaintenanceStatus(Long id, String status);
    //更新结果
    MaintenanceRecord updateMaintenanceResult(Long id, String result, BigDecimal cost, String maintenancePerson);
}