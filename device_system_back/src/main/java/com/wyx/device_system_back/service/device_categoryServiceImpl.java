package com.wyx.device_system_back.service;

import com.wyx.device_system_back.converter.device_categoryConverter;
import com.wyx.device_system_back.dao.device_category;
import com.wyx.device_system_back.dao.device_categoryRepository;
import com.wyx.device_system_back.dto.CategoryResponseDTO;
import com.wyx.device_system_back.dto.device_categoryDTO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.List;

@Service
@Transactional
public class device_categoryServiceImpl implements device_categoryService {

    @Autowired
    private device_categoryRepository deviceCategoryRepository;

    @Override
    public device_category getCategoryById(long id) {
        return deviceCategoryRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("分类ID " + id + " 不存在"));
    }

    @Override
    public List<device_categoryDTO> getAllCategory() {
        List<device_category> deviceCategoryList = deviceCategoryRepository.findAll();
        List<device_categoryDTO> deviceCategoryDTOS = new ArrayList<>();
        for (device_category category : deviceCategoryList) {
            device_categoryDTO dto = device_categoryConverter.convertDeviceCategory(category);
            deviceCategoryDTOS.add(dto);
        }
        return deviceCategoryDTOS;
    }

    @Override
    public List<device_category> getAllCategoryAdmin() {
        return deviceCategoryRepository.findAll();
    }

    @Override
    public CategoryResponseDTO addNewDeviceCategory(device_categoryDTO deviceCategoryDTO) {
        System.out.println("=== Service: 开始添加分类 ===");

        if (deviceCategoryRepository.existsByCategory_name(deviceCategoryDTO.getCategory_name())) {
            throw new RuntimeException("分类名为 " + deviceCategoryDTO.getCategory_name() + " 已存在");
        }

        device_category category = device_categoryConverter.convertDeviceCategory(deviceCategoryDTO);
        device_category savedCategory = deviceCategoryRepository.save(category);

        // 检查ID是否设置
        if (savedCategory.getCategory_id() == null) {
            throw new RuntimeException("保存分类失败，未获取到ID");
        }

        System.out.println("保存成功，分类ID: " + savedCategory.getCategory_id());

        // 转换为响应DTO
        CategoryResponseDTO responseDTO = new CategoryResponseDTO();
        responseDTO.setCategory_id(savedCategory.getCategory_id());
        responseDTO.setCategory_name(savedCategory.getCategory_name());
        responseDTO.setDescription(savedCategory.getDescription());

        System.out.println(" Service: 添加分类结束 ");
        return responseDTO;
    }

    @Override
    public void deleteCategoryById(long id) {
        if (!deviceCategoryRepository.existsById(id)) {
            throw new RuntimeException("分类ID " + id + " 不存在");
        }
        deviceCategoryRepository.deleteById(id);
    }

    @Override
    public void deleteCategoryByName(String name) {
        if (!deviceCategoryRepository.existsByCategory_name(name)) {
            throw new RuntimeException("分类名为 " + name + " 不存在");
        }
        deviceCategoryRepository.deleteByName(name);
    }

    @Override
    public device_categoryDTO updateDeviceCategoryById(long id, String name) {
        device_category deviceCategoryInDB = deviceCategoryRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("ID: " + id + " 不存在"));

        if (StringUtils.hasLength(name) && !deviceCategoryInDB.getCategory_name().equals(name)) {
            // 检查新名称是否已存在（排除自身）
            if (deviceCategoryRepository.existsByCategory_name(name)) {
                throw new RuntimeException("分类名 " + name + " 已存在");
            }
            deviceCategoryInDB.setCategory_name(name);
        }

        device_category updatedCategory = deviceCategoryRepository.save(deviceCategoryInDB);
        return device_categoryConverter.convertDeviceCategory(updatedCategory);
    }

    @Override
    public device_categoryDTO updateDeviceCategoryById(long id, String name, String description) {
        device_category deviceCategoryInDB = deviceCategoryRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("ID: " + id + " 不存在"));

        if (StringUtils.hasLength(name) && !deviceCategoryInDB.getCategory_name().equals(name)) {
            // 检查新名称是否已存在（排除自身）
            if (deviceCategoryRepository.existsByCategory_name(name)) {
                throw new RuntimeException("分类名 " + name + " 已存在");
            }
            deviceCategoryInDB.setCategory_name(name);
        }

        if (StringUtils.hasLength(description) && !description.equals(deviceCategoryInDB.getDescription())) {
            deviceCategoryInDB.setDescription(description);
        }

        device_category updatedCategory = deviceCategoryRepository.save(deviceCategoryInDB);
        return device_categoryConverter.convertDeviceCategory(updatedCategory);
    }
}