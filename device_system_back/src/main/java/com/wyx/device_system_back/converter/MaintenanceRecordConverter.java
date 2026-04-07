package com.wyx.device_system_back.converter;

import com.wyx.device_system_back.dao.MaintenanceRecord;
import com.wyx.device_system_back.dao.device;
import com.wyx.device_system_back.dto.MaintenanceRecordDTO;
/*
 维修记录转换器
 将维修记录实体类转换为 DTO，整合了设备信息和用户信息。
 */
public class MaintenanceRecordConverter {

    public static MaintenanceRecordDTO convertToDTO(MaintenanceRecord record) {
        // 健壮性检查：防止传入空对象导致空指针异常
        if (record == null) {
            return null;
        }

        MaintenanceRecordDTO dto = new MaintenanceRecordDTO();
        dto.setMaintenanceId(record.getMaintenanceId());
        //关联处理：设备信息
        //从设备对象中提取 ID 和 名称，前端报修单上就能直接显示“报修的是哪台设备”
        if (record.getDevice() != null) {
            dto.setDeviceId(record.getDevice().getDevice_id());
            dto.setDeviceName(record.getDevice().getDevice_name());
        }

        dto.setFaultDescription(record.getFaultDescription());
        // 关联处理：报修人信息
        // 记录ID，提取用户名，方便管理员查看是谁提交的报修
        if (record.getReportUser() != null) {
            dto.setReportUserId(record.getReportUser().getUserId());
            dto.setReportUserName(record.getReportUser().getUsername()); // 假设User实体有getUsername方法
        }
        //状态与时间处理
        dto.setReportTime(record.getReportTime());
        //使用 .name() 获取枚举的字符串表示
        dto.setMaintenanceStatus(record.getMaintenanceStatus().name());
        dto.setMaintenanceResult(record.getMaintenanceResult());
        //费用与结算
        dto.setCost(record.getCost());
        dto.setFinishTime(record.getFinishTime());
        //维修人员信息
        dto.setMaintenancePerson(record.getMaintenancePerson());
        dto.setContactInfo(record.getContactInfo());

        return dto;
    }
}