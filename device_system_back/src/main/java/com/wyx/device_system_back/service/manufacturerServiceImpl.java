package com.wyx.device_system_back.service;

import com.wyx.device_system_back.converter.manufacturerConverter;
import com.wyx.device_system_back.dao.manufacturer;
import com.wyx.device_system_back.dao.manufacturerRepository;
import com.wyx.device_system_back.dto.manufacturerDTO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.List;

@Service
public class manufacturerServiceImpl implements manufacturerService {

    @Autowired
    private manufacturerRepository manufacturerRepository;

    @Override
    public manufacturerDTO getManufacturerById(Long id) {
        manufacturer m = manufacturerRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("厂商ID " + id + " 不存在"));
        return manufacturerConverter.convertManufacturer(m);
    }

    @Override
    public List<manufacturerDTO> getAllManufacturer() {
        List<manufacturer> manufacturerList = manufacturerRepository.findAll();
        List<manufacturerDTO> manufacturerDTOList = new ArrayList<>();
        for (manufacturer m : manufacturerList) {
            manufacturerDTOList.add(manufacturerConverter.convertManufacturer(m));
        }
        return manufacturerDTOList;
    }

    @Override
    public List<manufacturer> getAllManufacturerAdmin() {
        return manufacturerRepository.findAll();
    }

    @Override
    @Transactional
    public Long addNewManufacturer(manufacturerDTO manufacturerDTO_new) {
        // 检查名称是否已存在
        if (manufacturerRepository.existsByName(manufacturerDTO_new.getManufacturer_name())) {
            throw new RuntimeException("厂商名称 " + manufacturerDTO_new.getManufacturer_name() + " 已存在");
        }

        // 转换为实体并保存
        manufacturer manufacturer = manufacturerConverter.convertManufacturer(manufacturerDTO_new);
        manufacturer savedManufacturer = manufacturerRepository.save(manufacturer);

        // 验证ID是否生成
        if (savedManufacturer.getManufacturer_id() == null) {
            throw new RuntimeException("保存失败，未获取到厂商ID");
        }

        return savedManufacturer.getManufacturer_id();
    }

    @Override
    @Transactional
    public void deleteManufacturer(long id) {
        // 检查是否存在
        if (!manufacturerRepository.existsById(id)) {
            throw new RuntimeException("厂商ID " + id + " 不存在");
        }

        // 删除
        manufacturerRepository.deleteById(id);
    }

    @Override
    @Transactional
    public manufacturerDTO updateManufacturerById(long id, String name, String person, String phone, String address) {
        manufacturer manufacturerInDB = manufacturerRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("厂商ID " + id + " 不存在"));

        // 更新厂商名称（如果提供且与当前不同）
        if (StringUtils.hasLength(name) && !manufacturerInDB.getManufacturer_name().equals(name)) {
            // 检查新名称是否已被其他厂商使用
            if (manufacturerRepository.existsByName(name)) {
                throw new RuntimeException("厂商名称 " + name + " 已被使用");
            }
            manufacturerInDB.setManufacturer_name(name);
        }

        // 更新联系人
        if (StringUtils.hasLength(person) && !person.equals(manufacturerInDB.getContact_person())) {
            manufacturerInDB.setContact_person(person);
        }

        // 更新电话
        if (StringUtils.hasLength(phone) && !phone.equals(manufacturerInDB.getContact_phone())) {
            manufacturerInDB.setContact_phone(phone);
        }

        // 更新地址
        if (StringUtils.hasLength(address) && !address.equals(manufacturerInDB.getAddress())) {
            manufacturerInDB.setAddress(address);
        }

        // 保存更新
        manufacturer updatedManufacturer = manufacturerRepository.save(manufacturerInDB);
        return manufacturerConverter.convertManufacturer(updatedManufacturer);
    }
}