<template>
  <div class="manufacturer-management-container">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>制造商管理</span>
          <el-button type="primary" @click="showCreateDialog = true">
            <el-icon><Plus /></el-icon>
            添加制造商
          </el-button>
        </div>
      </template>

      <el-table :data="manufacturers" v-loading="loading">
        <el-table-column prop="manufacturer_id" label="制造商ID" width="100" />
        <el-table-column prop="manufacturer_name" label="制造商名称" width="200" />
        <el-table-column prop="contact_person" label="联系人" width="120" />
        <el-table-column prop="contact_phone" label="联系电话" width="150" />
        <el-table-column prop="address" label="地址" show-overflow-tooltip />
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="{ row }">
            <el-button size="small" @click="handleEdit(row)">
              编辑
            </el-button>
            <el-button 
              size="small" 
              type="danger"
              @click="handleDelete(row.manufacturer_id, row.manufacturer_name)"
            >
              删除
            </el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <!-- 添加/编辑制造商对话框 -->
    <el-dialog
      v-model="showCreateDialog"
      :title="isEditing ? '编辑制造商' : '添加制造商'"
      width="500px"
    >
      <el-form
        ref="manufacturerFormRef"
        :model="manufacturerForm"
        :rules="manufacturerRules"
        label-width="100px"
      >
        <el-form-item label="制造商名称" prop="manufacturer_name">
          <el-input 
            v-model="manufacturerForm.manufacturer_name" 
            placeholder="请输入制造商名称"
          />
        </el-form-item>
        <el-form-item label="联系人" prop="contact_person">
          <el-input 
            v-model="manufacturerForm.contact_person" 
            placeholder="请输入联系人"
          />
        </el-form-item>
        <el-form-item label="联系电话" prop="contact_phone">
          <el-input 
            v-model="manufacturerForm.contact_phone" 
            placeholder="请输入联系电话"
          />
        </el-form-item>
        <el-form-item label="地址" prop="address">
          <el-input
            v-model="manufacturerForm.address"
            type="textarea"
            :rows="3"
            placeholder="请输入地址"
          />
        </el-form-item>
      </el-form>

      <template #footer>
        <el-button @click="showCreateDialog = false">取消</el-button>
        <el-button 
          type="primary" 
          @click="handleManufacturerSubmit"
          :loading="submitting"
        >
          {{ isEditing ? '更新' : '创建' }}
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue';
import { ElMessage, ElMessageBox, type FormInstance, type FormRules } from 'element-plus';
import { manufacturerAPI } from '@/api/manufacturer';

const loading = ref(false);
const submitting = ref(false);
const showCreateDialog = ref(false);
const isEditing = ref(false);
const manufacturerFormRef = ref<FormInstance>();
const editingManufacturerId = ref<number | null>(null);

const manufacturers = ref<any[]>([]);

const manufacturerForm = reactive({
  manufacturer_name: '',
  contact_person: '',
  contact_phone: '',
  address: ''
});

const manufacturerRules: FormRules = {
  manufacturer_name: [
    { required: true, message: '请输入制造商名称', trigger: 'blur' },
    { min: 2, max: 100, message: '制造商名称长度在 2 到 100 个字符', trigger: 'blur' }
  ],
  contact_person: [
    { required: true, message: '请输入联系人', trigger: 'blur' }
  ],
  contact_phone: [
    { required: true, message: '请输入联系电话', trigger: 'blur' },
    { pattern: /^1[3-9]\d{9}$|^[\d\s\-()+]+$/, message: '请输入正确的联系电话', trigger: 'blur' }
  ],
  address: [
    { required: true, message: '请输入地址', trigger: 'blur' }
  ]
};

const loadManufacturers = async () => {
  loading.value = true;
  try {
    const response = await manufacturerAPI.getAllForAdmin();
    manufacturers.value = response.data || [];
    console.log('制造商数据:', manufacturers.value);
  } catch (error: any) {
    console.error('加载制造商列表失败:', error);
    ElMessage.error('加载制造商列表失败: ' + error.message);
  } finally {
    loading.value = false;
  }
};

const handleEdit = (manufacturer: any) => {
  isEditing.value = true;
  editingManufacturerId.value = manufacturer.manufacturer_id;
  
  Object.assign(manufacturerForm, {
    manufacturer_name: manufacturer.manufacturer_name || '',
    contact_person: manufacturer.contact_person || '',
    contact_phone: manufacturer.contact_phone || '',
    address: manufacturer.address || ''
  });
  
  showCreateDialog.value = true;
  console.log('编辑制造商:', manufacturer);
};

const handleDelete = async (id: number, name: string) => {
  try {
    await ElMessageBox.confirm(
      `确定要删除制造商"${name}"吗？此操作不可恢复。`,
      '警告',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }
    );

    console.log('删除制造商，ID:', id);
    const response = await manufacturerAPI.delete(id);
    
    if (response.success) {
      ElMessage.success('删除成功');
      loadManufacturers();
    } else {
      throw new Error(response.message || '删除失败');
    }
  } catch (error: any) {
    if (error !== 'cancel') {
      console.error('删除制造商失败:', error);
      ElMessage.error('删除失败: ' + error.message);
    }
  }
};

const handleManufacturerSubmit = async () => {
  if (!manufacturerFormRef.value) return;

  try {
    await manufacturerFormRef.value.validate();
    submitting.value = true;

    if (isEditing.value) {
      if (!editingManufacturerId.value) {
        ElMessage.error('无法获取制造商ID');
        return;
      }

      console.log('更新制造商:', {
        id: editingManufacturerId.value,
        data: manufacturerForm
      });

      const response = await manufacturerAPI.update(
        editingManufacturerId.value,
        manufacturerForm.manufacturer_name,
        manufacturerForm.contact_person,
        manufacturerForm.contact_phone,
        manufacturerForm.address
      );

      if (response.success) {
        ElMessage.success('更新成功');
        showCreateDialog.value = false;
        resetManufacturerForm();
        loadManufacturers();
      } else {
        throw new Error(response.message || '更新失败');
      }
    } else {
      // 创建制造商
      console.log('创建制造商:', manufacturerForm);
      const response = await manufacturerAPI.create(manufacturerForm);
      
      if (response.success) {
        ElMessage.success('创建成功');
        showCreateDialog.value = false;
        resetManufacturerForm();
        loadManufacturers();
      } else {
        throw new Error(response.message || '创建失败');
      }
    }
  } catch (error: any) {
    console.error('操作失败:', error);
    ElMessage.error('操作失败: ' + error.message);
  } finally {
    submitting.value = false;
  }
};

const resetManufacturerForm = () => {
  manufacturerForm.manufacturer_name = '';
  manufacturerForm.contact_person = '';
  manufacturerForm.contact_phone = '';
  manufacturerForm.address = '';
  isEditing.value = false;
  editingManufacturerId.value = null;
};

onMounted(() => {
  loadManufacturers();
});
</script>

<style scoped>
.manufacturer-management-container {
  padding: 0;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
</style>