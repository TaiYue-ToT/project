package com.wyx.device_system_back.service;

import com.wyx.device_system_back.dao.device_category;
import com.wyx.device_system_back.dto.CategoryResponseDTO;
import com.wyx.device_system_back.dto.device_categoryDTO;
import jakarta.transaction.Transactional;

import java.util.List;

public interface device_categoryService {
    //通过id获取分类
    device_category getCategoryById(long id);

    List<device_categoryDTO> getAllCategory();
    //获取所有分类
    List<device_category> getAllCategoryAdmin();
    //添加新分类
    CategoryResponseDTO addNewDeviceCategory(device_categoryDTO deviceCategoryDTO);
    //通过id删除
    void deleteCategoryById(long id);
    //通过名字删除
    void deleteCategoryByName(String name);

    //通过id更新
    @Transactional
    device_categoryDTO updateDeviceCategoryById(long id,String name);

    @Transactional
    device_categoryDTO updateDeviceCategoryById(long id,String name,String description);


}
