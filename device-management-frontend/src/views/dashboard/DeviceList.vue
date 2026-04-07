<template>
  <div class="device-list-container">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>设备列表</span>
          <div>
            <el-button 
              v-if="userStore.isAdmin()" 
              type="primary" 
              @click="router.push('/dashboard/devices/create')"
            >
              <el-icon><Plus /></el-icon>
              添加设备
            </el-button>
          </div>
        </div>
      </template>

      <!-- 搜索筛选 -->
      <div class="search-filter">
        <el-input
          v-model="searchParams.keyword"
          placeholder="搜索设备名称、型号"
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
          placeholder="设备状态"
          clearable
          style="width: 150px; margin-left: 10px;"
          @change="handleSearch"
        >
          <el-option label="在库" value="在库" />
          <el-option label="借出" value="借出" />
          <el-option label="维修中" value="维修中" />
          <el-option label="报废" value="报废" />
        </el-select>

        <el-select
          v-model="searchParams.categoryName"
          placeholder="设备分类"
          clearable
          style="width: 200px; margin-left: 10px;"
          @change="handleSearch"
        >
          <el-option
            v-for="category in categories"
            :key="category.category_name"
            :label="category.category_name"
            :value="category.category_name"
          />
        </el-select>
      </div>

      <!-- 设备表格 -->
      <el-table
        :data="paginatedDevices"
        v-loading="loading"
        style="width: 100%; margin-top: 20px;"
      >
        <!-- 管理员显示设备ID -->
        <el-table-column 
          v-if="userStore.isAdmin()" 
          label="设备ID" 
          width="120" 
        >
          <template #default="{ row }">
            <span v-if="getDeviceId(row)" class="device-id">
              {{ getDeviceId(row) }}
            </span>
            <span v-else class="no-id">
              无ID
            </span>
          </template>
        </el-table-column>
        
        <el-table-column prop="device_name" label="设备名称" min-width="150" />
        <el-table-column prop="model" label="型号" width="120" />
        <el-table-column label="分类" width="120">
          <template #default="{ row }">
            {{ getCategoryName(row) }}
          </template>
        </el-table-column>
        <el-table-column prop="manufacturer_name" label="制造商" width="120" />
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="getStatusTagType(getDeviceStatus(row))">
              {{ getStatusText(getDeviceStatus(row)) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="location" label="位置" width="120" />
        <el-table-column label="价格" width="100">
          <template #default="{ row }">
            {{ getDevicePrice(row) ? `¥${getDevicePrice(row)}` : '-' }}
          </template>
        </el-table-column>
        <el-table-column label="操作" :width="userStore.isAdmin() ? 200 : 80" fixed="right">
          <template #default="{ row }">
            <el-button 
              size="small" 
              @click="handleView(row)"
            >
              查看
            </el-button>
            <!-- 只有管理员显示编辑和删除按钮 -->
            <el-button 
              v-if="userStore.isAdmin()" 
              size="small" 
              type="primary"
              @click="handleEdit(row)"
            >
              编辑
            </el-button>
            <el-button 
              v-if="userStore.isAdmin()" 
              size="small" 
              type="danger"
              @click="handleDelete(row)"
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
          :total="filteredDevices.length"
          :page-sizes="[10, 20, 50, 100]"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
        />
      </div>
    </el-card>

    <el-dialog
      v-model="showDeviceDetail"
      title="设备详情"
      width="600px"
      v-if="selectedDevice"
    >
      <div v-if="selectedDevice">
        <el-descriptions :column="1" border>
          <el-descriptions-item label="设备名称">
            {{ selectedDevice.device_name }}
          </el-descriptions-item>
          <el-descriptions-item label="型号">
            {{ selectedDevice.model || '-' }}
          </el-descriptions-item>
          <el-descriptions-item label="规格">
            {{ selectedDevice.specification || '-' }}
          </el-descriptions-item>
          <el-descriptions-item label="分类">
            {{ getCategoryName(selectedDevice) }}
          </el-descriptions-item>
          <el-descriptions-item label="制造商">
            {{ selectedDevice.manufacturer_name || '-' }}
          </el-descriptions-item>
          <el-descriptions-item label="状态">
            <el-tag :type="getStatusTagType(getDeviceStatus(selectedDevice))">
              {{ getStatusText(getDeviceStatus(selectedDevice)) }}
            </el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="位置">
            {{ selectedDevice.location || '-' }}
          </el-descriptions-item>
          <el-descriptions-item label="价格">
            {{ getDevicePrice(selectedDevice) ? `¥${getDevicePrice(selectedDevice)}` : '-' }}
          </el-descriptions-item>
          <el-descriptions-item label="描述" v-if="selectedDevice.description">
            {{ selectedDevice.description }}
          </el-descriptions-item>
        </el-descriptions>
      </div>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, computed } from 'vue';
import { useRouter } from 'vue-router';
import { ElMessage, ElMessageBox } from 'element-plus';
import { useUserStore } from '@/stores/user';
import { deviceAPI } from '@/api/device';
import { categoryAPI } from '@/api/category';
import { EQUIPMENT_STATUS_TEXT } from '@/types';

const router = useRouter();
const userStore = useUserStore();

const loading = ref(false);
const devices = ref<any[]>([]);
const categories = ref<any[]>([]);
const selectedDevice = ref(null);
const showDeviceDetail = ref(false);

const searchParams = ref({
  keyword: '',
  status: '',
  categoryName: '',
  page: 1,
  size: 10
});
const getDeviceIdentifier = (device: any) => {
  // 优先使用设备ID
  const deviceId = getDeviceId(device);
  
  if (deviceId) {
    return deviceId.toString();
  }
  
  // 如果没有ID，使用设备名称作为后备
  if (device.device_name) {
    return encodeURIComponent(`name_${device.device_name}`);
  }
  
  return null;
};
// 状态文本转换函数
const getStatusText = (status: string) => {
  if (['在库', '借出', '维修中', '报废'].includes(status)) {
    return status;
  }
  return EQUIPMENT_STATUS_TEXT[status] || status || '未知状态';
};

// 状态标签类型判断
const getStatusTagType = (status: string) => {
  const statusMap: any = {
    'IN_STOCK': 'success',
    'LENT_OUT': 'warning', 
    'UNDER_REPAIR': 'info',
    'SCRAPPED': 'danger',
    '在库': 'success',
    '借出': 'warning',
    '维修中': 'info',
    '报废': 'danger'
  };
  
  return statusMap[status] || 'info';
};

// 在 DeviceList.vue 中修改 getDeviceId 方法
const getDeviceId = (device: any) => {
  // 设备ID是字符串编码，直接返回
  const deviceId = device.device_id || device.id || device.deviceId;
  
  if (deviceId && deviceId.toString().trim() !== '') {
    console.log('找到设备ID:', deviceId, '类型:', typeof deviceId);
    return deviceId.toString();
  }
  
  console.log('未找到设备ID，设备数据:', device);
  return null;
};
// 获取设备状态
const getDeviceStatus = (device: any) => {
  return device.status || device.device_status || device.state || device.deviceState || 'UNKNOWN';
};

// 获取设备价格
const getDevicePrice = (device: any) => {
  return device.price || device.device_price || device.cost;
};

// 分类名称获取函数
const getCategoryName = (device: any) => {
  const categoryName = device.category_name || device.categoryName || 
                      device.category?.category_name || device.category?.name;
  
  if (categoryName) {
    return categoryName;
  }
  
  const categoryId = device.category_id || device.categoryId;
  if (categoryId && categories.value.length > 0) {
    const category = categories.value.find(cat => cat.category_id === categoryId);
    return category ? category.category_name : '未知分类';
  }
  
  return '-';
};

// 过滤设备
const filteredDevices = computed(() => {
  if (!devices.value.length) return [];
  
  let result = [...devices.value];

  // 关键词搜索
  if (searchParams.value.keyword) {
    const keyword = searchParams.value.keyword.toLowerCase().trim();
    result = result.filter(device => 
      (device.device_name && device.device_name.toLowerCase().includes(keyword)) ||
      (device.model && device.model.toLowerCase().includes(keyword)) ||
      (device.specification && device.specification.toLowerCase().includes(keyword)) ||
      (device.description && device.description.toLowerCase().includes(keyword))
    );
  }

  // 状态筛选
  if (searchParams.value.status) {
    result = result.filter(device => {
      const deviceStatus = getDeviceStatus(device);
      return deviceStatus === searchParams.value.status;
    });
  }

  // 分类筛选
  if (searchParams.value.categoryName) {
    result = result.filter(device => device.category_name === searchParams.value.categoryName);
  }

  console.log('搜索参数:', searchParams.value);
  console.log('过滤前:', devices.value.length, '过滤后:', result.length);

  return result;
});

// 分页设备
const paginatedDevices = computed(() => {
  const start = (searchParams.value.page - 1) * searchParams.value.size;
  const end = start + searchParams.value.size;
  return filteredDevices.value.slice(start, end);
});

const loadDevices = async () => {
  loading.value = true;
  try {
    let response;
    
    if (userStore.isAdmin()) {
      console.log('管理员调用 getAllForAdmin');
      response = await deviceAPI.getAllForAdmin();
    } else {
      console.log('学生调用 getAllForUser');
      response = await deviceAPI.getAllForUser();
    }
    
    devices.value = response.data || [];
    
    console.log('=== 设备数据调试 ===');
    console.log('用户角色:', userStore.user?.role);
    console.log('是否为管理员:', userStore.isAdmin());
    console.log('API类型:', userStore.isAdmin() ? '管理员API' : '学生API');
    console.log('设备总数:', devices.value.length);
    
    if (devices.value.length > 0) {
      console.log('API返回的第一个设备:', devices.value[0]);
      console.log('所有字段:', Object.keys(devices.value[0]));
      
      // 检查设备ID字段
      const hasDeviceId = devices.value.some(device => device.device_id || device.id);
      console.log('是否有设备ID字段:', hasDeviceId);
    }
    
  } catch (error) {
    ElMessage.error('加载设备列表失败');
    console.error('加载设备失败:', error);
  } finally {
    loading.value = false;
  }
};

const loadCategories = async () => {
  try {
    const response = await categoryAPI.getAllForUser();
    console.log('分类API响应:', response);
    
    if (response.data && response.data.length > 0) {
      categories.value = response.data;
      console.log('分类数据加载成功:', categories.value.length);
    } else {
      console.log('分类API返回空数据，将从设备数据中提取分类');
      // 将在 loadDevices 中处理
    }
  } catch (error) {
    console.error('加载分类失败:', error);
    // 不显示错误，将在 loadDevices 中从设备数据提取分类
  }
};

const handleSearch = () => {
  searchParams.value.page = 1;
};

const handleSizeChange = (size: number) => {
  searchParams.value.size = size;
};

const handleCurrentChange = (page: number) => {
  searchParams.value.page = page;
};

const handleView = (device: any) => {
  console.log('查看设备:', {
    用户角色: userStore.user?.role,
    是否为管理员: userStore.isAdmin(),
    设备名称: device.device_name,
    设备ID: getDeviceId(device)
  });
  
  const identifier = getDeviceIdentifier(device);
  
  if (!identifier) {
    ElMessage.error('无法获取设备标识');
    return;
  }

  if (userStore.isAdmin()) {
    router.push(`/dashboard/devices/detail/${identifier}`);
  } else {
    selectedDevice.value = device;
    showDeviceDetail.value = true;
  }
};

const handleEdit = (device: any) => {
  if (!userStore.isAdmin()) {
    ElMessage.warning('您没有权限执行此操作');
    return;
  }
  
  const deviceId = getDeviceId(device);
  console.log('编辑设备:', {
    名称: device.device_name,
    ID: deviceId,
    完整数据: device
  });

  if (!deviceId) {
    ElMessage.error('管理员设备缺少ID，无法编辑。请检查API数据。');
    return;
  }
  
  router.push(`/dashboard/devices/edit/${deviceId}`);
};

const handleDelete = async (device: any) => {
  if (!userStore.isAdmin()) {
    ElMessage.warning('您没有权限执行此操作');
    return;
  }

  const deviceId = getDeviceId(device);
  console.log('删除设备:', {
    名称: device.device_name,
    ID: deviceId
  });

  if (!deviceId) {
    ElMessage.error('管理员设备缺少ID，无法删除。请检查API数据。');
    return;
  }

  try {
    await ElMessageBox.confirm(
      `确定要删除设备"${device.device_name}"吗？此操作不可恢复！`, 
      '警告', 
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning',
        confirmButtonClass: 'el-button--danger'
      }
    );

    console.log('调用删除API，设备ID:', deviceId);
    await deviceAPI.delete(deviceId.toString());
    ElMessage.success('删除成功');
    loadDevices();
    
  } catch (error: any) {
    if (error !== 'cancel') {
      console.error('删除失败:', error);
      ElMessage.error('删除失败: ' + (error.message || '未知错误'));
    }
  }
};

onMounted(() => {
  loadDevices();
  loadCategories();
});
</script>

<style scoped>
.device-list-container {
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
  flex-wrap: wrap;
}

.pagination-container {
  display: flex;
  justify-content: flex-end;
  margin-top: 20px;
}

.device-id {
  color: #409eff;
  font-weight: bold;
}

.no-id {
  color: #f56c6c;
  font-style: italic;
}
</style>