// 用户相关类型
export interface UserLoginDTO {
  username: string;
  password: string;
}

export interface UserRegisterDTO {
  username: string;
  password: string;
  realName: string;
  role: string;
  department: string;
  phone: string;
  email: string;
}

export interface UserDTO {
  username: string;
  realName: string;
  role: string;
  roleEn: string;
  department: string;
  phone: string;
  email: string;
}

export interface UserInfoDTO {
  userId: number;
  username: string;
  realName: string;
  role: string;
  department: string;
  phone: string;
  email: string;
}

// 响应类型
export interface Response<T = any> {
  code: number;
  message: string;
  data: T;
  success: boolean;
}

// 枚举常量
export const USER_ROLES = {
  STUDENT: 'STUDENT',
  TEACHER: 'TEACHER',
  ADMIN: 'ADMIN'
} as const;

export const USER_ROLE_TEXT = {
  [USER_ROLES.STUDENT]: '学生',
  [USER_ROLES.TEACHER]: '教师',
  [USER_ROLES.ADMIN]: '管理员'
} as const;

export const BORROW_STATUS = {
  BORROWING: 'BORROWING',
  RETURNED: 'RETURNED',
  OVERDUE: 'OVERDUE'
} as const;

export const BORROW_STATUS_TEXT = {
  [BORROW_STATUS.BORROWING]: '借用中',
  [BORROW_STATUS.RETURNED]: '已归还',
  [BORROW_STATUS.OVERDUE]: '超期未归'
} as const;

export const EQUIPMENT_STATUS = {
  IN_STOCK: 'IN_STOCK',
  LENT_OUT: 'LENT_OUT',
  UNDER_REPAIR: 'UNDER_REPAIR',
  SCRAPPED: 'SCRAPPED'
} as const;

export const EQUIPMENT_STATUS_TEXT = {
  [EQUIPMENT_STATUS.IN_STOCK]: '在库',
  [EQUIPMENT_STATUS.LENT_OUT]: '借出',
  [EQUIPMENT_STATUS.UNDER_REPAIR]: '维修中',
  [EQUIPMENT_STATUS.SCRAPPED]: '报废'
} as const;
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

// 维修状态枚举
export const MAINTENANCE_STATUS = {
  REPORTED: 'REPORTED',
  IN_PROGRESS: 'IN_PROGRESS', 
  COMPLETED: 'COMPLETED'
} as const;

export const MAINTENANCE_STATUS_TEXT = {
  [MAINTENANCE_STATUS.REPORTED]: '已上报',
  [MAINTENANCE_STATUS.IN_PROGRESS]: '维修中',
  [MAINTENANCE_STATUS.COMPLETED]: '已完成'
} as const;

// 状态映射函数
export const getMaintenanceStatusText = (status: string): string => {
  const statusMap: Record<string, string> = {
    'REPORTED': '已上报',
    'IN_PROGRESS': '维修中',
    'COMPLETED': '已完成',
    '已上报': '已上报',
    '维修中': '维修中',
    '已完成': '已完成'
  };
  return statusMap[status] || status;
};

export const getMaintenanceStatusValue = (status: string): string => {
  const valueMap: Record<string, string> = {
    '已上报': 'REPORTED',
    '维修中': 'IN_PROGRESS',
    '已完成': 'COMPLETED',
    'REPORTED': 'REPORTED',
    'IN_PROGRESS': 'IN_PROGRESS',
    'COMPLETED': 'COMPLETED'
  };
  return valueMap[status] || status;
};
