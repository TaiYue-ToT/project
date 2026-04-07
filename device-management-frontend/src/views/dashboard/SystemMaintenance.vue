<!-- @/views/dashboard/SystemMaintenance.vue -->
<template>
  <div class="system-maintenance-container">
    <el-card>
      <template #header>
        <div class="card-header">
          <el-icon><Tools /></el-icon>
          <span>系统维护</span>
        </div>
      </template>
      
      <div class="content">
        <el-alert
          title="系统维护功能"
          description="系统维护功能包含：健康检查、数据备份、系统监控、维护日志管理等"
          type="info"
          show-icon
          :closable="false"
        />
        
        <el-card class="health-status-card" v-if="healthStatus">
          <template #header>
            <div class="card-header">
              <el-icon><Monitor /></el-icon>
              <span>当前系统状态</span>
            </div>
          </template>
          <div class="health-status-content">
            <div class="status-main">
              <el-tag :type="getHealthStatusType(healthStatus.status)" size="large">
                {{ getHealthStatusText(healthStatus.status) }}
              </el-tag>
              <span class="timestamp">更新时间: {{ formatTime(healthStatus.timestamp) }}</span>
            </div>
            <el-descriptions :column="2" border size="small">
              <el-descriptions-item label="数据库状态">
                <el-tag :type="healthStatus.database === 'CONNECTED' ? 'success' : 'danger'" size="small">
                  {{ healthStatus.database === 'CONNECTED' ? '正常' : '异常' }}
                </el-tag>
              </el-descriptions-item>
              <el-descriptions-item label="磁盘状态">
                <el-tag :type="getDiskStatusType(healthStatus.diskStatus)" size="small">
                  {{ healthStatus.diskStatus === 'NORMAL' ? '正常' : healthStatus.diskStatus === 'WARNING' ? '警告' : '严重' }}
                </el-tag>
              </el-descriptions-item>
              <el-descriptions-item label="磁盘使用率">
                {{ healthStatus.diskUsage || '未知' }}
              </el-descriptions-item>
              <el-descriptions-item label="剩余空间">
                {{ healthStatus.diskFreeSpace || '未知' }}
              </el-descriptions-item>
            </el-descriptions>
          </div>
        </el-card>
        
        <div class="quick-actions-bar">
          <el-button type="primary" @click="performQuickBackup" :loading="quickBackupLoading">
            <el-icon><DocumentCopy /></el-icon>
            快速备份
          </el-button>
          <el-button type="success" @click="performSystemCheck" :loading="systemCheckLoading">
            <el-icon><Search /></el-icon>
            系统检查
          </el-button>
          <el-button type="warning" @click="clearSystemCache" :loading="clearCacheLoading">
            <el-icon><Delete /></el-icon>
            清理缓存
          </el-button>
          <el-button type="info" @click="refreshHealth" :loading="healthLoading">
            <el-icon><Refresh /></el-icon>
            刷新状态
          </el-button>
        </div>
        
        <div class="feature-cards">
          <el-row :gutter="20" class="feature-row">
            <!-- 数据备份功能 -->
            <el-col :span="8">
              <el-card class="feature-card" shadow="hover">
                <div class="feature-icon">
                  <el-icon><DocumentCopy /></el-icon>
                </div>
                <h3>数据备份</h3>
                <p>执行系统数据备份操作</p>
                <el-button type="primary" @click="showBackupDialog = true" style="margin-top: 10px;">
                  开始备份
                </el-button>
              </el-card>
            </el-col>
            
            <!-- 数据清理功能 -->
            <el-col :span="8">
              <el-card class="feature-card" shadow="hover">
                <div class="feature-icon">
                  <el-icon><Delete /></el-icon>
                </div>
                <h3>数据清理</h3>
                <p>清理旧的系统日志数据</p>
                <el-button type="warning" @click="showCleanupDialog = true" style="margin-top: 10px;">
                  开始清理
                </el-button>
              </el-card>
            </el-col>
            
            <!-- 维护日志功能 -->
            <!-- <el-col :span="8">
              <el-card class="feature-card" shadow="hover">
                <div class="feature-icon">
                  <el-icon><Collection /></el-icon>
                </div>
                <h3>维护日志</h3>
                <p>查看系统维护操作记录</p>
                <el-button type="info" @click="goToLogs" style="margin-top: 10px;">
                  查看日志
                </el-button>
              </el-card>
            </el-col> -->
          </el-row>
        </div>
      </div>
    </el-card>
    
    <!-- 数据备份对话框 -->
    <el-dialog v-model="showBackupDialog" title="数据备份" width="500px">
      <el-form :model="backupForm" label-width="100px">
        <el-form-item label="备份类型">
          <el-select v-model="backupForm.backupType" placeholder="请选择备份类型" style="width: 100%;">
            <el-option label="全量备份" value="FULL" />
            <el-option label="增量备份" value="INCREMENTAL" />
          </el-select>
        </el-form-item>
        <el-form-item label="备份描述">
          <el-input 
            v-model="backupForm.description" 
            placeholder="请输入备份描述"
            type="textarea"
            :rows="3"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showBackupDialog = false">取消</el-button>
        <el-button type="primary" @click="performBackup" :loading="backupLoading">
          开始备份
        </el-button>
      </template>
    </el-dialog>
    
    <!-- 数据清理对话框 -->
    <el-dialog v-model="showCleanupDialog" title="数据清理" width="500px">
      <el-form :model="cleanupForm" label-width="120px">
        <el-form-item label="日志保留天数">
          <el-input-number 
            v-model="cleanupForm.daysToKeep" 
            :min="1" 
            :max="365" 
            controls-position="right"
            style="width: 100%;"
          />
          <span class="form-tip">删除指定天数前的维护日志</span>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showCleanupDialog = false">取消</el-button>
        <el-button type="warning" @click="performCleanup" :loading="cleanupLoading">
          开始清理
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue';
import { ElMessage, ElMessageBox } from 'element-plus';
import { 
  Tools, Monitor, DocumentCopy, Search, 
  Delete, Refresh 
} from '@element-plus/icons-vue';
import { useUserStore } from '@/stores/user';
import { systemMaintenanceAPI, type HealthCheckStatus } from '@/api/systemMaintenance';

const userStore = useUserStore();

// 加载状态
const healthLoading = ref(false);
const quickBackupLoading = ref(false);
const systemCheckLoading = ref(false);
const clearCacheLoading = ref(false);
const backupLoading = ref(false);
const cleanupLoading = ref(false);

// 对话框状态
const showBackupDialog = ref(false);
const showCleanupDialog = ref(false);

// 数据状态
const healthStatus = ref<HealthCheckStatus | null>(null);

// 表单数据
const backupForm = reactive({
  backupType: 'FULL',
  description: '系统数据备份'
});

const cleanupForm = reactive({
  daysToKeep: 90
});

// 健康状态相关函数
const getHealthStatusType = (status?: string) => {
  if (!status) return 'info';
  switch (status) {
    case 'UP': return 'success';
    case 'WARNING': return 'warning';
    case 'DOWN': return 'danger';
    default: return 'info';
  }
};

const getHealthStatusText = (status?: string) => {
  if (!status) return '未知';
  switch (status) {
    case 'UP': return '正常';
    case 'WARNING': return '警告';
    case 'DOWN': return '异常';
    default: return status;
  }
};

const getDiskStatusType = (status?: string) => {
  if (!status) return 'info';
  switch (status) {
    case 'NORMAL': return 'success';
    case 'WARNING': return 'warning';
    case 'CRITICAL': return 'danger';
    default: return 'info';
  }
};

const formatTime = (timestamp?: string) => {
  if (!timestamp) return '未知';
  return new Date(timestamp).toLocaleString('zh-CN');
};

const refreshHealth = async () => {
  healthLoading.value = true;
  try {
    const response = await systemMaintenanceAPI.healthCheck();
    if (response.success) {
      healthStatus.value = response.data;
      ElMessage.success('状态刷新完成');
    }
  } catch (error: any) {
    ElMessage.error('获取健康状态失败: ' + error.message);
  } finally {
    healthLoading.value = false;
  }
};

const performQuickBackup = async () => {
  if (!userStore.user?.userId) {
    ElMessage.error('无法获取用户信息');
    return;
  }

  quickBackupLoading.value = true;
  try {
    const response = await systemMaintenanceAPI.performQuickBackup(userStore.user.userId);
    if (response.success) {
      ElMessage.success('快速备份已启动');
    }
  } catch (error: any) {
    ElMessage.error('快速备份失败: ' + error.message);
  } finally {
    quickBackupLoading.value = false;
  }
};

const performSystemCheck = async () => {
  if (!userStore.user?.userId) {
    ElMessage.error('无法获取用户信息');
    return;
  }

  systemCheckLoading.value = true;
  try {
    const response = await systemMaintenanceAPI.performSystemCheck(userStore.user.userId);
    if (response.success) {
      ElMessage.success('系统检查已完成');
      refreshHealth();
    }
  } catch (error: any) {
    ElMessage.error('系统检查失败: ' + error.message);
  } finally {
    systemCheckLoading.value = false;
  }
};

const clearSystemCache = async () => {
  if (!userStore.user?.userId) {
    ElMessage.error('无法获取用户信息');
    return;
  }

  clearCacheLoading.value = true;
  try {
    const response = await systemMaintenanceAPI.clearSystemCache(userStore.user.userId);
    if (response.success) {
      ElMessage.success('缓存清理已完成');
    }
  } catch (error: any) {
    ElMessage.error('缓存清理失败: ' + error.message);
  } finally {
    clearCacheLoading.value = false;
  }
};

const performBackup = async () => {
  if (!userStore.user?.userId) {
    ElMessage.error('无法获取用户信息');
    return;
  }

  backupLoading.value = true;
  try {
    const params = {
      operatorId: userStore.user.userId,
      operationType: 'DATA_BACKUP',
      backupType: backupForm.backupType,
      operationDetail: backupForm.description || '手动数据备份'
    };
    
    const response = await systemMaintenanceAPI.performDataBackup(params);
    if (response.success) {
      ElMessage.success('数据备份已启动');
      showBackupDialog.value = false;
      backupForm.description = '系统数据备份'; // 重置
    }
  } catch (error: any) {
    ElMessage.error('数据备份失败: ' + error.message);
  } finally {
    backupLoading.value = false;
  }
};

const performCleanup = async () => {
  if (cleanupForm.daysToKeep < 1) {
    ElMessage.error('保留天数必须大于0');
    return;
  }

  cleanupLoading.value = true;
  try {
    const response = await systemMaintenanceAPI.cleanupOldLogs(cleanupForm.daysToKeep);
    if (response.success) {
      ElMessage.success(`数据清理完成: ${response.data}`);
      showCleanupDialog.value = false;
    }
  } catch (error: any) {
    ElMessage.error('数据清理失败: ' + error.message);
  } finally {
    cleanupLoading.value = false;
  }
};

onMounted(() => {
  refreshHealth();
});
</script>

<style scoped>
/* 样式保持不变 */
.system-maintenance-container {
  padding: 20px;
}

.card-header {
  display: flex;
  align-items: center;
  gap: 10px;
  font-weight: bold;
}

.content {
  margin-top: 20px;
}

.health-status-card {
  margin-top: 20px;
  margin-bottom: 20px;
}

.health-status-content {
  padding: 10px;
}

.status-main {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 20px;
  padding-bottom: 15px;
  border-bottom: 1px solid #f0f0f0;
}

.timestamp {
  font-size: 14px;
  color: #999;
}

.quick-actions-bar {
  margin: 30px 0;
  padding: 20px;
  background: #f8f9fa;
  border-radius: 8px;
  display: flex;
  gap: 15px;
  justify-content: center;
}

.feature-cards {
  margin-top: 30px;
}

.feature-row {
  margin-bottom: 20px;
}

.feature-card {
  text-align: center;
  height: 250px;
  display: flex;
  flex-direction: column;
  justify-content: center;
  align-items: center;
  transition: all 0.3s ease;
}

.feature-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 10px 20px rgba(0, 0, 0, 0.15) !important;
}

.feature-icon {
  width: 60px;
  height: 60px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-bottom: 15px;
  font-size: 30px;
  background-color: #e6f7ff;
  color: #1890ff;
}

.feature-card:nth-child(2) .feature-icon {
  background-color: #fff7e6;
  color: #fa8c16;
}

.feature-card:nth-child(3) .feature-icon {
  background-color: #f6ffed;
  color: #52c41a;
}

.feature-card h3 {
  margin: 10px 0;
  color: #333;
  font-size: 18px;
}

.feature-card p {
  color: #666;
  font-size: 14px;
  margin: 10px 0;
  padding: 0 20px;
}

.form-tip {
  font-size: 12px;
  color: #999;
  margin-left: 10px;
}
</style>