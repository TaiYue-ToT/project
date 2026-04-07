<template>
  <div class="maintenance-management-container">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>维修记录管理</span>
          <div>
            <el-button type="primary" @click="showCreateDialog = true">
              <el-icon><Plus /></el-icon>
              上报维修
            </el-button>
          </div>
        </div>
      </template>

      <!-- 搜索筛选 -->
<div class="search-filter">
  <el-input
    v-model="searchParams.keyword"
    placeholder="搜索设备名称、故障描述"
    style="width: 300px;"
    clearable
    @clear="handleSearch"
    @keyup.enter="handleSearch"
  >
    <template #append>
      <el-button @click="handleSearch">
        <el-icon><Search /></el-icon>
      </el-button>
    </template>
  </el-input>

  <el-select
    v-model="searchParams.status"
    placeholder="维修状态"
    clearable
    style="width: 150px; margin-left: 10px;"
    @change="handleSearch"
  >
    <el-option 
      v-for="option in statusOptions"
      :key="option.value"
      :label="option.label"
      :value="option.value"
    />
  </el-select>
</div>

      <!-- 维修记录表格 -->
      <el-table
        :data="paginatedRecords"
        v-loading="loading"
        style="width: 100%; margin-top: 20px;"
      >
        <el-table-column prop="maintenanceId" label="维修ID" width="80" />
        <el-table-column prop="deviceName" label="设备名称" min-width="150" />
        <el-table-column prop="deviceId" label="设备ID" width="120" />
        <el-table-column prop="faultDescription" label="故障描述" min-width="200" show-overflow-tooltip />
        <el-table-column prop="reportUserName" label="上报人" width="120" />
        <el-table-column prop="reportTime" label="上报时间" width="180">
          <template #default="{ row }">
            {{ formatDateTime(row.reportTime) }}
          </template>
        </el-table-column>
        <el-table-column prop="maintenanceStatus" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="getStatusTagType(row.maintenanceStatus)">
              {{ getStatusText(row.maintenanceStatus) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="maintenancePerson" label="维修人员" width="120" />
        <el-table-column prop="cost" label="维修费用" width="100">
          <template #default="{ row }">
            {{ row.cost ? `¥${row.cost}` : '-' }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="{ row }">
            <el-button size="small" @click="handleView(row.maintenanceId)">
              详情
            </el-button>
            <el-button 
              v-if="userStore.isAdmin() && row.maintenanceStatus !== 'COMPLETED'" 
              size="small" 
              type="primary"
              @click="handleUpdateStatus(row)"
            >
              更新状态
            </el-button>
            <el-button 
              v-if="userStore.isAdmin()" 
              size="small" 
              type="danger"
              @click="handleDelete(row.maintenanceId, row.deviceName)"
            >
              删除
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- 分页 -->
      <div class="pagination-container">
        <el-pagination
          v-model:current-page="searchParams.page"
          v-model:page-size="searchParams.size"
          :total="filteredRecords.length"
          :page-sizes="[10, 20, 50, 100]"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
        />
      </div>
    </el-card>

    <!-- 创建维修记录对话框 -->
    <el-dialog
      v-model="showCreateDialog"
      title="上报设备维修"
      width="600px"
    >
      <el-form
        ref="createFormRef"
        :model="createForm"
        :rules="createRules"
        label-width="100px"
      >
        <el-form-item label="选择设备" prop="deviceId">
          <el-select 
            v-model="createForm.deviceId" 
            placeholder="请选择需要维修的设备"
            style="width: 100%;"
            filterable
            :loading="devicesLoading"
          >
            <el-option
              v-for="device in availableDevices"
              :key="device.device_id"
              :label="getDeviceLabel(device)"
              :value="device.device_id"
            />
          </el-select>
        </el-form-item>

        <el-form-item label="故障描述" prop="faultDescription">
          <el-input
            v-model="createForm.faultDescription"
            type="textarea"
            :rows="4"
            placeholder="请详细描述设备故障情况"
            maxlength="500"
            show-word-limit
          />
        </el-form-item>

        <el-form-item label="联系方式" prop="contactInfo">
          <el-input
            v-model="createForm.contactInfo"
            placeholder="请输入联系方式（手机号或邮箱）"
          />
        </el-form-item>
      </el-form>

      <template #footer>
        <el-button @click="showCreateDialog = false">取消</el-button>
        <el-button 
          type="primary" 
          @click="handleCreateSubmit"
          :loading="submitting"
        >
          提交
        </el-button>
      </template>
    </el-dialog>

    <!-- 更新状态对话框 -->
    <el-dialog
      v-model="showStatusDialog"
      title="更新维修状态"
      width="500px"
    >
      <el-form
        ref="statusFormRef"
        :model="statusForm"
        label-width="100px"
      >
        <el-form-item label="当前状态">
          <el-tag :type="getStatusTagType(selectedRecord?.maintenanceStatus)">
            {{ getStatusText(selectedRecord?.maintenanceStatus) }}
          </el-tag>
        </el-form-item>

        <el-form-item label="新状态" prop="status">
          <el-select v-model="statusForm.status" placeholder="请选择新状态" style="width: 100%;">
            <el-option label="维修中" value="IN_PROGRESS" />
            <el-option label="已完成" value="COMPLETED" />
          </el-select>
        </el-form-item>

        <div v-if="statusForm.status === 'COMPLETED'">
          <el-form-item label="维修结果" prop="result">
            <el-input
              v-model="statusForm.result"
              type="textarea"
              :rows="3"
              placeholder="请输入维修结果"
            />
          </el-form-item>

          <el-form-item label="维修费用" prop="cost">
            <el-input-number
              v-model="statusForm.cost"
              :min="0"
              :precision="2"
              style="width: 100%;"
              placeholder="请输入维修费用"
            />
          </el-form-item>

          <el-form-item label="维修人员" prop="maintenancePerson">
            <el-input
              v-model="statusForm.maintenancePerson"
              placeholder="请输入维修人员姓名"
            />
          </el-form-item>
        </div>
      </el-form>

      <template #footer>
        <el-button @click="showStatusDialog = false">取消</el-button>
        <el-button 
          type="primary" 
          @click="handleStatusSubmit"
          :loading="submitting"
        >
          更新
        </el-button>
      </template>
    </el-dialog>

    <!-- 维修记录详情对话框 -->
    <el-dialog
      v-model="showDetailDialog"
      title="维修记录详情"
      width="700px"
    >
      <div v-loading="detailLoading" class="record-detail">
        <div v-if="selectedRecord">
          <el-descriptions :column="2" border>
            <el-descriptions-item label="维修ID">
              {{ selectedRecord.maintenanceId }}
            </el-descriptions-item>
            <el-descriptions-item label="设备名称">
              {{ selectedRecord.deviceName }}
            </el-descriptions-item>
            
            <el-descriptions-item label="设备ID">
              {{ selectedRecord.deviceId }}
            </el-descriptions-item>
            <el-descriptions-item label="上报人">
              {{ selectedRecord.reportUserName }} (ID: {{ selectedRecord.reportUserId }})
            </el-descriptions-item>
            
            <el-descriptions-item label="上报时间">
              {{ formatDateTime(selectedRecord.reportTime) }}
            </el-descriptions-item>
            <el-descriptions-item label="维修状态">
              <el-tag :type="getStatusTagType(selectedRecord.maintenanceStatus)">
                {{ getStatusText(selectedRecord.maintenanceStatus) }}
              </el-tag>
            </el-descriptions-item>
            
            <el-descriptions-item label="完成时间" v-if="selectedRecord.finishTime">
              {{ formatDateTime(selectedRecord.finishTime) }}
            </el-descriptions-item>
            <el-descriptions-item label="维修人员" v-if="selectedRecord.maintenancePerson">
              {{ selectedRecord.maintenancePerson }}
            </el-descriptions-item>
            
            <el-descriptions-item label="维修费用" v-if="selectedRecord.cost">
              ¥{{ selectedRecord.cost }}
            </el-descriptions-item>
            <el-descriptions-item label="联系方式" v-if="selectedRecord.contactInfo">
              {{ selectedRecord.contactInfo }}
            </el-descriptions-item>
            
            <el-descriptions-item label="故障描述" :span="2">
              <div style="min-height: 60px; padding: 8px; background: #f5f7fa; border-radius: 4px;">
                {{ selectedRecord.faultDescription }}
              </div>
            </el-descriptions-item>
            
            <el-descriptions-item label="维修结果" :span="2" v-if="selectedRecord.maintenanceResult">
              <div style="min-height: 60px; padding: 8px; background: #f5f7fa; border-radius: 4px;">
                {{ selectedRecord.maintenanceResult }}
              </div>
            </el-descriptions-item>
          </el-descriptions>
        </div>
        
        <div v-else class="no-data">
          <el-empty description="未找到记录详情" />
        </div>
      </div>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted, computed } from 'vue';
import { ElMessage, ElMessageBox, type FormInstance, type FormRules } from 'element-plus';
import { maintenanceAPI } from '@/api/maintenance';
import { deviceAPI } from '@/api/device';
import { useUserStore } from '@/stores/user';
import type { MaintenanceRecordDTO } from '@/types';

const userStore = useUserStore();

const loading = ref(false);
const detailLoading = ref(false);
const submitting = ref(false);
const devicesLoading = ref(false);
const showCreateDialog = ref(false);
const showStatusDialog = ref(false);
const showDetailDialog = ref(false);

const createFormRef = ref<FormInstance>();
const statusFormRef = ref<FormInstance>();

const records = ref<MaintenanceRecordDTO[]>([]);
const availableDevices = ref<any[]>([]);
const selectedRecord = ref<MaintenanceRecordDTO | null>(null);

const searchParams = reactive({
  keyword: '',
  status: '',
  page: 1,
  size: 10
});

const createForm = reactive({
  deviceId: '',
  faultDescription: '',
  contactInfo: '',
  reportUserId: userStore.user?.userId || 0
});

const statusForm = reactive({
  status: '',
  result: '',
  cost: 0,
  maintenancePerson: ''
});

const createRules: FormRules = {
  deviceId: [
    { required: true, message: '请选择设备', trigger: 'change' }
  ],
  faultDescription: [
    { required: true, message: '请输入故障描述', trigger: 'blur' },
    { min: 10, message: '故障描述至少10个字符', trigger: 'blur' }
  ],
  contactInfo: [
    { required: true, message: '请输入联系方式', trigger: 'blur' }
  ]
};

// 状态显示函数
const getStatusText = (status?: string) => {
  const statusMap: any = {
    'REPORTED': '已上报',
    'IN_PROGRESS': '维修中', 
    'COMPLETED': '已完成'
  };
  
  const reverseMap: any = {
    '已上报': 'REPORTED',
    '维修中': 'IN_PROGRESS', 
    '已完成': 'COMPLETED'
  };
  
  const englishStatus = reverseMap[status] || status;
  return statusMap[englishStatus] || status || '未知状态';
};

const getStatusValue = (status?: string) => {
  const valueMap: any = {
    '已上报': 'REPORTED',
    '维修中': 'IN_PROGRESS',
    '已完成': 'COMPLETED'
  };
  return valueMap[status] || status;
};

const getStatusTagType = (status?: string) => {
  const map: any = {
    'REPORTED': 'warning',
    'IN_PROGRESS': 'primary', 
    'COMPLETED': 'success'
  };
  return map[status] || 'info';
};
const statusOptions = [
  { label: '已上报', value: 'REPORTED' },
  { label: '维修中', value: 'IN_PROGRESS' },
  { label: '已完成', value: 'COMPLETED' }
];
const formatDateTime = (dateTime?: string) => {
  if (!dateTime) return '-';
  return new Date(dateTime).toLocaleString('zh-CN');
};

const getDeviceLabel = (device: any) => {
  return `${device.device_name} (${device.model || '无型号'}) - ${device.location || '未知位置'}`;
};

// 过滤记录 
const filteredRecords = computed(() => {
  if (!records.value.length) return [];
  
  let result = [...records.value];

  // 关键词搜索
  if (searchParams.keyword) {
    const keyword = searchParams.keyword.toLowerCase().trim();
    result = result.filter(record => 
      (record.deviceName && record.deviceName.toLowerCase().includes(keyword)) ||
      (record.faultDescription && record.faultDescription.toLowerCase().includes(keyword)) ||
      (record.maintenancePerson && record.maintenancePerson.toLowerCase().includes(keyword))
    );
  }

  // 状态筛选 
  if (searchParams.status) {
    result = result.filter(record => {
      const recordStatus = getStatusValue(record.maintenanceStatus);
      return recordStatus === searchParams.status;
    });
  }

  return result;
});
// 分页记录
const paginatedRecords = computed(() => {
  const start = (searchParams.page - 1) * searchParams.size;
  const end = start + searchParams.size;
  return filteredRecords.value.slice(start, end);
});

// 加载维修记录
const loadRecords = async () => {
  loading.value = true;
  try {
    let response;
    
    console.log('开始加载维修记录，用户ID:', userStore.user?.userId);
    
    if (userStore.isAdmin()) {
      response = await maintenanceAPI.getAll();
    } else {
      const userId = userStore.user?.userId;
      if (!userId) {
        ElMessage.error('无法获取用户信息');
        return;
      }
      response = await maintenanceAPI.getByUser(userId);
    }
    
    console.log('维修记录加载成功，数据量:', response.data?.length);
    console.log('第一条记录的状态:', response.data?.[0]?.maintenanceStatus);
    
    records.value = response.data || [];
    
  } catch (error: any) {
    console.error('加载维修记录失败:', error);
    
    if (error.response) {
      console.error('错误响应:', error.response);
      console.error('错误URL:', error.config?.url);
      console.error('请求参数:', error.config?.params);
    }
    
    ElMessage.error('加载维修记录失败: ' + (error.message || '未知错误'));
  } finally {
    loading.value = false;
  }
};

// 搜索处理
const handleSearch = () => {
  searchParams.page = 1;
};
const loadRecordsFallback = async () => {
  try {
    const response = await maintenanceAPI.getAll();
    let allRecords = response.data || [];
    
    if (!userStore.isAdmin()) {
      const userId = userStore.user?.userId;
      allRecords = allRecords.filter(record => record.reportUserId === userId);
    }
    
    // 状态筛选
    if (searchParams.status) {
      const chineseStatus = getStatusText(searchParams.status);
      allRecords = allRecords.filter(record => record.maintenanceStatus === chineseStatus);
    }
    
    records.value = allRecords;
    ElMessage.success('数据加载成功');
    
  } catch (fallbackError: any) {
    console.error('备用方案也失败了:', fallbackError);
    ElMessage.error('无法加载维修记录，请检查网络连接或联系管理员');
  }
};
// 加载可用设备
const loadAvailableDevices = async () => {
  devicesLoading.value = true;
  try {
    const response = await deviceAPI.getAllForUser();
    availableDevices.value = response.data || [];
  } catch (error: any) {
    console.error('加载设备列表失败:', error);
  } finally {
    devicesLoading.value = false;
  }
};

const handleSizeChange = (size: number) => {
  searchParams.size = size;
};

const handleCurrentChange = (page: number) => {
  searchParams.page = page;
};

const handleView = async (maintenanceId?: number) => {
  if (!maintenanceId) return;
  
  detailLoading.value = true;
  try {
    const response = await maintenanceAPI.getById(maintenanceId);
    selectedRecord.value = response.data;
    showDetailDialog.value = true;
  } catch (error: any) {
    console.error('获取维修记录详情失败:', error);
    ElMessage.error('获取详情失败: ' + error.message);
  } finally {
    detailLoading.value = false;
  }
};

const handleUpdateStatus = (record: MaintenanceRecordDTO) => {
  selectedRecord.value = record;
  statusForm.status = '';
  statusForm.result = '';
  statusForm.cost = 0;
  statusForm.maintenancePerson = '';
  showStatusDialog.value = true;
};

const handleDelete = async (maintenanceId?: number, deviceName?: string) => {
  if (!maintenanceId) return;

  try {
    await ElMessageBox.confirm(
      `确定要删除设备"${deviceName}"的维修记录吗？此操作不可恢复。`,
      '警告',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }
    );

    await maintenanceAPI.delete(maintenanceId);
    ElMessage.success('删除成功');
    loadRecords();
  } catch (error: any) {
    if (error !== 'cancel') {
      console.error('删除维修记录失败:', error);
      ElMessage.error('删除失败: ' + error.message);
    }
  }
};

const handleCreateSubmit = async () => {
  if (!createFormRef.value) return;

  try {
    await createFormRef.value.validate();
    submitting.value = true;

    const submitData: MaintenanceRecordDTO = {
      deviceId: createForm.deviceId,
      faultDescription: createForm.faultDescription,
      reportUserId: userStore.user?.userId || 0,
      contactInfo: createForm.contactInfo
    };

    await maintenanceAPI.create(submitData);
    ElMessage.success('维修记录上报成功');
    showCreateDialog.value = false;
    createFormRef.value.resetFields();
    loadRecords();
  } catch (error: any) {
    console.error('创建维修记录失败:', error);
    ElMessage.error('创建失败: ' + error.message);
  } finally {
    submitting.value = false;
  }
};

const handleStatusSubmit = async () => {
  if (!selectedRecord.value?.maintenanceId) return;

  try {
    submitting.value = true;

    if (statusForm.status === 'COMPLETED') {
      // 完成维修
      await maintenanceAPI.complete(
        selectedRecord.value.maintenanceId,
        statusForm.result,
        statusForm.cost,
        statusForm.maintenancePerson
      );
    } else {
      // 更新状态
      await maintenanceAPI.updateStatus(selectedRecord.value.maintenanceId, statusForm.status);
    }

    ElMessage.success('状态更新成功');
    showStatusDialog.value = false;
    loadRecords(); // 重新加载数据
  } catch (error: any) {
    console.error('更新状态失败:', error);
    ElMessage.error('更新失败: ' + error.message);
  } finally {
    submitting.value = false;
  }
};
onMounted(() => {
  console.log('用户信息:', userStore.user);
  console.log('是否为管理员:', userStore.isAdmin());
  loadRecords();
  loadAvailableDevices();
});
</script>

<style scoped>
.maintenance-management-container {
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