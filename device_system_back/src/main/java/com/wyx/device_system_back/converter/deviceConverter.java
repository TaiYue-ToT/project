package com.wyx.device_system_back.converter;

import com.wyx.device_system_back.dao.device;
import com.wyx.device_system_back.dto.*;
/*
 设备实体转换器
 将底层的设备实体(device)映射为多种不同的DTO。
 “视图过滤”，根据请求者的身份（用户或管理员）和展示需求（详情或简略列表），动态决定返回的数据量。
 */
public class deviceConverter {
    /*
     通用转换 - 基础DTO
     用于系统内部通用的设备数据传输。
     */
    public static deviceDTO DeviceConverter(device Device){
        deviceDTO DeviceDTO=new deviceDTO();
        //跨表取值。从关联的 Manufacturer 实体中提取 ID
        DeviceDTO.setManufacturer_id(Device.getManufacturer().getManufacturer_id());
        DeviceDTO.setDevice_name(Device.getDevice_name());
        DeviceDTO.setLocation(Device.getLocation());
        DeviceDTO.setModel(Device.getModel());
        //调用枚举类的 getChineseName()
        DeviceDTO.setStatus(Device.getStatus().getChineseName());
        DeviceDTO.setSpecification(Device.getSpecification());
        DeviceDTO.setCategory_id(Device.getDeviceCategory().getCategory_id());
        DeviceDTO.setPurchase_date(Device.getPurchase_date());
        DeviceDTO.setWarranty_period(Device.getWarranty_period());
        DeviceDTO.setCreated_time(Device.getCreated_time());
        DeviceDTO.setUpdated_time(Device.getUpdated_time());
        DeviceDTO.setPrice(Device.getPrice());
        return DeviceDTO;
    }
    /*
     用户详情视图转换
     “扁平化”处理。将关联表的 category_name 和 manufacturer_name 直接放入 DTO，
     方便前端直接显示，无需前端再次发起查询请求。
     */
    public static deviceDTO_forUser deviceForConverter(device Device){
        deviceDTO_forUser deviceDTOFor=new deviceDTO_forUser();
        deviceDTOFor.setDevice_id(Device.getDevice_id());
        deviceDTOFor.setDevice_name(Device.getDevice_name());
        deviceDTOFor.setModel(Device.getModel());
        deviceDTOFor.setSpecification(Device.getSpecification());
        deviceDTOFor.setStatus(Device.getStatus().getChineseName());
        deviceDTOFor.setLocation(Device.getLocation());
        deviceDTOFor.setCategory_name(Device.getDeviceCategory().getCategory_name());
        deviceDTOFor.setDescription(Device.getDeviceCategory().getDescription());
        deviceDTOFor.setManufacturer_name(Device.getManufacturer().getManufacturer_name());
        return deviceDTOFor;
    }
    /*
     管理员详情视图转换（最全字段）
     用于管理员后台管理设备
     */
    public static deviceDTO_forAdmin deviceForConverterAdmin(device Device){
        deviceDTO_forAdmin deviceDTOForAdmin=new deviceDTO_forAdmin();
        deviceDTOForAdmin.setDevice_id(Device.getDevice_id());
        deviceDTOForAdmin.setDevice_name(Device.getDevice_name());
        deviceDTOForAdmin.setModel(Device.getModel());
        deviceDTOForAdmin.setPurchase_date(Device.getPurchase_date());
        deviceDTOForAdmin.setPrice(Device.getPrice());
        deviceDTOForAdmin.setStatus(Device.getStatus().getChineseName());
        deviceDTOForAdmin.setLocation(Device.getLocation());
        deviceDTOForAdmin.setWarranty_period(Device.getWarranty_period());
        deviceDTOForAdmin.setCreated_time(Device.getCreated_time());
        deviceDTOForAdmin.setUpdated_time(Device.getUpdated_time());
        deviceDTOForAdmin.setCategory_name(Device.getDeviceCategory().getCategory_name());
        deviceDTOForAdmin.setCategory_id(Device.getDeviceCategory().getCategory_id());
        deviceDTOForAdmin.setDescription(Device.getDeviceCategory().getDescription());
        deviceDTOForAdmin.setManufacturer_id(Device.getManufacturer().getManufacturer_id());
        deviceDTOForAdmin.setManufacturer_name(Device.getManufacturer().getManufacturer_name());
        deviceDTOForAdmin.setContact_person(Device.getManufacturer().getContact_person());
        deviceDTOForAdmin.setContact_phone(Device.getManufacturer().getContact_phone());
        deviceDTOForAdmin.setAddress(Device.getManufacturer().getAddress());
        return deviceDTOForAdmin;
    }
    /*
     管理员简略列表转换
     用于后台设备列表展示，只保留关键索引和状态，提升大批量数据的加载速度。
     */
    public static deviceDTO_forAdmin_Simple deviceDTOForAdminSimpleConverter(device Device){
        deviceDTO_forAdmin_Simple deviceDTOForAdminSimple=new deviceDTO_forAdmin_Simple();
        deviceDTOForAdminSimple.setDevice_id(Device.getDevice_id());
        deviceDTOForAdminSimple.setDevice_name(Device.getDevice_name());
        deviceDTOForAdminSimple.setCategory_id(Device.getDeviceCategory().getCategory_id());
        deviceDTOForAdminSimple.setManufacturer_id(Device.getManufacturer().getManufacturer_id());
        deviceDTOForAdminSimple.setModel(Device.getModel());
        deviceDTOForAdminSimple.setSpecification(Device.getSpecification());
        deviceDTOForAdminSimple.setStatus(Device.getStatus().getChineseName());
        deviceDTOForAdminSimple.setLocation(Device.getLocation());
        deviceDTOForAdminSimple.setPurchase_date(Device.getPurchase_date());
        deviceDTOForAdminSimple.setWarranty_period(Device.getWarranty_period());
        deviceDTOForAdminSimple.setCreated_time(Device.getCreated_time());
        deviceDTOForAdminSimple.setUpdated_time(Device.getUpdated_time());
        deviceDTOForAdminSimple.setPrice(Device.getPrice());
        return deviceDTOForAdminSimple;
    }
    /*
     用户简略列表转换
     用于前端普通用户查询列表，只返回 ID、名称、型号、状态和位置，最大限度节省流量。
     */
    public static deviceDTO_forUser_Simple deviceDTOForUserSimpleConverter(device Device){
        deviceDTO_forUser_Simple deviceDTOForUserSimple=new deviceDTO_forUser_Simple();
        deviceDTOForUserSimple.setDevice_id(Device.getDevice_id());
        deviceDTOForUserSimple.setDevice_name(Device.getDevice_name());
        deviceDTOForUserSimple.setModel(Device.getModel());
        deviceDTOForUserSimple.setSpecification(Device.getSpecification());
        deviceDTOForUserSimple.setLocation(Device.getLocation());
        deviceDTOForUserSimple.setStatus(Device.getStatus().getChineseName());
        return deviceDTOForUserSimple;
    }
}
