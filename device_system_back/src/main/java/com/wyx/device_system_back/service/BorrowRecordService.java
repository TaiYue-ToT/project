package com.wyx.device_system_back.service;

import com.wyx.device_system_back.dao.BorrowRecord;
import com.wyx.device_system_back.dao.BorrowStatus;
import com.wyx.device_system_back.dto.BorrowRecordDTO;
import com.wyx.device_system_back.dto.BorrowRecordResponseDTO;

import java.util.List;

public interface BorrowRecordService {

    // 创建借用记录
    BorrowRecord createBorrowRecord(BorrowRecordDTO borrowRecordDTO);

    // 归还设备
    BorrowRecord returnDevice(Integer recordId);

    // 根据ID获取借用记录
    BorrowRecord getBorrowRecordById(Integer recordId);

    // 获取所有借用记录
    List<BorrowRecord> getAllBorrowRecords();

    // 根据用户ID获取借用记录
    List<BorrowRecord> getBorrowRecordsByUserId(Integer userId);

    // 根据设备ID获取借用记录
    List<BorrowRecord> getBorrowRecordsByDeviceId(String deviceId);

    // 根据状态获取借用记录
    List<BorrowRecord> getBorrowRecordsByStatus(String status);

    // 获取用户正在借用的设备
    List<BorrowRecord> getUserBorrowingRecords(Integer userId);

    // 获取超期未归还的记录
    List<BorrowRecord> getOverdueRecords();

    // 检查设备是否可借用
    boolean isDeviceAvailable(String deviceId);

    // 更新借用记录
    BorrowRecord updateBorrowRecord(Integer recordId, BorrowRecordDTO borrowRecordDTO);

    // 删除借用记录
    void deleteBorrowRecord(Integer recordId);

    
}