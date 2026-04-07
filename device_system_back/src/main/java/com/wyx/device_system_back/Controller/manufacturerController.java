package com.wyx.device_system_back.Controller;

import com.wyx.device_system_back.Response;
import com.wyx.device_system_back.converter.device_categoryConverter;
import com.wyx.device_system_back.converter.manufacturerConverter;
import com.wyx.device_system_back.dao.device_category;
import com.wyx.device_system_back.dao.manufacturer;
import com.wyx.device_system_back.dto.device_categoryDTO;
import com.wyx.device_system_back.dto.manufacturerDTO;
import com.wyx.device_system_back.service.manufacturerService;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

import java.util.List;
/*
 供应商/生产商管理控制层
 管理设备的来源信息
 */
@RestController
public class manufacturerController {
    @Autowired
    private manufacturerService ManufacturerService;

    //根据ID获取供应商信息
    //返回的是 DTO 保护了后端字段（如可能的创建时间、逻辑删除位等）
    @GetMapping("/manufacturer/{id}")
    public Response<manufacturerDTO> getManufacturerById(@PathVariable Long id){
        return Response.success(ManufacturerService.getManufacturerById(id));
    }
    //获取所有供应商（普通用户视图）
    //用于设备详情页展示该设备由哪家公司生产。
    @GetMapping("/manufacturer/user/all")
    public Response<List<manufacturerDTO>> getAllManufacturer(){
        return Response.success(ManufacturerService.getAllManufacturer());
    }
    //获取所有供应商（管理员详细视图）
    //管理员视图返回完整的实体类（Entity），包含联系人电话、地址等详细维护信息。
    @GetMapping("/manufacturer/admin/all")
    public Response<List<manufacturer>> getAllManufacturerAdmin(){
        return Response.success(ManufacturerService.getAllManufacturerAdmin());
    }
    //新增供应商
    //返回类型为 Long。新增成功后返回自增的主键 ID，便于前端跳转或关联。
    @PostMapping("/manufacturer/add")
    public Response<Long> addNewManufacturer(@RequestBody manufacturerDTO manufacturerDTO_new)throws IllegalAccessException{
        return Response.success(ManufacturerService.addNewManufacturer(manufacturerDTO_new));
    }
    //删除供应商
    @DeleteMapping("/manufacturer/delete/{id}")
    public Response<Void> deleteManufacturerById(@PathVariable long id) {
        try {
            ManufacturerService.deleteManufacturer(id);
            return Response.success("删除成功");
        }catch (RuntimeException e){
            return Response.error(e.getMessage());
        }catch (Exception e){
            return Response.error("删除失败:"+e.getMessage());
        }
    }
    //更新供应商信息
    //允许部分字段更新
    @PutMapping("/manufacturer/update/{id}")
    public Response<manufacturerDTO> updateManufacturerById(@PathVariable long id,@RequestParam(required = false)String name,@RequestParam(required = false)String person,@RequestParam(required = false)String phone,@RequestParam(required = false)String address){
        try{
            manufacturerDTO ManufacturerDTO = ManufacturerService.updateManufacturerById(id,name,person,phone,address);
            return Response.success(ManufacturerDTO);
        }catch (RuntimeException e) {
            return Response.error(e.getMessage());
        }catch(Exception e){
            return Response.error("更新失败:"+e.getMessage());
        }
    }
}
