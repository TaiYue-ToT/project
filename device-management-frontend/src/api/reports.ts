
import request from './request';
import type { Response } from '@/types';

// 报表参数接口
export interface ReportParams {
  startDate: string;
  endDate: string;
  period?: string;
  limit?: number;
}

// 借用记录报表接口
export interface BorrowReportData {
  timeRange: {
    startDate: string;
    endDate: string;
  };
  summary: {
    totalBorrowRecords: number;
    borrowingRecords: number;
    returnedRecords: number;
    overdueRecords: number;
    returnOnTimeRate: number;
  };
  borrowByDevices: Array<{
    deviceId: string;
    deviceName: string;
    borrowCount: number;
    overdueCount: number;
  }>;
  borrowByUsers: Array<{
    userId: number;
    userName: string;
    borrowCount: number;
    overdueCount: number;
  }>;
  borrowTrends: Array<{
    period: string;
    borrowCount: number;
  }>;
  overdueRecords: Array<{
    recordId: number;
    deviceName: string;
    userName: string;
    expectedReturn: string;
    overdueDays: number;
  }>;
}

// 维修记录报表接口
export interface MaintenanceReportData {
  timeRange: {
    startDate: string;
    endDate: string;
  };
  summary: {
    totalMaintenanceRecords: number;
    reportedRecords: number;
    inProgressRecords: number;
    completedRecords: number;
    totalCost: number;
    averageRepairDays: number;
  };
  maintenanceByDevices: Array<{
    deviceId: string;
    deviceName: string;
    maintenanceCount: number;
    totalCost: number;
  }>;
  maintenanceByStatus: Array<{
    status: string;
    statusName: string;
    count: number;
    totalCost: number;
  }>;
  costAnalysis: Array<{
    deviceId: string;
    deviceName: string;
    minCost: number;
    maxCost: number;
    avgCost: number;
  }>;
  repairTimeAnalysis: Array<{
    period: string;
    maintenanceCount: number;
    averageRepairDays: number;
  }>;
}

// 设备使用率报表接口
export interface DeviceUtilizationData {
  timeRange: {
    startDate: string;
    endDate: string;
  };
  deviceUtilizations: Array<{
    deviceId: string;
    deviceName: string;
    borrowCount: number;
    totalBorrowDays: number;
    utilizationRate: number;
  }>;
  averageUtilizationRate: number;
  totalBorrowCount: number;
}

// 快速报表接口
export interface QuickReportData {
  borrowSummary: {
    totalBorrowRecords: number;
    borrowingRecords: number;
    returnedRecords: number;
    overdueRecords: number;
    returnOnTimeRate: number;
  };
  maintenanceSummary: {
    totalMaintenanceRecords: number;
    reportedRecords: number;
    inProgressRecords: number;
    completedRecords: number;
    totalCost: number;
    averageRepairDays: number;
  };
  recentBorrowTrends: Array<{
    period: string;
    borrowCount: number;
  }>;
  topDevices: Array<{
    deviceId: string;
    deviceName: string;
    borrowCount: number;
    totalBorrowDays: number;
    utilizationRate: number;
  }>;
}

export const reportAPI = {
  // 获取借用记录报表
  getBorrowReport: (params: ReportParams): Promise<Response<BorrowReportData>> => {
    return request.get('/api/reports/borrow', { params });  
  },

  // 获取维修记录报表
  getMaintenanceReport: (params: ReportParams): Promise<Response<MaintenanceReportData>> => {
    return request.get('/api/reports/maintenance', { params });  
  },

  // 获取设备使用率报表
  getDeviceUtilizationReport: (params: ReportParams): Promise<Response<DeviceUtilizationData>> => {
    return request.get('/api/reports/device-utilization', { params });  
  },

  // 获取快速报表
  getQuickReport: (): Promise<Response<QuickReportData>> => {
    return request.get('/api/reports/quick');    },

  // 导出借用记录报表为Excel
  exportBorrowReportExcel: (params: ReportParams): Promise<Blob> => {
    return request.get('/api/reports/borrow/export-excel', {  
      params,
      responseType: 'blob'
    });
  },

  // 导出维修记录报表为Excel
  exportMaintenanceReportExcel: (params: ReportParams): Promise<Blob> => {
    return request.get('/api/reports/maintenance/export-excel', {  
      params,
      responseType: 'blob'
    });
  },

  // 导出借用记录报表为PDF
  exportBorrowReportPdf: (params: ReportParams): Promise<Blob> => {
    return request.get('/api/reports/borrow/export-pdf', {  
      params,
      responseType: 'blob'
    });
  }
};