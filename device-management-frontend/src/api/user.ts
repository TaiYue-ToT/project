import request from './request';
import type { Response, UserLoginDTO, UserRegisterDTO, UserDTO, UserInfoDTO } from '@/types';

export const userAPI = {
  // 用户登录
  login: (data: UserLoginDTO): Promise<Response<UserDTO>> => {
    return request.post('/user/login', data);
  },

  // 用户注册
  register: (data: UserRegisterDTO): Promise<Response<UserDTO>> => {
    return request.post('/user/register', data);
  },

  // 获取用户信息
  getProfile: (username: string): Promise<Response<UserDTO>> => {
    return request.get('/user/profile', { params: { username } });
  },

  // 获取所有用户（管理员）
  getAllUsers: (): Promise<Response<UserInfoDTO[]>> => {
    return request.get('/user/admin/all');
  },

  // 根据ID获取用户信息（管理员）
  getUserById: (userId: number): Promise<Response<UserInfoDTO>> => {
    return request.get(`/user/admin/${userId}`);
  },

  // 根据角色获取用户（管理员）
  getUsersByRole: (role: string): Promise<Response<UserInfoDTO[]>> => {
    return request.get(`/user/admin/role/${role}`);
  },

  // 搜索用户（管理员）
  searchUsers: (keyword: string): Promise<Response<UserInfoDTO[]>> => {
    return request.get('/user/admin/search', { params: { keyword } });
  },

  // 更新用户信息
  updateUser: (userId: number, data: UserRegisterDTO): Promise<Response<UserDTO>> => {
    return request.put(`/user/update/${userId}`, data);
  },

  // 更新密码
  updatePassword: (userId: number, newPassword: string): Promise<Response<string>> => {
    return request.put(`/user/password/${userId}`, newPassword);
  },

  // 删除用户（管理员）
  deleteUser: (userId: number): Promise<Response<string>> => {
    return request.delete(`/user/admin/delete/${userId}`);
  },

  // 检查用户名是否存在
  checkUsername: (username: string): Promise<Response<boolean>> => {
    return request.get('/user/check/username', { params: { username } });
  },

  // 检查邮箱是否存在
  checkEmail: (email: string): Promise<Response<boolean>> => {
    return request.get('/user/check/email', { params: { email } });
  },

  // 检查手机号是否存在
  checkPhone: (phone: string): Promise<Response<boolean>> => {
    return request.get('/user/check/phone', { params: { phone } });
  }
};