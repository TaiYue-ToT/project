package com.wyx.device_system_back.service;

import com.wyx.device_system_back.dao.device;
import com.wyx.device_system_back.dto.*;

import java.util.List;

public interface deviceService {
    //用户
    deviceDTO_forUser getDeviceById(String id);
    List<deviceDTO_forUser> getDeviceAll();
    //管理员
    deviceDTO_forAdmin getDeviceByIdAdmin(String id);
    List<deviceDTO_forAdmin> getDeviceAllAdmin();
    //用户简易
    deviceDTO_forUser_Simple getDeviceByIdSim(String id);
    List<deviceDTO_forUser_Simple> getDeviceAllSim();
    //管理员简易
    deviceDTO_forAdmin_Simple getDeviceByIdAdminSim(String id);
    List<deviceDTO_forAdmin_Simple> getDeviceAllAdminSim();
    //添加新设备
    device createDevice(deviceDTO deviceDTO);
    //更新设备
    device updateDevice(String id, deviceDTO deviceDTO);
    //删除设备
    void deleteDevice(String id);
    //更新设备状态
    device updateDeviceStatus(String id, String status);
}
