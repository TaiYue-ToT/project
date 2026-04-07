
import request from './request';
import type { Response } from '@/types';


export type { SystemConfig, SystemConfigDTO } from './systemMaintenance';

export const systemConfigAPI = {
  /**
   * 获取所有系统配置
   */
  getAllConfigs: (): Promise<Response<SystemConfig[]>> => {
    return request.get('/api/config');
  },

  /**
   * 根据分组获取配置
   */
  getConfigsByGroup: (group: string): Promise<Response<SystemConfig[]>> => {
    return request.get(`/api/config/group/${group}`);
  },

  /**
   * 根据键获取配置
   */
  getConfigByKey: (key: string): Promise<Response<SystemConfig>> => {
    return request.get(`/api/config/key/${key}`);
  },

  /**
   * 创建配置
   */
  createConfig: (configDTO: SystemConfigDTO): Promise<Response<SystemConfig>> => {
    return request.post('/api/config', configDTO);
  },

  /**
   * 更新配置
   */
  updateConfig: (key: string, configDTO: SystemConfigDTO): Promise<Response<SystemConfig>> => {
    return request.put(`/api/config/${key}`, configDTO);
  },

  /**
   * 删除配置
   */
  deleteConfig: (key: string): Promise<Response<string>> => {
    return request.delete(`/api/config/${key}`);
  },

  /**
   * 批量更新配置
   */
  batchUpdateConfigs: (configDTOs: SystemConfigDTO[]): Promise<Response<string>> => {
    return request.put('/api/config/batch', configDTOs);
  },

  /**
   * 初始化系统配置
   */
  initializeSystemConfig: (): Promise<Response<string>> => {
    return request.post('/api/config/initialize');
  },

  // 常用的配置分组常量
  CONFIG_GROUPS: {
    MAINTENANCE: 'MAINTENANCE',
    MONITOR: 'MONITOR',
    BACKUP: 'BACKUP',
    SECURITY: 'SECURITY',
    SETTINGS: 'SETTINGS',
    GENERAL: 'GENERAL'
  } as const,

  // 配置类型常量
  CONFIG_TYPES: {
    STRING: 'STRING',
    NUMBER: 'NUMBER',
    BOOLEAN: 'BOOLEAN',
    JSON: 'JSON'
  } as const
};