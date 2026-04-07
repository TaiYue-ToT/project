package com.wyx.device_system_back.converter;

import com.wyx.device_system_back.dao.manufacturer;
import com.wyx.device_system_back.dto.manufacturerDTO;
/*
 供应商信息转换器
 实现供应商实体类 (Entity) 与传输对象 (DTO) 的互相转换。
 确保供应商联系人等信息的规范化传输。
 */
public class manufacturerConverter{
    /*
     实体转 DTO (Entity -> DTO)
     在设备详情页或供应商列表页，展示厂家的名称、地址及售后联系方式。
     */
    public static manufacturerDTO convertManufacturer(manufacturer manufacturernew){
        manufacturerDTO manufacturerDTOnew=new manufacturerDTO();
        // 提取核心联系信息
        manufacturerDTOnew.setManufacturer_name(manufacturernew.getManufacturer_name());
        manufacturerDTOnew.setAddress(manufacturernew.getAddress());
        manufacturerDTOnew.setContact_person(manufacturernew.getContact_person());
        manufacturerDTOnew.setContact_phone(manufacturernew.getContact_phone());
        return manufacturerDTOnew;
    }
    /*
     DTO 转实体 (DTO -> Entity)
     管理员在后台新增或修改供应商信息时，将表单数据封装为实体类以进行持久化保存。
     */
    public static manufacturer convertManufacturer(manufacturerDTO manufacturerDTOnew){
        manufacturer manufacturernew=new manufacturer();
        manufacturernew.setManufacturer_name(manufacturerDTOnew.getManufacturer_name());
        manufacturernew.setAddress(manufacturerDTOnew.getAddress());
        manufacturernew.setContact_person(manufacturerDTOnew.getContact_person());
        manufacturernew.setContact_phone(manufacturerDTOnew.getContact_phone());
        return manufacturernew;
    }
}
