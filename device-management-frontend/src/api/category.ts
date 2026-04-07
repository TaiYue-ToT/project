import request from './request';
import type { Response } from '@/types';

export const categoryAPI = {
  // 获取所有分类（用户视图）
  getAllForUser: (): Promise<Response<any[]>> => {
    return request.get('/device_category/user/all');
  },

  // 获取所有分类（管理员视图）
  getAllForAdmin: (): Promise<Response<any[]>> => {
    return request.get('/device_category/admin/all');
  },

  // 根据ID获取分类
  getById: (id: number): Promise<Response<any>> => {
    return request.get(`/device_category/${id}`);
  },

  // 添加分类
  create: (data: any): Promise<Response<number>> => {
    return request.post('/device_category', data);
  },

  // 根据ID删除分类
  deleteById: (id: number): Promise<Response<void>> => {
    return request.delete(`/device_category/deleteById/${id}`);
  },

  // 根据名称删除分类
  deleteByName: (name: string): Promise<Response<void>> => {
    return request.delete(`/device_category/deleteByName/${name}`);
  },

  // 更新分类（不含描述）
  updateWithoutDescription: (id: number, name?: string): Promise<Response<any>> => {
    return request.put(`/device_category/notdescription/${id}`, null, {
      params: { name }
    });
  },

  // 更新分类（含描述）
  updateWithDescription: (id: number, name?: string, description?: string): Promise<Response<any>> => {
    return request.put(`/device_category/description/${id}`, null, {
      params: { name, description }
    });
  }
};