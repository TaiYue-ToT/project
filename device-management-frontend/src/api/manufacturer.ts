import request from './request';
import type { Response } from '@/types';

export const manufacturerAPI = {
  // 获取所有制造商（用户视图）
  getAllForUser: (): Promise<Response<any[]>> => {
    return request.get('/manufacturer/user/all');
  },

  // 获取所有制造商（管理员视图）
  getAllForAdmin: (): Promise<Response<any[]>> => {
    return request.get('/manufacturer/admin/all');
  },

  // 根据ID获取制造商
  getById: (id: number): Promise<Response<any>> => {
    return request.get(`/manufacturer/${id}`);
  },

  // 添加制造商
  create: (data: any): Promise<Response<number>> => {
    return request.post('/manufacturer/add', data);
  },

  // 删除制造商
  delete: (id: number): Promise<Response<void>> => {
    return request.delete(`/manufacturer/delete/${id}`);
  },

  // 更新制造商
  update: (id: number, name?: string, person?: string, phone?: string, address?: string): Promise<Response<any>> => {
    return request.put(`/manufacturer/update/${id}`, null, {
      params: { name, person, phone, address }
    });
  }
};