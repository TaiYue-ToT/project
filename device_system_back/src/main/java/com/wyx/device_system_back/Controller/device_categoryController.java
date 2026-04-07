package com.wyx.device_system_back.Controller;

import com.wyx.device_system_back.Response;
import com.wyx.device_system_back.dao.device_category;
import com.wyx.device_system_back.dto.CategoryResponseDTO;
import com.wyx.device_system_back.dto.device_categoryDTO;
import com.wyx.device_system_back.service.device_categoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
/*
设备分类管理控制层
管理设备的类别
 */
@RestController
public class device_categoryController {
    @Autowired
    private device_categoryService deviceCategoryService;
    //查询接口
    //根据ID获取分类详情
    @GetMapping("/device_category/{id}")
    public Response<device_category> getCategoryById(@PathVariable Long id){
        try {
            device_category category= deviceCategoryService.getCategoryById(id);
            return Response.success(category);
        }catch (RuntimeException e){
            //捕获运行时异常，返回 404 Not Found 状态
            return Response.notFound(e.getMessage());
        }catch (Exception e){
            return Response.error("查询失败:"+e.getMessage());
        }
    }
    //查找所有的分类类型（面向普通用户/设备录入端）
    @GetMapping("/device_category/user/all")
    public Response<List<device_categoryDTO>> getAllCategory() {
        try {
            List<device_categoryDTO> device_categoryDTOS = deviceCategoryService.getAllCategory();
            return Response.success(device_categoryDTOS);
        }catch (Exception e){
            return Response.error("获取分类列表失败:"+e.getMessage());
        }
    }
    //获取所有分类详情（面向管理员）
    @GetMapping("/device_category/admin/all")
    public Response<List<device_category>> getAllCategoryAdmin() {
        try {
            List<device_category> device_categoryS = deviceCategoryService.getAllCategoryAdmin();
            return Response.success(device_categoryS);
        }catch (Exception e){
            return Response.error("获取分类列表失败:"+e.getMessage());
        }
    }
    //增加窗口
    //新增设备分类
    @PostMapping("/device_category")
    public Response<CategoryResponseDTO> addNewDeviceCategory(@RequestBody device_categoryDTO deviceCategoryDTO) {
        try{
            CategoryResponseDTO responseDTO = deviceCategoryService.addNewDeviceCategory(deviceCategoryDTO);
            return Response.success(responseDTO);
        } catch (RuntimeException e) {
            return Response.error(e.getMessage());
        } catch (Exception e) {
            return Response.error("添加分类失败: " + e.getMessage());
        }
    }
    //根据ID删除分类
    @DeleteMapping("/device_category/deleteById/{id}")
    public Response<Void> deleteCategoryById(@PathVariable long id) {
        try {
            deviceCategoryService.deleteCategoryById(id);
            return Response.success("删除成功");
        }catch (RuntimeException e){
            return Response.error(e.getMessage());
        }catch (Exception e){
            return Response.error("删除失败:"+e.getMessage());
        }
    }
    //根据名称删除分类
    @DeleteMapping("/device_category/deleteByName/{name}")
    public Response<Void> deleteCategoryByName(@PathVariable String name){
        try {
            deviceCategoryService.deleteCategoryByName(name);
            return Response.success("删除成功");
        }catch (RuntimeException e){
            return Response.error(e.getMessage());
        }catch (Exception e){
            return Response.error("删除失败:"+e.getMessage());
        }
    }
    //更新分类（不带描述更新）
    @PutMapping("/device_category/notdescription/{id}")
    public Response<device_categoryDTO> updateDeviceCategoryById(@PathVariable long id,@RequestParam(required = false)String name){
        try{
            device_categoryDTO deviceCategoryDTO = deviceCategoryService.updateDeviceCategoryById(id,name);
            return Response.success(deviceCategoryDTO);
        }catch (RuntimeException e) {
            return Response.error(e.getMessage());
        }catch(Exception e){
            return Response.error("更新失败:"+e.getMessage());
        }
    }
    //更新分类（带描述更新）
    @PutMapping("/device_category/description/{id}")
    public Response<device_categoryDTO> updateDeviceCategoryById(@PathVariable long id,@RequestParam(required = false)String name,@RequestParam(required = false)String description){
        try{
            device_categoryDTO deviceCategoryDTO = deviceCategoryService.updateDeviceCategoryById(id,name,description);
            return Response.success(deviceCategoryDTO);
        }catch (RuntimeException e) {
            return Response.error(e.getMessage());
        }catch(Exception e){
            return Response.error("更新失败:"+e.getMessage());
        }
    }
}
