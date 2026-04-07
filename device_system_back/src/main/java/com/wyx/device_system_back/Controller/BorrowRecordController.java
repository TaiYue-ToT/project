package com.wyx.device_system_back.Controller;

import com.wyx.device_system_back.Response;
import com.wyx.device_system_back.converter.BorrowRecordConverter;
import com.wyx.device_system_back.dao.BorrowRecord;
import com.wyx.device_system_back.dto.BorrowRecordDTO;
import com.wyx.device_system_back.dto.BorrowRecordResponseDTO;
import com.wyx.device_system_back.service.BorrowRecordService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;
/*
借用记录控制层
负责接收前端关于设备借还的 HTTP 请求，调用 Service 层处理业务，并返回统一的 JSON 结果。
 */
@RestController
@RequestMapping("/borrow")
public class BorrowRecordController {

    @Autowired
    private BorrowRecordService borrowRecordService;

    // 创建借用记录
    @PostMapping("/create")
    public Response<BorrowRecordResponseDTO> createBorrowRecord(@RequestBody BorrowRecordDTO borrowRecordDTO) {
        try {
            //调用Service层执行创建逻辑（内部包含设备状态检查）
            BorrowRecord borrowRecord = borrowRecordService.createBorrowRecord(borrowRecordDTO);
            //将 DAO 实体对象转换为DTO响应对象，隐藏敏感字段
            BorrowRecordResponseDTO responseDTO = BorrowRecordConverter.toResponseDTO(borrowRecord);
            return Response.success(responseDTO, "借用记录创建成功");
        } catch (IllegalArgumentException e) {
            //业务逻辑异常（如设备已被借走）
            return Response.badRequest(e.getMessage());
        } catch (Exception e) {
            // 系统级异常
            return Response.error("创建借用记录失败: " + e.getMessage());
        }
    }

    // 归还设备
    @PutMapping("/return/{recordId}")
    public Response<BorrowRecordResponseDTO> returnDevice(@PathVariable Integer recordId) {
        try {
            // 执行归还逻辑：更新借用记录状态，并释放设备资源
            BorrowRecord borrowRecord = borrowRecordService.returnDevice(recordId);
            BorrowRecordResponseDTO responseDTO = BorrowRecordConverter.toResponseDTO(borrowRecord);
            return Response.success(responseDTO, "设备归还成功");
        } catch (IllegalArgumentException e) {
            return Response.badRequest(e.getMessage());
        } catch (Exception e) {
            return Response.error("设备归还失败: " + e.getMessage());
        }
    }

    // 获取所有借用记录
    @GetMapping("/all")
    public Response<List<BorrowRecordResponseDTO>> getAllBorrowRecords() {
        try {
            List<BorrowRecord> borrowRecords = borrowRecordService.getAllBorrowRecords();
            // 使用 Stream 流将 Entity 列表批量转换为 DTO 列表
            List<BorrowRecordResponseDTO> responseDTOs = borrowRecords.stream()
                    .map(BorrowRecordConverter::toResponseDTO)
                    .collect(Collectors.toList());
            return Response.success(responseDTOs);
        } catch (Exception e) {
            return Response.error("获取借用记录失败: " + e.getMessage());
        }
    }

    // 根据ID获取借用记录
    @GetMapping("/{recordId}")
    public Response<BorrowRecordResponseDTO> getBorrowRecordById(@PathVariable Integer recordId) {
        try {
            BorrowRecord borrowRecord = borrowRecordService.getBorrowRecordById(recordId);
            BorrowRecordResponseDTO responseDTO = BorrowRecordConverter.toResponseDTO(borrowRecord);
            return Response.success(responseDTO);
        } catch (IllegalArgumentException e) {
            return Response.notFound(e.getMessage());
        } catch (Exception e) {
            return Response.error("获取借用记录失败: " + e.getMessage());
        }
    }

    // 根据用户ID获取借用记录
    @GetMapping("/user/{userId}")
    public Response<List<BorrowRecordResponseDTO>> getBorrowRecordsByUserId(@PathVariable Integer userId) {
        try {
            List<BorrowRecord> borrowRecords = borrowRecordService.getBorrowRecordsByUserId(userId);
            List<BorrowRecordResponseDTO> responseDTOs = borrowRecords.stream()
                    .map(BorrowRecordConverter::toResponseDTO)
                    .collect(Collectors.toList());
            return Response.success(responseDTOs);
        } catch (IllegalArgumentException e) {
            return Response.notFound(e.getMessage());
        } catch (Exception e) {
            return Response.error("获取用户借用记录失败: " + e.getMessage());
        }
    }

    // 根据设备ID获取借用记录
    @GetMapping("/device/{deviceId}")
    public Response<List<BorrowRecordResponseDTO>> getBorrowRecordsByDeviceId(@PathVariable String deviceId) {
        try {
            List<BorrowRecord> borrowRecords = borrowRecordService.getBorrowRecordsByDeviceId(deviceId);
            List<BorrowRecordResponseDTO> responseDTOs = borrowRecords.stream()
                    .map(BorrowRecordConverter::toResponseDTO)
                    .collect(Collectors.toList());
            return Response.success(responseDTOs);
        } catch (IllegalArgumentException e) {
            return Response.notFound(e.getMessage());
        } catch (Exception e) {
            return Response.error("获取设备借用记录失败: " + e.getMessage());
        }
    }

    // 根据状态获取借用记录
    @GetMapping("/status/{status}")
    public Response<List<BorrowRecordResponseDTO>> getBorrowRecordsByStatus(@PathVariable String status) {
        try {
            List<BorrowRecord> borrowRecords = borrowRecordService.getBorrowRecordsByStatus(status);
            List<BorrowRecordResponseDTO> responseDTOs = borrowRecords.stream()
                    .map(BorrowRecordConverter::toResponseDTO)
                    .collect(Collectors.toList());
            return Response.success(responseDTOs);
        } catch (Exception e) {
            return Response.error("获取状态借用记录失败: " + e.getMessage());
        }
    }

    // 获取用户正在借用的设备
    @GetMapping("/user/{userId}/borrowing")
    public Response<List<BorrowRecordResponseDTO>> getUserBorrowingRecords(@PathVariable Integer userId) {
        try {
            List<BorrowRecord> borrowRecords = borrowRecordService.getUserBorrowingRecords(userId);
            List<BorrowRecordResponseDTO> responseDTOs = borrowRecords.stream()
                    .map(BorrowRecordConverter::toResponseDTO)
                    .collect(Collectors.toList());
            return Response.success(responseDTOs);
        } catch (IllegalArgumentException e) {
            return Response.notFound(e.getMessage());
        } catch (Exception e) {
            return Response.error("获取用户借用中设备失败: " + e.getMessage());
        }
    }

    // 获取超期未归还记录
    @GetMapping("/overdue")
    public Response<List<BorrowRecordResponseDTO>> getOverdueRecords() {
        try {
            List<BorrowRecord> borrowRecords = borrowRecordService.getOverdueRecords();
            List<BorrowRecordResponseDTO> responseDTOs = borrowRecords.stream()
                    .map(BorrowRecordConverter::toResponseDTO)
                    .collect(Collectors.toList());
            return Response.success(responseDTOs);
        } catch (Exception e) {
            return Response.error("获取超期记录失败: " + e.getMessage());
        }
    }

    // 检查设备是否可借用
    @GetMapping("/check/{deviceId}")
    public Response<Boolean> checkDeviceAvailability(@PathVariable String deviceId) {
        try {
            boolean available = borrowRecordService.isDeviceAvailable(deviceId);
            return Response.success(available);
        } catch (Exception e) {
            return Response.error("检查设备可用性失败: " + e.getMessage());
        }
    }

    // 更新借用记录
    @PutMapping("/update/{recordId}")
    public Response<BorrowRecordResponseDTO> updateBorrowRecord(@PathVariable Integer recordId, @RequestBody BorrowRecordDTO borrowRecordDTO) {
        try {
            BorrowRecord borrowRecord = borrowRecordService.updateBorrowRecord(recordId, borrowRecordDTO);
            BorrowRecordResponseDTO responseDTO = BorrowRecordConverter.toResponseDTO(borrowRecord);
            return Response.success(responseDTO, "借用记录更新成功");
        } catch (IllegalArgumentException e) {
            return Response.badRequest(e.getMessage());
        } catch (Exception e) {
            return Response.error("更新借用记录失败: " + e.getMessage());
        }
    }

    // 删除借用记录
    @DeleteMapping("/delete/{recordId}")
    public Response<String> deleteBorrowRecord(@PathVariable Integer recordId) {
        try {
            borrowRecordService.deleteBorrowRecord(recordId);
            return Response.success("借用记录删除成功");
        } catch (IllegalArgumentException e) {
            return Response.notFound(e.getMessage());
        } catch (Exception e) {
            return Response.error("删除借用记录失败: " + e.getMessage());
        }
    }


}