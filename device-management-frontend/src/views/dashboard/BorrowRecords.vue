<template>
  <div class="borrow-records-container">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>借用记录</span>
        </div>
      </template>

      <!-- 筛选条件 -->
      <div class="search-filter">
        <el-select
          v-model="searchParams.status"
          placeholder="借用状态"
          clearable
          style="width: 150px;"
          @change="handleSearch"
        >
          <el-option label="借用中" value="BORROWING" />
          <el-option label="已归还" value="RETURNED" />
          <el-option label="超期未归" value="OVERDUE" />
        </el-select>

        <el-button @click="handleSearch" style="margin-left: 10px;">
          搜索
        </el-button>
      </div>

      <!-- 借用记录表格 -->
      <el-table
        :data="paginatedRecords"
        v-loading="loading"
        style="width: 100%; margin-top: 20px;"
      >
        <el-table-column prop="recordId" label="记录ID" width="80" />
        <el-table-column prop="deviceId" label="设备ID" width="120" />
        <el-table-column prop="deviceName" label="设备名称" min-width="150" />
        <el-table-column prop="userName" label="借用人" width="120" />
        <el-table-column prop="borrowTime" label="借用时间" width="180">
          <template #default="{ row }">
            {{ formatDateTime(row.borrowTime) }}
          </template>
        </el-table-column>
        <el-table-column prop="expectedReturn" label="预计归还" width="120">
          <template #default="{ row }">
            {{ formatDate(row.expectedReturn) }}
          </template>
        </el-table-column>
        <el-table-column prop="actualReturn" label="实际归还" width="180">
          <template #default="{ row }">
            {{ row.actualReturn ? formatDateTime(row.actualReturn) : '-' }}
          </template>
        </el-table-column>
        <el-table-column prop="borrowStatus" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="getStatusTagType(row.borrowStatus)">
              {{ getStatusDisplayText(row.borrowStatus) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="purpose" label="借用目的" min-width="200" show-overflow-tooltip />
        <el-table-column label="操作" width="150" fixed="right">
          <template #default="{ row }">
            <el-button 
              v-if="canReturn(row)" 
              size="small" 
              type="success"
              @click="handleReturn(row.recordId)"
            >
              归还
            </el-button>
            <el-button 
              size="small" 
              @click="handleView(row.recordId)"
            >
              详情
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- 分页 -->
      <div class="pagination-container">
        <el-pagination
          v-model:current-page="searchParams.page"
          v-model:page-size="searchParams.size"
          :total="total"
          :page-sizes="[10, 20, 50, 100]"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
        />
      </div>

      <!-- 借用记录详情对话框 -->
      <el-dialog
        v-model="showDetailDialog"
        title="借用记录详情"
        width="700px"
        :before-close="handleDetailClose"
      >
        <div v-loading="detailLoading" class="record-detail">
          <div v-if="selectedRecord">
            <el-descriptions :column="2" border>
              <el-descriptions-item label="记录ID">
                {{ selectedRecord.recordId }}
              </el-descriptions-item>
              <el-descriptions-item label="设备名称">
                {{ selectedRecord.deviceName }}
              </el-descriptions-item>
              
              <el-descriptions-item label="设备ID">
                {{ selectedRecord.deviceId }}
              </el-descriptions-item>
              <el-descriptions-item label="借用人">
                {{ selectedRecord.userName }} (ID: {{ selectedRecord.userId }})
              </el-descriptions-item>
              
              <el-descriptions-item label="借用时间">
                {{ formatDateTime(selectedRecord.borrowTime) }}
              </el-descriptions-item>
              <el-descriptions-item label="预计归还">
                {{ formatDate(selectedRecord.expectedReturn) }}
              </el-descriptions-item>
              
              <el-descriptions-item label="实际归还">
                {{ selectedRecord.actualReturn ? formatDateTime(selectedRecord.actualReturn) : '未归还' }}
              </el-descriptions-item>
              <el-descriptions-item label="借用状态">
                <el-tag :type="getStatusTagType(selectedRecord.borrowStatus)">
                  {{ getStatusDisplayText(selectedRecord.borrowStatus) }}
                </el-tag>
              </el-descriptions-item>
              
              <el-descriptions-item v-if="selectedRecord.managerName" label="审批人">
                {{ selectedRecord.managerName }} (ID: {{ selectedRecord.managerId }})
              </el-descriptions-item>
              
              <el-descriptions-item label="借用目的" :span="2">
                <div style="min-height: 60px; padding: 8px; background: #f5f7fa; border-radius: 4px;">
                  {{ selectedRecord.purpose || '无说明' }}
                </div>
              </el-descriptions-item>
            </el-descriptions>
            
            <div style="margin-top: 20px; text-align: center;">
              <el-button 
                v-if="canReturn(selectedRecord)" 
                type="success"
                @click="handleReturnFromDetail(selectedRecord.recordId)"
              >
                立即归还
              </el-button>
              <el-button @click="showDetailDialog = false">
                关闭
              </el-button>
            </div>
          </div>
          
          <div v-else class="no-data">
            <el-empty description="未找到记录详情" />
          </div>
        </div>
      </el-dialog>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted, computed } from 'vue';
import { ElMessage, ElMessageBox } from 'element-plus';
import { borrowAPI } from '@/api/borrow';
import { useUserStore } from '@/stores/user';
import { BORROW_STATUS_TEXT } from '@/types';

const userStore = useUserStore();

const loading = ref(false);
const records = ref<any[]>([]);
const total = ref(0);

// 详情对话框相关
const showDetailDialog = ref(false);
const selectedRecord = ref<any>(null);
const detailLoading = ref(false);

const searchParams = reactive({
  status: '',
  page: 1,
  size: 10
});

// 分页记录
const paginatedRecords = computed(() => {
  const start = (searchParams.page - 1) * searchParams.size;
  const end = start + searchParams.size;
  return records.value.slice(start, end);
});

// 状态显示函数
const getStatusDisplayText = (status: string) => {
  if (BORROW_STATUS_TEXT[status]) {
    return BORROW_STATUS_TEXT[status];
  }
  
  const fallbackMap: any = {
    'BORROWING': '借用中',
    '借用中': '借用中',
    'RETURNED': '已归还',
    '已归还': '已归还',
    'OVERDUE': '超期未归', 
    '超期未归': '超期未归',
    'PENDING': '待审批',
    '待审批': '待审批'
  };
  
  return fallbackMap[status] || status || '未知状态';
};

const getStatusTagType = (status: string) => {
  const map: any = {
    'BORROWING': 'warning',
    '借用中': 'warning',
    'RETURNED': 'success',
    '已归还': 'success',
    'OVERDUE': 'danger',
    '超期未归': 'danger',
    'PENDING': 'info',
    '待审批': 'info'
  };
  return map[status] || 'info';
};

const canReturn = computed(() => (row: any) => {
  return (row.borrowStatus === 'BORROWING' || row.borrowStatus === '借用中') && 
         row.userId === userStore.user?.userId;
});

const formatDateTime = (dateTime: string) => {
  if (!dateTime) return '-';
  return new Date(dateTime).toLocaleString('zh-CN');
};

const formatDate = (date: string) => {
  if (!date) return '-';
  return new Date(date).toLocaleDateString('zh-CN');
};

// 加载记录
const loadRecords = async () => {
  loading.value = true;
  try {
    let response;
    
    if (userStore.isAdmin()) {
      response = await borrowAPI.getAllRecords();
    } else {
      const userId = userStore.user?.userId;
      if (!userId) {
        ElMessage.error('无法获取用户信息');
        return;
      }
      response = await borrowAPI.getRecordsByUserId(userId);
    }
    
    if (response.data) {
      records.value = response.data;
      
      // 状态过滤
      if (searchParams.status) {
        const chineseStatus = getStatusDisplayText(searchParams.status);
        records.value = records.value.filter((record: any) => 
          record.borrowStatus === chineseStatus
        );
      }
      
      total.value = records.value.length;
    } else {
      records.value = [];
      total.value = 0;
    }
  } catch (error: any) {
    console.error('加载借用记录失败:', error);
    ElMessage.error('加载借用记录失败: ' + error.message);
  } finally {
    loading.value = false;
  }
};

// 搜索处理
const handleSearch = () => {
  searchParams.page = 1;
  loadRecords();
};

// 分页处理
const handleSizeChange = (size: number) => {
  searchParams.size = size;
  loadRecords();
};

const handleCurrentChange = (page: number) => {
  searchParams.page = page;
  loadRecords();
};

// 归还设备
const handleReturn = async (recordId: number) => {
  try {
    await ElMessageBox.confirm('确定要归还这个设备吗？', '确认归还', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    });

    await borrowAPI.returnDevice(recordId);
    ElMessage.success('归还成功');
    loadRecords();
  } catch (error) {
    // 用户取消或操作失败
  }
};

// 查看详情
const handleView = async (recordId: number) => {
  try {
    detailLoading.value = true;
    
    // 从现有记录中查找
    const record = records.value.find((r: any) => r.recordId === recordId);
    
    if (record) {
      selectedRecord.value = record;
      showDetailDialog.value = true;
    } else {
      ElMessage.error('未找到该借用记录');
    }
  } catch (error: any) {
    console.error('获取记录详情失败:', error);
    ElMessage.error('获取记录详情失败: ' + error.message);
  } finally {
    detailLoading.value = false;
  }
};

// 对话框关闭处理
const handleDetailClose = (done: () => void) => {
  selectedRecord.value = null;
  done();
};

// 从详情对话框归还设备
const handleReturnFromDetail = async (recordId: number) => {
  try {
    await ElMessageBox.confirm('确定要归还这个设备吗？', '确认归还', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    });

    await borrowAPI.returnDevice(recordId);
    ElMessage.success('归还成功');
    
    // 关闭对话框并刷新列表
    showDetailDialog.value = false;
    loadRecords();
  } catch (error) {
    // 用户取消或操作失败
  }
};

onMounted(() => {
  loadRecords();
});
</script>

<style scoped>
.borrow-records-container {
  padding: 0;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.search-filter {
  display: flex;
  gap: 10px;
  align-items: center;
}

.pagination-container {
  display: flex;
  justify-content: flex-end;
  margin-top: 20px;
}

.record-detail {
  min-height: 400px;
}

.no-data {
  text-align: center;
  padding: 50px 0;
}

:deep(.el-descriptions__label) {
  font-weight: bold;
  width: 100px;
}

:deep(.el-descriptions__content) {
  padding: 8px 12px;
}
</style>