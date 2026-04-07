package com.wyx.device_system_back.service;

import com.wyx.device_system_back.dao.manufacturer;
import com.wyx.device_system_back.dto.manufacturerDTO;

import java.util.List;

public interface manufacturerService {
    //通过id查询
    manufacturerDTO getManufacturerById(Long id);
    //获取所有
    List<manufacturerDTO> getAllManufacturer();
    //获取所有
    List<manufacturer> getAllManufacturerAdmin();
    //添加
    Long addNewManufacturer(manufacturerDTO manufacturerDTO_new);
    //删除
    void deleteManufacturer(long id);
    //更新
    manufacturerDTO updateManufacturerById(long id,String name,String person,String phone,String address);
}
