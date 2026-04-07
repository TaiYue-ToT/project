<template>
  <div class="borrow-apply-container">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>设备借用申请</span>
        </div>
      </template>

      <el-form
        ref="formRef"
        :model="form"
        :rules="rules"
        label-width="120px"
        style="max-width: 600px;"
      >
        <el-form-item label="选择设备" prop="deviceId">
          <el-select 
            v-model="form.deviceId" 
            placeholder="请选择要借用的设备"
            style="width: 100%;"
            filterable
            @change="handleDeviceChange"
            :loading="devicesLoading"
          >
            <el-option
              v-for="device in availableDevices"
              :key="getDeviceKey(device)"
              :label="getDeviceLabel(device)"
              :value="getDeviceValue(device)"
            />
          </el-select>
          <div v-if="availableDevices.length === 0 && !devicesLoading" class="no-data-hint">
            <el-alert
              title="暂无可用设备"
              description="当前没有在库的设备可供借用，请稍后再试或联系管理员。"
              type="warning"
              show-icon
              :closable="false"
            />
          </div>
        </el-form-item>

        <el-form-item label="设备信息" v-if="selectedDevice">
          <div class="device-info">
            <p><strong>设备名称：</strong>{{ selectedDevice.device_name }}</p>
            <p><strong>型号：</strong>{{ selectedDevice.model || '-' }}</p>
            <p><strong>规格：</strong>{{ selectedDevice.specification || '-' }}</p>
            <p><strong>位置：</strong>{{ selectedDevice.location || '-' }}</p>
            <p><strong>分类：</strong>{{ selectedDevice.category_name || '-' }}</p>
            <p><strong>制造商：</strong>{{ selectedDevice.manufacturer_name || '-' }}</p>
            <p><strong>设备ID：</strong>{{ getDeviceId(selectedDevice) || '无ID' }}</p>
            <p><strong>状态：</strong>{{ selectedDevice.status || '-' }}</p>
          </div>
        </el-form-item>

        <el-form-item label="预计归还日期" prop="expectedReturn">
          <el-date-picker
            v-model="form.expectedReturn"
            type="date"
            placeholder="选择预计归还日期"
            style="width: 100%;"
            :disabled-date="disabledDate"
            value-format="YYYY-MM-DD"
          />
        </el-form-item>

        <el-form-item label="借用目的" prop="purpose">
          <el-input
            v-model="form.purpose"
            type="textarea"
            :rows="4"
            placeholder="请详细说明借用目的和使用计划"
            maxlength="200"
            show-word-limit
          />
        </el-form-item>

        <el-form-item>
          <el-button type="primary" @click="handleSubmit" :loading="loading" :disabled="availableDevices.length === 0 || !hasValidDeviceId">
            {{ loading ? '提交中...' : '提交申请' }}
          </el-button>
          <el-button @click="router.back()">取消</el-button>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted, computed } from 'vue';
import { useRouter } from 'vue-router';
import { ElMessage, type FormInstance, type FormRules } from 'element-plus';
import { deviceAPI } from '@/api/device';
import { borrowAPI } from '@/api/borrow';
import { useUserStore } from '@/stores/user';

const router = useRouter();
const userStore = useUserStore();
const formRef = ref<FormInstance>();

// 设备接口定义
interface Device {
  device_id?: string;
  id?: string;
  device_name: string;
  model?: string;
  specification?: string;
  location?: string;
  status?: string;
  category_name?: string;
  manufacturer_name?: string;
  deviceId?: string;
  deviceName?: string;
  [key: string]: any;
}

const loading = ref(false);
const devicesLoading = ref(false);
const availableDevices = ref<Device[]>([]);
const selectedDevice = ref<Device | null>(null);

const form = reactive({
  deviceId: '',
  userId: userStore.user?.userId || 0,
  expectedReturn: '',
  purpose: '',
});

const rules: FormRules = {
  deviceId: [
    { required: true, message: '请选择要借用的设备', trigger: 'change' }
  ],
  expectedReturn: [
    { required: true, message: '请选择预计归还日期', trigger: 'change' }
  ],
  purpose: [
    { required: true, message: '请输入借用目的', trigger: 'blur' },
    { min: 10, message: '借用目的至少10个字符', trigger: 'blur' }
  ]
};

// 计算是否有有效的设备ID
const hasValidDeviceId = computed(() => {
  return availableDevices.value.some(device => getDeviceId(device));
});

const disabledDate = (time: Date) => {
  return time.getTime() < Date.now() - 8.64e7; // 禁用今天之前的日期
};

const getDeviceId = (device: Device): string | null => {
  // 设备ID是字符串编码，直接返回
  const possibleIds = [
    device.device_id,  // 主要字段
    device.id,         // 备用字段
    device.deviceId    // 备用字段
  ];
  
  const validId = possibleIds.find(id => id && id.toString().trim() !== '');
  
  if (validId) {
    console.log('找到设备ID:', validId, '类型:', typeof validId);
    return validId.toString();
  }
  
  console.log('未找到设备ID，设备数据:', device);
  return null;
};

// 获取设备唯一标识（用于选项key）
const getDeviceKey = (device: Device) => {
  const id = getDeviceId(device);
  return id || device.device_name;
};

// 获取设备显示标签
const getDeviceLabel = (device: Device) => {
  const name = device.device_name || '未知设备';
  const model = device.model ? `(${device.model})` : '';
  const location = device.location ? `- ${device.location}` : '';
  const id = getDeviceId(device);
  const idText = id ? `[ID:${id}]` : '[无ID-无法借用]';
  
  return `${name} ${model} ${location} ${idText}`.trim();
};

// 获取设备值（用于选项value）
const getDeviceValue = (device: Device) => {
  const id = getDeviceId(device);
  return id || device.device_name;
};

const loadAvailableDevices = async () => {
  devicesLoading.value = true;
  try {
    console.log('开始加载可用设备...');
    console.log('用户角色:', userStore.user?.role);
    console.log('是否为管理员:', userStore.isAdmin());
    
    let response;
    if (userStore.isAdmin()) {
      response = await deviceAPI.getAllForAdmin();
      console.log('使用管理员API');
    } else {
      response = await deviceAPI.getAllForUser();
      console.log('使用用户API');
    }
    
    console.log('设备API响应:', response);
    
    if (response.data && response.data.length > 0) {
      // 筛选在库的设备
      const available = response.data.filter((device: any) => {
        const isAvailable = device.status === '在库' || device.status === 'IN_STOCK';
        const deviceId = getDeviceId(device);
        console.log(`设备 ${device.device_name} 状态: ${device.status}, 可用: ${isAvailable}, 设备ID: ${deviceId}`);
        return isAvailable;
      });
      
      availableDevices.value = available;
      console.log('可用设备列表:', availableDevices.value);
      
      // 检查设备ID情况
      const devicesWithId = availableDevices.value.filter(device => getDeviceId(device));
      console.log(`有ID的设备数量: ${devicesWithId.length}/${availableDevices.value.length}`);
      
      if (available.length === 0) {
        ElMessage.warning('当前没有在库的可用设备');
      } else if (devicesWithId.length === 0) {
        console.error('所有设备都缺少ID，无法借用');
        availableDevices.value.forEach((device, index) => {
          console.log(`设备${index + 1}:`, device);
          console.log(`设备${index + 1}的所有字段:`, Object.keys(device));
        });
        ElMessage.warning('设备数据缺少ID，可能无法正常借用。请联系管理员检查设备数据。');
      } else {
        ElMessage.success(`找到 ${devicesWithId.length} 个可借用设备`);
      }
    } else {
      availableDevices.value = [];
      ElMessage.warning('暂无设备数据');
    }
  } catch (error: any) {
    console.error('加载可用设备失败:', error);
    ElMessage.error('加载设备列表失败: ' + (error.message || '未知错误'));
    availableDevices.value = [];
  } finally {
    devicesLoading.value = false;
  }
};

const handleDeviceChange = (deviceValue: string) => {
  console.log('选择的设备值:', deviceValue);
  
  if (!deviceValue) {
    selectedDevice.value = null;
    return;
  }
  
  // 根据选择的值查找设备
  selectedDevice.value = availableDevices.value.find(device => 
    getDeviceValue(device) === deviceValue
  );
  
  console.log('选中的设备详情:', selectedDevice.value);
  if (selectedDevice.value) {
    const deviceId = getDeviceId(selectedDevice.value);
    console.log('设备ID:', deviceId);
    if (!deviceId) {
      ElMessage.warning('该设备缺少ID，可能无法正常借用');
    }
  }
};

const handleSubmit = async () => {
  if (!formRef.value) return;

  try {
    await formRef.value.validate();
    
    if (!selectedDevice.value) {
      ElMessage.error('请选择有效的设备');
      return;
    }

    loading.value = true;

    // 获取设备ID
    const deviceId = getDeviceId(selectedDevice.value);
    
    if (!deviceId) {
      ElMessage.error('该设备缺少ID，无法借用。请联系管理员检查设备数据。');
      return;
    }

    const submitData = {
      deviceId: deviceId, 
      deviceName: selectedDevice.value.device_name,
      userId: userStore.user?.userId || 0,
      userName: userStore.user?.realName || '未知用户',
      expectedReturn: form.expectedReturn,
      purpose: form.purpose,
      borrowTime: new Date().toISOString().split('T')[0],
      borrowStatus: 'BORROWING'
    };

    console.log('提交借用申请数据:', submitData);

    // 调用借用API
    const response = await borrowAPI.createRecord(submitData);
    
    if (response.success) {
      ElMessage.success('借用申请提交成功，等待审批');
      
      // 重置表单
      formRef.value.resetFields();
      selectedDevice.value = null;
      
      // 跳转到借用记录页面
      setTimeout(() => {
        router.push('/dashboard/borrow/records');
      }, 1000);
    } else {
      throw new Error(response.message || '提交失败');
    }
    
  } catch (error: any) {
    console.error('提交申请失败:', error);
    ElMessage.error('提交申请失败: ' + (error.message || '未知错误'));
  } finally {
    loading.value = false;
  }
};
onMounted(() => {
  console.log('借用申请页面加载，当前用户:', userStore.user);
  console.log('用户ID:', userStore.user?.userId);
  console.log('用户角色:', userStore.user?.role);
  console.log('是否为管理员:', userStore.isAdmin());
  
  loadAvailableDevices();
  
    setTimeout(() => {
    if (availableDevices.value.length > 0) {
      console.log('=== 设备数据调试信息 ===');
      const firstDevice = availableDevices.value[0];
      console.log('第一个设备的完整数据结构:', firstDevice);
      console.log('所有字段名称:', Object.keys(firstDevice));
      console.log('设备ID字段值:', firstDevice.device_id);
      console.log('id字段值:', firstDevice.id);
      console.log('deviceId字段值:', firstDevice.deviceId);
      
      const idFields = ['device_id', 'id', 'deviceId', 'deviceID', 'deviceId'];
      idFields.forEach(field => {
        if (firstDevice[field]) {
          console.log(`字段 "${field}" 的值:`, firstDevice[field]);
        }
      });
    }
  }, 1500);
});
</script>

<style scoped>
.borrow-apply-container {
  padding: 0;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.device-info {
  background: #f8f9fa;
  padding: 15px;
  border-radius: 4px;
  border-left: 4px solid #409eff;
}

.device-info p {
  margin: 5px 0;
  color: #606266;
}

.no-data-hint {
  margin-top: 10px;
}
</style>