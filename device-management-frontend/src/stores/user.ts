import { defineStore } from 'pinia';
import { ref } from 'vue';
import { userAPI } from '@/api/user';
import type { UserDTO } from '@/types';

export const useUserStore = defineStore('user', () => {
  const user = ref<UserDTO | null>(null);
  const token = ref<string>('');

  // 登录
  const login = async (username: string, password: string) => {
    const response = await userAPI.login({ username, password });
    user.value = response.data;
    localStorage.setItem('user', JSON.stringify(response.data));
    return response;
  };

  // 注册
 const register = async (userData: any) => {
    const response = await userAPI.register(userData);
    user.value = response.data;
    localStorage.setItem('user', JSON.stringify(response.data));
    return response;
  };

  // 退出登录
  const logout = () => {
    user.value = null;
    token.value = '';
    localStorage.removeItem('user');
  };

  // 初始化用户信息
  const initUser = () => {
    const userStr = localStorage.getItem('user');
    if (userStr) {
      user.value = JSON.parse(userStr);
    }
  };

  // 检查是否已登录
  const isLoggedIn = () => {
    return !!user.value;
  };

  // 检查是否是管理员
  const isAdmin = () => {
    return user.value?.roleEn === 'ADMIN';
  };

  return {
    user,
    token,
    login,
    register,
    logout,
    initUser,
    isLoggedIn,
    isAdmin
  };
});