import request from './request';
import type { Response } from '@/types';

export interface MaintenanceRecordDTO {
  maintenanceId?: number;
  deviceId: string;
  deviceName?: string;
  faultDescription: string;
  reportUserId: number;
  reportUserName?: string;
  reportTime?: string;
  maintenanceStatus?: string;
  maintenanceResult?: string;
  cost?: number;
  finishTime?: string;
  maintenancePerson?: string;
  contactInfo?: string;
}

export const maintenanceAPI = {
  // 根据ID获取维修记录
  getById: (id: number): Promise<Response<MaintenanceRecordDTO>> => {
    return request.get(`/maintenance/${id}`);
  },

  // 获取所有维修记录
  getAll: (): Promise<Response<MaintenanceRecordDTO[]>> => {
    return request.get('/maintenance/all');
  },

  // 根据设备ID获取维修记录
  getByDevice: (deviceId: string): Promise<Response<MaintenanceRecordDTO[]>> => {
    return request.get(`/maintenance/device/${deviceId}`);
  },

  // 根据用户ID获取维修记录
  getByUser: (userId: number): Promise<Response<MaintenanceRecordDTO[]>> => {
    return request.get(`/maintenance/user/${userId}`);
  },

  // 根据状态获取维修记录
  getByStatus: (status: string): Promise<Response<MaintenanceRecordDTO[]>> => {
    return request.get(`/maintenance/status/${status}`);
  },

  // 创建维修记录
  create: (data: MaintenanceRecordDTO): Promise<Response<any>> => {
    return request.post('/maintenance/create', data);
  },

  // 更新维修记录
  update: (id: number, data: MaintenanceRecordDTO): Promise<Response<any>> => {
    return request.put(`/maintenance/update/${id}`, data);
  },

  // 删除维修记录
  delete: (id: number): Promise<Response<string>> => {
    return request.delete(`/maintenance/delete/${id}`);
  },

  // 更新维修状态
  updateStatus: (id: number, status: string): Promise<Response<any>> => {
    return request.patch(`/maintenance/status/${id}`, null, {
      params: { status }
    });
  },

  // 完成维修
  complete: (id: number, result: string, cost: number, maintenancePerson: string): Promise<Response<any>> => {
    return request.patch(`/maintenance/complete/${id}`, null, {
      params: { result, cost, maintenancePerson }
    });
  }
};