
import request from './request';
import type { Response } from '@/types';

export interface SystemMaintenanceLog {
  logId: number;
  operator: {
    userId: number;
    username: string;
    realName: string;
  };
  operationType: string;
  operationTime: string;
  operationDetail: string;
  success: boolean;
  errorMessage: string;
  executionDuration: number;
}

// 系统备份记录接口
export interface SystemBackupRecord {
  backupId: number;
  backupName: string;
  backupType: string;
  backupTime: string;
  backupPath: string;
  backupSize: number;
  backupStatus: 'IN_PROGRESS' | 'COMPLETED' | 'FAILED';
  backupRemark: string;
  createdBy: {
    userId: number;
    username: string;
    realName: string;
  };
  createdTime: string;
  restoreCount: number;
}

// 系统配置接口
export interface SystemConfig {
  configId: number;
  configKey: string;
  configValue: string;
  configType: string;
  configGroup: string;
  description: string;
  editable: boolean;
  createdTime: string;
  updatedTime: string;
}

// 维护操作DTO
export interface MaintenanceOperationDTO {
  operatorId: number;
  operationType: string;
  operationDetail?: string;
  errorMessage?: string;
  backupType?: string;
  parameters?: Record<string, any>;
}

// 系统配置DTO
export interface SystemConfigDTO {
  configKey: string;
  configValue: string;
  configType?: string;
  configGroup?: string;
  description?: string;
  editable?: boolean;
}

// 系统指标
export interface SystemMetrics {
  currentTime: string;
  totalUsers: number;
  diskFreeSpace: string;
  diskTotalSpace: string;
  diskUsage: string;
  totalBackupSize: string;
  completedBackups: number;
  systemStatus: string;
}

// 健康检查状态
export interface HealthCheckStatus {
  status: 'UP' | 'DOWN' | 'WARNING';
  timestamp: string;
  database: string;
  diskFreeSpace: string;
  diskTotalSpace: string;
  diskUsage: string;
  diskStatus: 'NORMAL' | 'WARNING' | 'CRITICAL';
  userCount?: number;
  databaseError?: string;
  error?: string;
}

// 默认配置
export interface DefaultConfig {
  logCleanup: {
    maintenanceLogsDaysToKeep: number;
    backupRecordsDaysToKeep: number;
    performanceLogsDaysToKeep: number;
  };
  backup: {
    autoBackupEnabled: boolean;
    backupFrequency: string;
    backupRetentionDays: number;
    backupLocation: string;
  };
  monitor: {
    monitorInterval: number;
    warningThreshold: number;
    criticalThreshold: number;
  };
}

// 操作类型枚举
export const OPERATION_TYPES = {
  DATA_BACKUP: 'DATA_BACKUP',
  DATA_CLEAN: 'DATA_CLEAN',
  CACHE_CLEAR: 'CACHE_CLEAR',
  SYSTEM_CHECK: 'SYSTEM_CHECK',
  CONFIG_UPDATE: 'CONFIG_UPDATE'
} as const;

export const OPERATION_TYPE_TEXT = {
  [OPERATION_TYPES.DATA_BACKUP]: '数据备份',
  [OPERATION_TYPES.DATA_CLEAN]: '数据清理',
  [OPERATION_TYPES.CACHE_CLEAR]: '缓存清理',
  [OPERATION_TYPES.SYSTEM_CHECK]: '系统检查',
  [OPERATION_TYPES.CONFIG_UPDATE]: '配置更新'
} as const;

// 备份类型枚举
export const BACKUP_TYPES = {
  FULL: 'FULL',
  INCREMENTAL: 'INCREMENTAL'
} as const;

export const BACKUP_TYPE_TEXT = {
  [BACKUP_TYPES.FULL]: '全量备份',
  [BACKUP_TYPES.INCREMENTAL]: '增量备份'
} as const;

// 备份状态枚举
export const BACKUP_STATUS = {
  IN_PROGRESS: 'IN_PROGRESS',
  COMPLETED: 'COMPLETED',
  FAILED: 'FAILED'
} as const;

export const BACKUP_STATUS_TEXT = {
  [BACKUP_STATUS.IN_PROGRESS]: '进行中',
  [BACKUP_STATUS.COMPLETED]: '已完成',
  [BACKUP_STATUS.FAILED]: '失败'
} as const;

// 系统维护API
export const systemMaintenanceAPI = {
  // 执行系统维护操作
  performMaintenanceOperation: (data: MaintenanceOperationDTO): Promise<Response<SystemMaintenanceLog>> => {
    return request.post('/api/maintenance/operation', data);
  },

  // 执行数据备份
  performDataBackup: (data: MaintenanceOperationDTO): Promise<Response<SystemBackupRecord>> => {
    return request.post('/api/maintenance/backup', data);
  },

  // 清理旧的系统日志
  cleanupOldLogs: (daysToKeep: number): Promise<Response<string>> => {
    return request.post('/api/maintenance/cleanup/logs', null, {
      params: { daysToKeep }
    });
  },

  // 获取所有维护日志
  getAllMaintenanceLogs: (): Promise<Response<SystemMaintenanceLog[]>> => {
    return request.get('/api/maintenance/logs');
  },

  // 根据操作类型获取维护日志
  getMaintenanceLogsByType: (operationType: string): Promise<Response<SystemMaintenanceLog[]>> => {
    return request.get(`/api/maintenance/logs/type/${operationType}`);
  },

  // 根据操作者获取维护日志
  getMaintenanceLogsByOperator: (operatorId: number): Promise<Response<SystemMaintenanceLog[]>> => {
    return request.get(`/api/maintenance/logs/operator/${operatorId}`);
  },

  // 获取所有备份记录
  getAllBackupRecords: (): Promise<Response<SystemBackupRecord[]>> => {
    return request.get('/api/maintenance/backups');
  },

  // 根据状态获取备份记录
  getBackupRecordsByStatus: (status: string): Promise<Response<SystemBackupRecord[]>> => {
    return request.get(`/api/maintenance/backups/status/${status}`);
  },

  // 获取系统性能指标
  getSystemMetrics: (): Promise<Response<SystemMetrics>> => {
    return request.get('/api/maintenance/metrics');
  },

  // 获取系统配置
  getSystemConfig: (): Promise<Response<Record<string, string>>> => {
    return request.get('/api/maintenance/config');
  },

   // 执行快速数据备份
  performQuickBackup: (operatorId: number): Promise<Response<SystemBackupRecord>> => {
    return request.post('/api/maintenance/quick-backup', null, {
      params: { operatorId }
    });
  },

  // 执行系统检查
  performSystemCheck: (operatorId: number): Promise<Response<string>> => {
    return request.post('/api/maintenance/system-check', null, {
      params: { operatorId }
    });
  },

  // 清理系统缓存
  clearSystemCache: (operatorId: number, cacheType?: string): Promise<Response<string>> => {
    return request.post('/api/maintenance/clear-cache', null, {
      params: { operatorId, cacheType }
    });
  },

  // 系统健康检查
  healthCheck: (): Promise<Response<HealthCheckStatus>> => {
    return request.get('/api/maintenance/health');
  },

  // 获取系统维护的默认配置
  getDefaultConfig: (): Promise<Response<DefaultConfig>> => {
    return request.get('/api/maintenance/default-config');
  }
};