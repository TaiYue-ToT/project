<template>
  <div class="device-form-container">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>{{ isEdit ? '编辑设备' : '添加设备' }}</span>
        </div>
      </template>

      <el-form
        ref="formRef"
        :model="form"
        :rules="rules"
        label-width="120px"
        style="max-width: 800px;"
      >
        <el-form-item label="设备ID" prop="device_id" v-if="!isEdit">
          <el-input 
            v-model="form.device_id" 
            placeholder="请输入设备ID（唯一标识）"
            :disabled="isEdit"
          />
          <div class="form-hint">设备ID必须是唯一的，创建后不可修改</div>
        </el-form-item>

        <el-form-item label="设备名称" prop="device_name">
          <el-input v-model="form.device_name" placeholder="请输入设备名称" />
        </el-form-item>

        <el-form-item label="设备分类" prop="category_id">
          <el-select 
            v-model="form.category_id" 
            placeholder="请选择分类"
            style="width: 100%;"
            clearable
          >
            <el-option
              v-for="category in categories"
              :key="category.category_id"
              :label="category.category_name"
              :value="category.category_id"
            />
          </el-select>
        </el-form-item>

        <el-form-item label="制造商" prop="manufacturer_id">
          <el-select 
            v-model="form.manufacturer_id" 
            placeholder="请选择制造商"
            style="width: 100%;"
            clearable
          >
            <el-option
              v-for="manufacturer in manufacturers"
              :key="manufacturer.manufacturer_id"
              :label="manufacturer.manufacturer_name"
              :value="manufacturer.manufacturer_id"
            />
          </el-select>
        </el-form-item>

        <el-form-item label="型号" prop="model">
          <el-input v-model="form.model" placeholder="请输入型号" />
        </el-form-item>

        <el-form-item label="规格" prop="specification">
          <el-input 
            v-model="form.specification" 
            type="textarea" 
            :rows="3"
            placeholder="请输入设备规格"
          />
        </el-form-item>

        <el-form-item label="状态" prop="status">
          <el-select v-model="form.status" placeholder="请选择状态" style="width: 100%;">
            <el-option label="在库" value="IN_STOCK" />
            <el-option label="借出" value="LENT_OUT" />
            <el-option label="维修中" value="UNDER_REPAIR" />
            <el-option label="报废" value="SCRAPPED" />
          </el-select>
        </el-form-item>

        <el-form-item label="位置" prop="location">
          <el-input v-model="form.location" placeholder="请输入设备位置" />
        </el-form-item>

        <el-form-item label="价格" prop="price">
          <el-input-number 
            v-model="form.price" 
            :min="0" 
            :precision="2"
            style="width: 100%;"
            placeholder="请输入价格"
          />
        </el-form-item>

        <el-form-item>
          <el-button type="primary" @click="handleSubmit" :loading="loading">
            {{ isEdit ? '更新' : '创建' }}
          </el-button>
          <el-button @click="handleCancel">取消</el-button>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted, computed } from 'vue';
import { useRouter, useRoute } from 'vue-router';
import { ElMessage, type FormInstance, type FormRules } from 'element-plus';
import { deviceAPI } from '@/api/device';
import { categoryAPI } from '@/api/category';
import { manufacturerAPI } from '@/api/manufacturer';

const router = useRouter();
const route = useRoute();
const formRef = ref<FormInstance>();

const loading = ref(false);
const categories = ref<any[]>([]);
const manufacturers = ref<any[]>([]);

const isEdit = computed(() => route.name === 'DeviceEdit');

const form = reactive({
  device_id: '', // 添加设备ID字段
  device_name: '',
  category_id: null as number | null,
  manufacturer_id: null as number | null,
  model: '',
  specification: '',
  status: 'IN_STOCK',
  location: '',
  price: 0 as number | null,
});

const rules: FormRules = {
  device_id: [
    { required: true, message: '请输入设备ID', trigger: 'blur' },
    { min: 1, max: 50, message: '设备ID长度在 1 到 50 个字符', trigger: 'blur' }
  ],
  device_name: [
    { required: true, message: '请输入设备名称', trigger: 'blur' }
  ],
  category_id: [
    { required: true, message: '请选择设备分类', trigger: 'change' }
  ],
  manufacturer_id: [
    { required: true, message: '请选择制造商', trigger: 'change' }
  ],
  status: [
    { required: true, message: '请选择状态', trigger: 'change' }
  ]
};

const loadData = async () => {
  try {
    console.log('加载分类和制造商数据...');
    const [categoriesRes, manufacturersRes] = await Promise.all([
      categoryAPI.getAllForAdmin(),
      manufacturerAPI.getAllForAdmin()
    ]);
    
    categories.value = categoriesRes.data || [];
    manufacturers.value = manufacturersRes.data || [];
    
    console.log('分类数据:', categories.value);
    console.log('制造商数据:', manufacturers.value);
    
  } catch (error) {
    console.error('加载数据失败:', error);
    ElMessage.error('加载分类或制造商数据失败');
  }
};

// 编辑时加载设备详情的逻辑
const loadDeviceDetail = async () => {
  if (!isEdit.value) return;

  const deviceIdentifier = route.params.id as string;
  console.log('编辑页面加载设备详情，标识:', deviceIdentifier);

  if (!deviceIdentifier) {
    ElMessage.error('设备标识无效');
    router.back();
    return;
  }

  loading.value = true;
  try {
    // 通过设备ID查找设备
    const response = await deviceAPI.getByIdForAdmin(deviceIdentifier);
    
    if (response.data) {
      // 填充表单数据
      Object.assign(form, {
        device_id: response.data.device_id || '', 
        device_name: response.data.device_name || '',
        category_id: response.data.category_id || null,
        manufacturer_id: response.data.manufacturer_id || null,
        model: response.data.model || '',
        specification: response.data.specification || '',
        status: response.data.status || 'IN_STOCK',
        location: response.data.location || '',
        price: response.data.price || 0
      });
      
      console.log('编辑模式填充表单数据:', form);
    } else {
      throw new Error('未找到设备');
    }
  } catch (error: any) {
    console.error('加载设备详情失败:', error);
    ElMessage.error(error.message || '加载设备详情失败');
    router.back();
  } finally {
    loading.value = false;
  }
};

const handleSubmit = async () => {
  if (!formRef.value) return;

  try {
    // 验证表单
    const isValid = await formRef.value.validate();
    if (!isValid) {
      ElMessage.warning('请完善表单信息');
      return;
    }

    loading.value = true;

    // 准备提交数据
    const submitData = { ...form };
    
    console.log('提交的设备数据:', submitData);

    if (isEdit.value) {
      const deviceId = route.params.id as string;
      
      if (!deviceId) {
        ElMessage.error('无法获取设备ID');
        return;
      }

      console.log('更新设备:', {
        deviceId: deviceId,
        data: submitData
      });

      const response = await deviceAPI.update(deviceId, submitData);
      
      if (response.success) {
        ElMessage.success('设备更新成功');
        router.push('/dashboard/devices');
      } else {
        throw new Error(response.message || '更新失败');
      }
    } else {
      // 创建模式
      console.log('创建设备:', submitData);
      const response = await deviceAPI.create(submitData);
      
      console.log('创建设备API响应:', response);
      
      if (response.success) {
        ElMessage.success('设备创建成功');
        // 重置表单
        formRef.value.resetFields();
        // 跳转到设备列表
        router.push('/dashboard/devices');
      } else {
        throw new Error(response.message || '创建失败');
      }
    }
  } catch (error: any) {
    console.error('提交失败:', error);
    ElMessage.error(error.message || '操作失败');
  } finally {
    loading.value = false;
  }
};

const handleCancel = () => {
  router.back();
};

onMounted(() => {
  console.log('设备表单页面挂载，模式:', isEdit.value ? '编辑' : '添加');
  loadData();
  if (isEdit.value) {
    loadDeviceDetail();
  }
});
</script>

<style scoped>
.device-form-container {
  padding: 0;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.form-hint {
  font-size: 12px;
  color: #909399;
  margin-top: 5px;
  line-height: 1.4;
}
</style>