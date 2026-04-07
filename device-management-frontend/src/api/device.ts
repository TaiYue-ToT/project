import request from './request';
import type { Response } from '@/types';

export const deviceAPI = {
  // 获取所有设备（用户视图
  getAllForUser: (): Promise<Response<any[]>> => {
    return request.get('/device/usergetdevice/all').then(response => {
      console.log('学生设备API原始响应:', response);
      if (response.data && response.data.length > 0) {
        console.log('第一个设备原始数据结构:', response.data[0]);
        console.log('所有原始字段:', Object.keys(response.data[0]));
        
        // 处理设备数据，确保包含设备ID
        response.data = response.data.map((device: any) => {
          // 查找设备ID字段 - 检查所有可能的字段名
          let deviceId = null;
          const possibleIdFields = ['device_id', 'id', 'deviceId', 'deviceID', 'equipment_id', 'equipmentId'];
          
          for (const field of possibleIdFields) {
            if (device[field] && device[field].toString().trim() !== '') {
              deviceId = device[field].toString();
              console.log(`找到设备ID字段 "${field}":`, deviceId);
              break;
            }
          }
          
          // 如果还是找不到ID，使用设备名称作为后备
          if (!deviceId && device.device_name) {
            deviceId = device.device_name;
            console.log('使用设备名称作为ID:', deviceId);
          }
          
          return {
            device_id: deviceId, 
            device_name: device.device_name,
            model: device.model,
            specification: device.specification,
            status: device.status,
            location: device.location,
            price: device.price,
            category_name: device.category_name,
            manufacturer_name: device.manufacturer_name,
            // 保留所有原始字段
            ...device
          };
        });
        
        console.log('处理后的设备数据:', response.data);
      }
      return response;
    });
  },

  // 获取所有设备（管理员视图）
  getAllForAdmin: (): Promise<Response<any[]>> => {
    return request.get('/device/admingetdevice/all').then(response => {
      if (response.data && response.data.length > 0) {
        response.data = response.data.map((device: any) => {
          let deviceId = null;
          const possibleIdFields = ['device_id', 'id', 'deviceId', 'deviceID', 'equipment_id', 'equipmentId'];
          
          for (const field of possibleIdFields) {
            if (device[field] && device[field].toString().trim() !== '') {
              deviceId = device[field].toString();
              break;
            }
          }
          
          if (!deviceId && device.device_name) {
            deviceId = device.device_name;
          }
          
          return {
            device_id: deviceId,
            device_name: device.device_name,
            model: device.model,
            specification: device.specification,
            status: device.status,
            location: device.location,
            price: device.price,
            category_name: device.category_name,
            manufacturer_name: device.manufacturer_name,
            ...device
          };
        });
      }
      return response;
    });
  },

  getByIdForUser: (id: string): Promise<Response<any>> => {
    return request.get(`/device/usergetdevice/${id}`);
  },

  getByIdForAdmin: (id: string): Promise<Response<any>> => {
    return request.get(`/device/admingetdevice/${id}`);
  },

  create: (data: any): Promise<Response<any>> => {
    return request.post('/admin/create', data);
  },

  update: (id: string, data: any): Promise<Response<any>> => {
    console.log('调用更新API:', { id, data });
    return request.put(`/admin/update/${id}`, data);
  },

  delete: (id: string): Promise<Response<string>> => {
    return request.delete(`/admin/delete/${id}`);
  },

  updateStatus: (id: string, status: string): Promise<Response<any>> => {
    return request.patch(`/admin/status/${id}`, null, {
      params: { status }
    });
  }
};