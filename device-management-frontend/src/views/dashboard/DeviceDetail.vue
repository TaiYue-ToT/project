<template>
  <div class="device-detail-container">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>设备详情</span>
          <div>
            <el-button @click="router.back()">返回</el-button>
            <el-button 
              v-if="userStore.isAdmin()" 
              type="primary"
              @click="handleEdit"
            >
              编辑
            </el-button>
          </div>
        </div>
      </template>

      <div v-loading="loading" class="device-detail-content">
        <div v-if="!device" class="no-data">
          <el-empty description="设备不存在或加载失败" />
        </div>
        
        <div v-else>
          <el-row :gutter="20">
            <el-col :span="12">
              <el-descriptions :column="1" border>
                <el-descriptions-item label="设备名称">
                  {{ device.device_name }}
                </el-descriptions-item>
                <el-descriptions-item label="型号">
                  {{ device.model || '-' }}
                </el-descriptions-item>
                <el-descriptions-item label="规格">
                  {{ device.specification || '-' }}
                </el-descriptions-item>
                <el-descriptions-item label="状态">
                  <el-tag :type="getStatusTagType(device.status)">
                    {{ device.status }}
                  </el-tag>
                </el-descriptions-item>
              </el-descriptions>
            </el-col>

            <el-col :span="12">
              <el-descriptions :column="1" border>
                <el-descriptions-item label="分类">
                  {{ device.category_name || '-' }}
                </el-descriptions-item>
                <el-descriptions-item label="制造商">
                  {{ device.manufacturer_name || '-' }}
                </el-descriptions-item>
                <el-descriptions-item label="位置">
                  {{ device.location || '-' }}
                </el-descriptions-item>
                <el-descriptions-item label="价格">
                  {{ device.price ? `¥${device.price}` : '-' }}
                </el-descriptions-item>
              </el-descriptions>
            </el-col>
          </el-row>

          <!-- 借用记录 -->
          <el-card header="借用记录" style="margin-top: 20px;">
            <el-table :data="borrowRecords" v-loading="recordsLoading" empty-text="暂无借用记录">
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
                  <el-tag :type="getBorrowStatusTagType(row.borrowStatus)">
                    {{ row.borrowStatus }}
                  </el-tag>
                </template>
              </el-table-column>
              <el-table-column prop="purpose" label="借用目的" show-overflow-tooltip />
            </el-table>
          </el-card>
        </div>
      </div>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, watch } from 'vue';
import { useRouter, useRoute } from 'vue-router';
import { ElMessage } from 'element-plus';
import { deviceAPI } from '@/api/device';
import { borrowAPI } from '@/api/borrow';
import { useUserStore } from '@/stores/user';

const router = useRouter();
const route = useRoute();
const userStore = useUserStore();

const loading = ref(false);
const recordsLoading = ref(false);
const device = ref<any>(null);
const borrowRecords = ref<any[]>([]);

const parseDeviceIdentifier = (identifier: string) => {
  console.log('解析设备标识:', identifier);
  
  if (identifier.startsWith('name_')) {
    // 通过名称标识的设备
    return {
      type: 'name',
      value: decodeURIComponent(identifier.replace('name_', ''))
    };
  } else {
    // 通过ID标识的设备
    return {
      type: 'id',
      value: identifier
    };
  }
};

const getStatusTagType = (status: string) => {
  const map: any = {
    '在库': 'success',
    '借出': 'warning',
    '维修中': 'info',
    '报废': 'danger'
  };
  return map[status] || 'info';
};

const getBorrowStatusTagType = (status: string) => {
  const map: any = {
    'BORROWING': 'warning',
    'RETURNED': 'success',
    'OVERDUE': 'danger'
  };
  return map[status] || 'info';
};

const formatDate = (date: string) => {
  return date ? new Date(date).toLocaleDateString() : '-';
};

const formatDateTime = (dateTime: string) => {
  return dateTime ? new Date(dateTime).toLocaleString() : '-';
};

const loadDeviceDetail = async () => {
  const deviceIdentifier = route.params.id as string;
  console.log('加载设备详情，标识:', deviceIdentifier);
  
  if (!deviceIdentifier) {
    ElMessage.error('设备标识无效');
    router.back();
    return;
  }
  
  loading.value = true;
  try {
    const parsedIdentifier = parseDeviceIdentifier(deviceIdentifier);
    console.log('解析后的标识:', parsedIdentifier);
    
    let response;
    
    if (parsedIdentifier.type === 'name') {
      // 通过设备名称查找
      if (userStore.isAdmin()) {
        const allDevicesResponse = await deviceAPI.getAllForAdmin();
        const foundDevice = allDevicesResponse.data?.find(
          (d: any) => d.device_name === parsedIdentifier.value
        );
        if (foundDevice) {
          device.value = foundDevice;
        } else {
          throw new Error('未找到设备: ' + parsedIdentifier.value);
        }
      } else {
        const allDevicesResponse = await deviceAPI.getAllForUser();
        const foundDevice = allDevicesResponse.data?.find(
          (d: any) => d.device_name === parsedIdentifier.value
        );
        if (foundDevice) {
          device.value = foundDevice;
        } else {
          throw new Error('未找到设备: ' + parsedIdentifier.value);
        }
      }
    } else {
      // 通过设备ID查找
      if (userStore.isAdmin()) {
        response = await deviceAPI.getByIdForAdmin(parsedIdentifier.value);
        device.value = response.data;
      } else {
        response = await deviceAPI.getByIdForUser(parsedIdentifier.value);
        device.value = response.data;
      }
    }
    
    if (!device.value) {
      ElMessage.error('设备不存在');
      router.back();
      return;
    }
    
    console.log('设备数据加载成功:', device.value);
    
  } catch (error: any) {
    console.error('加载设备详情失败:', error);
    ElMessage.error(error.message || '加载设备详情失败');
    router.back();
  } finally {
    loading.value = false;
  }
};

const loadBorrowRecords = async () => {
  recordsLoading.value = true;
  try {
    const allRecordsResponse = await borrowAPI.getAllRecords();
    
    if (device.value && device.value.device_name) {
      borrowRecords.value = (allRecordsResponse.data || []).filter(
        (record: any) => record.deviceName === device.value.device_name
      );
    } else {
      borrowRecords.value = [];
    }
  } catch (error: any) {
    console.error('加载借用记录失败:', error);
    borrowRecords.value = [];
  } finally {
    recordsLoading.value = false;
  }
};

const handleEdit = () => {
  const deviceIdentifier = route.params.id as string;
  if (deviceIdentifier) {
    router.push(`/dashboard/devices/edit/${deviceIdentifier}`);
  }
};

// 监听路由变化
watch(() => route.params.id, (newId) => {
  if (newId) {
    loadDeviceDetail();
    loadBorrowRecords();
  }
});

onMounted(() => {
  console.log('设备详情页面挂载');
  loadDeviceDetail();
  loadBorrowRecords();
});
</script>

<style scoped>
.device-detail-container {
  padding: 0;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.device-detail-content {
  min-height: 400px;
}

.no-data {
  text-align: center;
  padding: 50px 0;
}
</style>