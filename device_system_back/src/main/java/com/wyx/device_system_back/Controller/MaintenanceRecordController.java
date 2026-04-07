package com.wyx.device_system_back.Controller;

import com.wyx.device_system_back.Response;
import com.wyx.device_system_back.dao.MaintenanceRecord;
import com.wyx.device_system_back.dto.MaintenanceRecordDTO;
import com.wyx.device_system_back.service.MaintenanceRecordService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
/*
 设备维修管理控制层
 记录设备从故障申报、维修过程跟踪到维修完成（含费用与责任人）的全过程。
*/
@RestController
@RequestMapping("/maintenance")
public class MaintenanceRecordController {

    @Autowired
    private MaintenanceRecordService maintenanceRecordService;

    // 1. 查询业务（多维度检索）

    //根据 ID 获取单条维修记录
    @GetMapping("/{id}")
    public Response<MaintenanceRecordDTO> getMaintenanceRecordById(@PathVariable Long id) {
        try {
            MaintenanceRecordDTO recordDTO = maintenanceRecordService.getMaintenanceRecordById(id);
            return Response.success(recordDTO);
        } catch (RuntimeException e) {
            return Response.notFound(e.getMessage());
        } catch (Exception e) {
            return Response.error("查询失败: " + e.getMessage());
        }
    }
    //获取所有维修记录
    @GetMapping("/all")
    public Response<List<MaintenanceRecordDTO>> getAllMaintenanceRecords() {
        try {
            List<MaintenanceRecordDTO> records = maintenanceRecordService.getAllMaintenanceRecords();
            return Response.success(records);
        } catch (Exception e) {
            return Response.error("查询失败: " + e.getMessage());
        }
    }
    //根据设备id获取记录
    @GetMapping("/device/{deviceId}")
    public Response<List<MaintenanceRecordDTO>> getMaintenanceRecordsByDevice(@PathVariable String deviceId) {
        try {
            List<MaintenanceRecordDTO> records = maintenanceRecordService.getMaintenanceRecordsByDevice(deviceId);
            return Response.success(records);
        } catch (Exception e) {
            return Response.error("查询失败: " + e.getMessage());
        }
    }
    //根据用户id获取记录
    @GetMapping("/user/{userId}")
    public Response<List<MaintenanceRecordDTO>> getMaintenanceRecordsByUser(@PathVariable Long userId) {
        try {
            List<MaintenanceRecordDTO> records = maintenanceRecordService.getMaintenanceRecordsByUser(userId);
            return Response.success(records);
        } catch (Exception e) {
            return Response.error("查询失败: " + e.getMessage());
        }
    }
    //按状态筛选（如：待维修、维修中、已完成）
    @GetMapping("/status/{status}")
    public Response<List<MaintenanceRecordDTO>> getMaintenanceRecordsByStatus(@PathVariable String status) {
        try {
            List<MaintenanceRecordDTO> records = maintenanceRecordService.getMaintenanceRecordsByStatus(status);
            return Response.success(records);
        } catch (RuntimeException e) {
            return Response.badRequest(e.getMessage());
        } catch (Exception e) {
            return Response.error("查询失败: " + e.getMessage());
        }
    }
    //2. 流程处理（增删改

    //创建维修记录（即：报修申请）
    @PostMapping("/create")
    public Response<MaintenanceRecord> createMaintenanceRecord(@RequestBody MaintenanceRecordDTO maintenanceRecordDTO) {
        try {
            MaintenanceRecord createdRecord = maintenanceRecordService.createMaintenanceRecord(maintenanceRecordDTO);
            return Response.success(createdRecord, "维修记录创建成功");
        } catch (RuntimeException e) {
            return Response.badRequest(e.getMessage());
        } catch (Exception e) {
            return Response.error("维修记录创建失败: " + e.getMessage());
        }
    }
    //更新维修记录
    @PutMapping("/update/{id}")
    public Response<MaintenanceRecord> updateMaintenanceRecord(@PathVariable Long id, @RequestBody MaintenanceRecordDTO maintenanceRecordDTO) {
        try {
            MaintenanceRecord updatedRecord = maintenanceRecordService.updateMaintenanceRecord(id, maintenanceRecordDTO);
            return Response.success(updatedRecord, "维修记录更新成功");
        } catch (RuntimeException e) {
            return Response.notFound(e.getMessage());
        } catch (Exception e) {
            return Response.error("维修记录更新失败: " + e.getMessage());
        }
    }
    //删除维修记录
    @DeleteMapping("/delete/{id}")
    public Response<String> deleteMaintenanceRecord(@PathVariable Long id) {
        try {
            maintenanceRecordService.deleteMaintenanceRecord(id);
            return Response.success("维修记录删除成功");
        } catch (RuntimeException e) {
            return Response.notFound(e.getMessage());
        } catch (Exception e) {
            return Response.error("维修记录删除失败: " + e.getMessage());
        }
    }
    //更新维修状态（手动切换过程状态）
    @PatchMapping("/status/{id}")
    public Response<MaintenanceRecord> updateMaintenanceStatus(@PathVariable Long id, @RequestParam String status) {
        try {
            MaintenanceRecord updatedRecord = maintenanceRecordService.updateMaintenanceStatus(id, status);
            return Response.success(updatedRecord, "维修状态更新成功");
        } catch (RuntimeException e) {
            return Response.badRequest(e.getMessage());
        } catch (Exception e) {
            return Response.error("维修状态更新失败: " + e.getMessage());
        }
    }
    //维修完成确认
    //使用 BigDecimal 处理金额（cost）
    @PatchMapping("/complete/{id}")
    public Response<MaintenanceRecord> completeMaintenance(@PathVariable Long id, @RequestParam String result,@RequestParam BigDecimal cost, @RequestParam String maintenancePerson) {
        try {
            //// 记录最终结果、费用和维修人员
            MaintenanceRecord updatedRecord = maintenanceRecordService.updateMaintenanceResult(id, result, cost, maintenancePerson);
            return Response.success(updatedRecord, "维修完成信息更新成功");
        } catch (RuntimeException e) {
            return Response.badRequest(e.getMessage());
        } catch (Exception e) {
            return Response.error("维修完成信息更新失败: " + e.getMessage());
        }
    }
}