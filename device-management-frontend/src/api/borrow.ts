import request from './request';
import type { Response } from '@/types';

export const borrowAPI = {
   // 获取所有借用记录
  getAllRecords: (): Promise<Response<any[]>> => {
    return request.get('/borrow/all').then(response => {
      console.log('借用记录API原始响应:', response);
      if (response.data && response.data.length > 0) {
        console.log('第一条借用记录的完整字段:', {
          所有字段: Object.keys(response.data[0]),
          数据: response.data[0]
        });
      }
      return response;
    });
  },

  // 根据用户ID获取借用记录
  getRecordsByUserId: (userId: number): Promise<Response<any[]>> => {
    return request.get(`/borrow/user/${userId}`);
  },

  // 根据设备ID获取借用记录
  getRecordsByDeviceId: (deviceId: string): Promise<Response<any[]>> => {
    return request.get(`/borrow/device/${deviceId}`);
  },

  // 根据状态获取借用记录
  getRecordsByStatus: (status: string): Promise<Response<any[]>> => {
    return request.get(`/borrow/status/${status}`);
  },

  // 获取用户正在借用的设备
  getUserBorrowingRecords: (userId: number): Promise<Response<any[]>> => {
    return request.get(`/borrow/user/${userId}/borrowing`);
  },

  // 获取超期未归还记录
  getOverdueRecords: (): Promise<Response<any[]>> => {
    return request.get('/borrow/overdue');
  },

  // 创建设备借用记录
  createRecord: (data: any): Promise<Response<any>> => {
    return request.post('/borrow/create', data);
  },

  // 审批借用记录
  approveRecord: (recordId: number, managerId: number): Promise<Response<any>> => {
    return request.put(`/borrow/approve/${recordId}?managerId=${managerId}`);
  },

  // 拒绝借用记录
  rejectRecord: (recordId: number, managerId: number): Promise<Response<any>> => {
    // 如果没有专门的拒绝接口，可以使用更新接口
    return request.put(`/borrow/update/${recordId}`, {
      borrowStatus: 'REJECTED',
      managerId: managerId
    });
  },

  // 归还设备
  returnDevice: (recordId: number): Promise<Response<any>> => {
    return request.put(`/borrow/return/${recordId}`);
  },

  // 检查设备可用性
  checkAvailability: (deviceId: string): Promise<Response<boolean>> => {
    return request.get(`/borrow/check/${deviceId}`);
  },

  // 更新借用记录
  updateRecord: (recordId: number, data: any): Promise<Response<any>> => {
    return request.put(`/borrow/update/${recordId}`, data);
  },

  // 删除借用记录
  deleteRecord: (recordId: number): Promise<Response<string>> => {
    return request.delete(`/borrow/delete/${recordId}`);
  }
};