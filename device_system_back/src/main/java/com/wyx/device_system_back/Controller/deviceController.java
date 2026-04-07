package com.wyx.device_system_back.Controller;

import com.wyx.device_system_back.Response;
import com.wyx.device_system_back.dao.device;
import com.wyx.device_system_back.dto.*;
import com.wyx.device_system_back.service.deviceService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
/*
设备管理控制层
实现设备的增删改查（CRUD），并根据用户角色返回不同精度的设备数据
*/
@RestController
public class deviceController {
    @Autowired
    private deviceService DeviceService;

    // 1. 查询业务（多视图切换）


    //用户视图 - 获取设备详情
    @GetMapping("/device/usergetdevice/{id}")
    public Response<deviceDTO_forUser>getDeviceById(@PathVariable String id){
        try{
            deviceDTO_forUser deviceDTOex= DeviceService.getDeviceById(id);
            return Response.success(deviceDTOex);
        }catch (RuntimeException e){
            return  Response.notFound(e.getMessage());
        }catch (Exception e){
            return Response.error("查询失败:"+e.getMessage());
        }
    }
    @GetMapping("/device/usergetdevice/all")
    public Response<List<deviceDTO_forUser>>getDeviceAll(){
        try{
            List<deviceDTO_forUser> deviceDTOS=DeviceService.getDeviceAll();
            return Response.success(deviceDTOS);
        }catch (RuntimeException e){
            return  Response.notFound(e.getMessage());
        }catch (Exception e){
            return Response.error("查询失败:"+e.getMessage());
        }
    }
    //管理员视图 - 获取完整设备详情
    //管理员后台查看设备，包含所有管理字段
    @GetMapping("/device/admingetdevice/{id}")
    public Response<deviceDTO_forAdmin>getDeviceByIdAdmin(@PathVariable String id){
        try{
            deviceDTO_forAdmin deviceDTOForAdmin= DeviceService.getDeviceByIdAdmin(id);
            return Response.success(deviceDTOForAdmin);
        }catch (RuntimeException e){
            return Response.notFound(e.getMessage());
        }catch (Exception e){
            return Response.error("查询失败:"+e.getMessage());
        }
    }
    @GetMapping("/device/admingetdevice/all")
    public Response<List<deviceDTO_forAdmin>>getDeviceAllAdmin(){
        try{
            List<deviceDTO_forAdmin> deviceDTOS=DeviceService.getDeviceAllAdmin();
            return Response.success(deviceDTOS);
        }catch (RuntimeException e){
            return  Response.notFound(e.getMessage());
        }catch (Exception e){
            return Response.error("查询失败:"+e.getMessage());
        }
    }
    /*
    极简视图（Simple View）用于列表展示
    “懒加载”思想。在展示长列表时，只传输关键 ID 和名称，减少网络带宽消耗，提升页面渲染速度。
     */
    @GetMapping("/device/usergetdevice/Sim/{id}")
    public Response<deviceDTO_forUser_Simple>getDeviceByIdSim(@PathVariable String id){
        try{
            deviceDTO_forUser_Simple deviceDTOex= DeviceService.getDeviceByIdSim(id);
            return Response.success(deviceDTOex);
        }catch (RuntimeException e){
            return  Response.notFound(e.getMessage());
        }catch (Exception e){
            return Response.error("查询失败:"+e.getMessage());
        }
    }
    @GetMapping("/device/usergetdevice/Sim/all")
    public Response<List<deviceDTO_forUser_Simple>>getDeviceAllSim(){
        try{
            List<deviceDTO_forUser_Simple> deviceDTOS=DeviceService.getDeviceAllSim();
            return Response.success(deviceDTOS);
        }catch (RuntimeException e){
            return  Response.notFound(e.getMessage());
        }catch (Exception e){
            return Response.error("查询失败:"+e.getMessage());
        }
    }
    @GetMapping("/device/admingetdevice/Sim/{id}")
    public Response<deviceDTO_forAdmin_Simple>getDeviceByIdAdminSim(@PathVariable String id){
        try{
            deviceDTO_forAdmin_Simple deviceDTOForAdmin= DeviceService.getDeviceByIdAdminSim(id);
            return Response.success(deviceDTOForAdmin);
        }catch (RuntimeException e){
            return Response.notFound(e.getMessage());
        }catch (Exception e){
            return Response.error("查询失败:"+e.getMessage());
        }
    }
    @GetMapping("/device/admingetdevice/Sim/all")
    public Response<List<deviceDTO_forAdmin_Simple>>getDeviceAllAdminSim(){
        try{
            List<deviceDTO_forAdmin_Simple> deviceDTOS=DeviceService.getDeviceAllAdminSim();
            return Response.success(deviceDTOS);
        }catch (RuntimeException e){
            return  Response.notFound(e.getMessage());
        }catch (Exception e){
            return Response.error("查询失败:"+e.getMessage());
        }
    }
    // 2. 管理业务（增删改）

    //创建新设备
    @PostMapping("/admin/create")
    public Response<device> createDevice(@RequestBody deviceDTO deviceDTO) {
        try {
            device createdDevice = DeviceService.createDevice(deviceDTO);
            return Response.success(createdDevice, "设备创建成功");
        } catch (IllegalArgumentException e) {
            return Response.badRequest(e.getMessage());
        } catch (Exception e) {
            return Response.error("设备创建失败: " + e.getMessage());
        }
    }

    // 更新设备信息
    @PutMapping("/admin/update/{id}")
    public Response<device> updateDevice(@PathVariable String id, @RequestBody deviceDTO deviceDTO) {
        try {
            device updatedDevice = DeviceService.updateDevice(id, deviceDTO);
            return Response.success(updatedDevice, "设备更新成功");
        } catch (IllegalArgumentException e) {
            return Response.notFound(e.getMessage());
        } catch (Exception e) {
            return Response.error("设备更新失败: " + e.getMessage());
        }
    }

    // 删除设备
    @DeleteMapping("/admin/delete/{id}")
    public Response<String> deleteDevice(@PathVariable String id) {
        try {
            DeviceService.deleteDevice(id);
            return Response.success("设备删除成功");
        } catch (IllegalArgumentException e) {
            return Response.notFound(e.getMessage());
        } catch (Exception e) {
            return Response.error("设备删除失败: " + e.getMessage());
        }
    }

    // 修改设备状态（报修、报废、在库等）
    //Patch 局部修改（只改一个状态字段），更加符合 RESTful 规范，且性能更好
    @PatchMapping("/admin/status/{id}")
    public Response<device> updateDeviceStatus(@PathVariable String id, @RequestParam String status) {
        try {
            device updatedDevice = DeviceService.updateDeviceStatus(id, status);
            return Response.success(updatedDevice, "设备状态更新成功");
        } catch (IllegalArgumentException e) {
            return Response.badRequest(e.getMessage());
        } catch (Exception e) {
            return Response.error("设备状态更新失败: " + e.getMessage());
        }
    }
}

