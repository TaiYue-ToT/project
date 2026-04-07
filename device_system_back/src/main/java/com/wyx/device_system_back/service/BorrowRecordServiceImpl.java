package com.wyx.device_system_back.service;

import com.wyx.device_system_back.converter.BorrowRecordConverter;
import com.wyx.device_system_back.dao.*;
import com.wyx.device_system_back.dto.BorrowRecordDTO;
import com.wyx.device_system_back.dto.BorrowRecordResponseDTO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class BorrowRecordServiceImpl implements BorrowRecordService {

    @Autowired
    private BorrowRecordRepository borrowRecordRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private deviceRepository deviceRepository;  // 注意：这里是小写d，与您代码中一致

    @Override
    @Transactional
    public BorrowRecord createBorrowRecord(BorrowRecordDTO borrowRecordDTO) {
        // 检查设备是否存在 - 使用SQL查询
        device deviceEntity = deviceRepository.findById(borrowRecordDTO.getDeviceId())
                .orElseThrow(() -> new IllegalArgumentException("设备不存在: " + borrowRecordDTO.getDeviceId()));

        // 检查用户是否存在
        Optional<User> userOptional = userRepository.findById(borrowRecordDTO.getUserId());
        if (userOptional.isEmpty()) {
            throw new IllegalArgumentException("用户不存在: " + borrowRecordDTO.getUserId());
        }
        User user = userOptional.get();

        // 检查设备是否可借用
        if (!isDeviceAvailable(borrowRecordDTO.getDeviceId())) {
            throw new IllegalArgumentException("设备当前不可借用: " + borrowRecordDTO.getDeviceId());
        }

        // 检查预计归还日期
        if (borrowRecordDTO.getExpectedReturn().isBefore(LocalDate.now())) {
            throw new IllegalArgumentException("预计归还日期不能早于当前日期");
        }



        // 创建借用记录对象
        BorrowRecord borrowRecord = new BorrowRecord(
                borrowRecordDTO.getDeviceId(),
                user,
                borrowRecordDTO.getExpectedReturn(),
                borrowRecordDTO.getPurpose()

        );

        // 设置借用时间
        borrowRecord.setBorrowTime(LocalDateTime.now());
        borrowRecord.setBorrowStatus(BorrowStatus.BORROWING);

        deviceEntity.setStatus(EquipmentStatus.LENT_OUT);
        deviceRepository.save(deviceEntity);
        // 保存到数据库
        return borrowRecordRepository.save(borrowRecord);
    }

    @Override
    @Transactional
    public BorrowRecord returnDevice(Integer recordId) {
        Optional<BorrowRecord> recordOptional = borrowRecordRepository.findById(recordId);
        if (recordOptional.isEmpty()) {
            throw new IllegalArgumentException("借用记录不存在: " + recordId);
        }

        BorrowRecord borrowRecord = recordOptional.get();

        if (borrowRecord.getBorrowStatus() == BorrowStatus.RETURNED) {
            throw new IllegalArgumentException("设备已归还");
        }

        device deviceEntity = deviceRepository.findById(borrowRecord.getDeviceId())
                .orElseThrow(() -> new IllegalArgumentException("关联设备不存在，ID: " + borrowRecord.getDeviceId()));

        borrowRecord.setActualReturn(LocalDateTime.now());
        borrowRecord.setBorrowStatus(BorrowStatus.RETURNED);

        deviceEntity.setStatus(EquipmentStatus.IN_STOCK);
        deviceRepository.save(deviceEntity);

        return borrowRecordRepository.save(borrowRecord);
    }

    @Override
    public BorrowRecord getBorrowRecordById(Integer recordId) {
        Optional<BorrowRecord> recordOptional = borrowRecordRepository.findById(recordId);
        if (recordOptional.isEmpty()) {
            throw new IllegalArgumentException("借用记录不存在: " + recordId);
        }
        return recordOptional.get();
    }

    @Override
    public List<BorrowRecord> getAllBorrowRecords() {
        return borrowRecordRepository.findAll();
    }

    @Override
    public List<BorrowRecord> getBorrowRecordsByUserId(Integer userId) {
        // 检查用户是否存在
        if (!userRepository.existsById(userId)) {
            throw new IllegalArgumentException("用户不存在: " + userId);
        }
        return borrowRecordRepository.findByUserUserId(userId);
    }

    @Override
    public List<BorrowRecord> getBorrowRecordsByDeviceId(String deviceId) {
        // 检查设备是否存在
        if (!deviceRepository.existsById(deviceId)) {
            throw new IllegalArgumentException("设备不存在: " + deviceId);
        }
        return borrowRecordRepository.findByDeviceId(deviceId);
    }

    @Override
    public List<BorrowRecord> getBorrowRecordsByStatus(String status) {
        BorrowStatus borrowStatus = BorrowStatus.fromChinese(status);
        return borrowRecordRepository.findByBorrowStatus(borrowStatus);
    }

    @Override
    public List<BorrowRecord> getUserBorrowingRecords(Integer userId) {
        if (!userRepository.existsById(userId)) {
            throw new IllegalArgumentException("用户不存在: " + userId);
        }
        return borrowRecordRepository.findUserBorrowingRecords(userId);
    }

    @Override
    public List<BorrowRecord> getOverdueRecords() {
        return borrowRecordRepository.findOverdueRecords(LocalDate.now());
    }

    @Override
    public boolean isDeviceAvailable(String deviceId) {
        return !borrowRecordRepository.isDeviceBorrowed(deviceId);
    }

    @Override
    @Transactional
    public BorrowRecord updateBorrowRecord(Integer recordId, BorrowRecordDTO borrowRecordDTO) {
        Optional<BorrowRecord> recordOptional = borrowRecordRepository.findById(recordId);
        if (recordOptional.isEmpty()) {
            throw new IllegalArgumentException("借用记录不存在: " + recordId);
        }

        BorrowRecord existingRecord = recordOptional.get();

        // 只能更新未归还的记录
        if (existingRecord.getBorrowStatus() == BorrowStatus.RETURNED) {
            throw new IllegalArgumentException("已归还的记录不能修改");
        }

        // 更新预计归还日期
        if (borrowRecordDTO.getExpectedReturn() != null) {
            if (borrowRecordDTO.getExpectedReturn().isBefore(LocalDate.now())) {
                throw new IllegalArgumentException("预计归还日期不能早于当前日期");
            }
            existingRecord.setExpectedReturn(borrowRecordDTO.getExpectedReturn());
        }

        // 更新借用目的
        if (borrowRecordDTO.getPurpose() != null) {
            existingRecord.setPurpose(borrowRecordDTO.getPurpose());
        }

        return borrowRecordRepository.save(existingRecord);
    }

    @Override
    @Transactional
    public void deleteBorrowRecord(Integer recordId) {
        if (!borrowRecordRepository.existsById(recordId)) {
            throw new IllegalArgumentException("借用记录不存在: " + recordId);
        }
        borrowRecordRepository.deleteById(recordId);
    }


}