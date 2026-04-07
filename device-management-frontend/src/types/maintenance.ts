
export interface SystemMaintenanceLog {
  logId: number;
  operator: User;
  operationType: string;
  operationTime: string;
  operationDetail: string;
  success: boolean;
  errorMessage: string;
  executionDuration: number;
}

export interface SystemBackupRecord {
  backupId: number;
  backupName: string;
  backupType: string;
  backupTime: string;
  backupPath: string;
  backupSize: number;
  backupStatus: 'IN_PROGRESS' | 'COMPLETED' | 'FAILED';
  backupRemark: string;
  createdBy: User;
  createdTime: string;
  restoreCount: number;
}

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

export interface MaintenanceOperationDTO {
  operatorId: number;
  operationType: string;
  operationDetail?: string;
  errorMessage?: string;
  backupType?: string;
  parameters?: Record<string, any>;
}

export interface SystemConfigDTO {
  configKey: string;
  configValue: string;
  configType?: string;
  configGroup?: string;
  description?: string;
  editable?: boolean;
}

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