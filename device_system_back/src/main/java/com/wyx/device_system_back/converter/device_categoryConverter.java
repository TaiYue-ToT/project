package com.wyx.device_system_back.converter;

import com.wyx.device_system_back.dao.device_category;
import com.wyx.device_system_back.dto.device_categoryDTO;
/*
 设备分类转换器
 实现设备分类实体（Entity）与传输对象（DTO）之间的双向转换。
 不直接向前端暴露底层的表结构。
 */
public class device_categoryConverter {
    /*
     将数据库实体(Entity) 转换为 传输对象(DTO)
     从数据库查出分类信息后，返回给前端展示。
     在简单的下拉列表展示中，前端只需要名称；如果是编辑场景，则需要补充 ID。
     */
    public static device_categoryDTO convertDeviceCategory(device_category deviceCategory){
        device_categoryDTO deviceCategoryDTO=new device_categoryDTO();
        deviceCategoryDTO.setCategory_name(deviceCategory.getCategory_name());
        deviceCategoryDTO.setDescription(deviceCategory.getDescription());
        return deviceCategoryDTO;
    }
    /*
     将传输对象(DTO) 转换为 数据库实体(Entity)
     用户在前端输入新的分类名称和描述，后端将其封装为实体对象并存入数据库。
     */
    public static device_category convertDeviceCategory(device_categoryDTO deviceCategoryDTO){
        device_category deviceCategory=new device_category();
        deviceCategory.setCategory_name(deviceCategoryDTO.getCategory_name());
        deviceCategory.setDescription(deviceCategoryDTO.getDescription());
        return deviceCategory;
    }
}
