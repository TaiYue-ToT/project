package com.wyx.device_system_back.converter;

import com.wyx.device_system_back.dao.BorrowRecord;
import com.wyx.device_system_back.dao.User;
import com.wyx.device_system_back.dto.BorrowRecordResponseDTO;
import org.springframework.stereotype.Component;
/*
 借用记录转换器
 将复杂的“数据库实体(DAO)”平铺展开，转换为前端易于展示的“数据传输对象(DTO)”。
 实现了多表关联后的数据解构。
 */
@Component
public class BorrowRecordConverter {
    /*
     将 BorrowRecord 实体转换为前端专用的 ResponseDTO
     BorrowRecord 内部包含了 User 和 Device 对象，直接返回会产生嵌套 JSON
     且包含敏感信息。转换后，前端可以直接拿取 userName、deviceName 等平级字段，降低解析难度。
     */
    public static BorrowRecordResponseDTO toResponseDTO(BorrowRecord borrowRecord) {
        if (borrowRecord == null) {
            return null;
        }

        BorrowRecordResponseDTO dto = new BorrowRecordResponseDTO();
        // 1. 基本属性复制
        dto.setRecordId(borrowRecord.getRecordId());
        dto.setDeviceId(borrowRecord.getDeviceId());

        // 2. 处理“多对一”关联：获取设备名称
        // 防空判断。体现了代码的健壮性。
        if (borrowRecord.getDevice() != null) {
            dto.setDeviceName(borrowRecord.getDevice().getDevice_name());
        } else {
            // 如果设备关联为空，设置默认值或通过其他方式获取
            dto.setDeviceName("未知设备");
        }

        // 3. 处理“多对一”关联：获取借用人信息
        // 从 User 对象中提取 realName，而不是直接把整个 User 对象发给前端。
        User user = borrowRecord.getUser();
        if (user != null) {
            dto.setUserId(user.getUserId());
            dto.setUserName(user.getRealName());
        }
        // 4. 时间字段处理
        dto.setBorrowTime(borrowRecord.getBorrowTime());
        dto.setExpectedReturn(borrowRecord.getExpectedReturn());
        dto.setActualReturn(borrowRecord.getActualReturn());
        // 5. 枚举/状态处理
        // 将后端的逻辑状态（如：BORROWING）转换为易读的中文名称。
        dto.setBorrowStatus(borrowRecord.getBorrowStatus().getChineseName());
        dto.setPurpose(borrowRecord.getPurpose());

        return dto;
    }
}