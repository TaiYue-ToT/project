<!-- @/views/dashboard/SystemConfig.vue -->
<template>
  <div class="system-config-container">
    <el-card>
      <template #header>
        <div class="card-header">
          <el-icon><Setting /></el-icon>
          <span>系统配置管理</span>
          <div class="header-actions">
            <el-button type="primary" @click="showCreateDialog = true">
              <el-icon><Plus /></el-icon>
              新增配置
            </el-button>
            <el-button type="warning" @click="initializeConfig">
              <el-icon><Refresh /></el-icon>
              初始化配置
            </el-button>
          </div>
        </div>
      </template>
      
      <!-- 配置分组筛选 -->
      <div class="config-filter">
        <el-select
          v-model="selectedGroup"
          placeholder="选择配置分组"
          clearable
          @change="loadConfigs"
          style="width: 200px;"
        >
          <el-option label="所有分组" value="" />
          <el-option label="系统维护" value="MAINTENANCE" />
          <el-option label="系统监控" value="MONITOR" />
          <el-option label="备份配置" value="BACKUP" />
          <el-option label="安全配置" value="SECURITY" />
          <el-option label="系统设置" value="SETTINGS" />
          <el-option label="通用配置" value="GENERAL" />
        </el-select>
        
        <el-input
          v-model="searchKeyword"
          placeholder="搜索配置键或描述"
          clearable
          style="width: 300px; margin-left: 10px;"
          @clear="loadConfigs"
          @keyup.enter="loadConfigs"
        >
          <template #append>
            <el-button @click="loadConfigs">
              <el-icon><Search /></el-icon>
            </el-button>
          </template>
        </el-input>
      </div>
      
      <!-- 配置列表 -->
      <el-table :data="filteredConfigs" v-loading="loading" style="width: 100%; margin-top: 20px;">
        <el-table-column prop="configKey" label="配置键" width="250" />
        <el-table-column prop="configValue" label="配置值" min-width="200">
          <template #default="{ row }">
            <span v-if="row.configType === 'BOOLEAN'">
              <el-tag :type="row.configValue === 'true' ? 'success' : 'info'">
                {{ row.configValue === 'true' ? '是' : '否' }}
              </el-tag>
            </span>
            <span v-else-if="row.configType === 'NUMBER'">
              {{ row.configValue }}
            </span>
            <span v-else>
              {{ row.configValue }}
            </span>
          </template>
        </el-table-column>
        <el-table-column prop="configType" label="类型" width="100">
          <template #default="{ row }">
            <el-tag size="small">{{ row.configType }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="configGroup" label="分组" width="120">
          <template #default="{ row }">
            <el-tag :type="getGroupTagType(row.configGroup)" size="small">
              {{ getGroupText(row.configGroup) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="description" label="描述" min-width="200" show-overflow-tooltip />
        <el-table-column label="可编辑" width="80">
          <template #default="{ row }">
            <el-tag :type="row.editable ? 'success' : 'danger'" size="small">
              {{ row.editable ? '是' : '否' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="150" fixed="right">
          <template #default="{ row }">
            <el-button 
              size="small" 
              @click="handleEdit(row)"
              :disabled="!row.editable"
            >
              编辑
            </el-button>
            <el-button 
              size="small" 
              type="danger"
              @click="handleDelete(row.configKey, row.description)"
              :disabled="!row.editable"
            >
              删除
            </el-button>
          </template>
        </el-table-column>
      </el-table>
      
      <!-- 分页 -->
      <div class="pagination-container">
        <el-pagination
          v-model:current-page="pagination.page"
          v-model:page-size="pagination.size"
          :total="configs.length"
          :page-sizes="[10, 20, 50, 100]"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
        />
      </div>
    </el-card>
    
    <!-- 创建/编辑配置对话框 -->
    <el-dialog
      v-model="showCreateDialog"
      :title="isEditing ? '编辑配置' : '新增配置'"
      width="600px"
    >
      <el-form
        ref="configFormRef"
        :model="configForm"
        :rules="configRules"
        label-width="100px"
      >
        <el-form-item label="配置键" prop="configKey">
          <el-input 
            v-model="configForm.configKey" 
            placeholder="请输入配置键，如：system.maintenance.autoBackup.enabled"
            :disabled="isEditing"
          />
        </el-form-item>
        <el-form-item label="配置值" prop="configValue">
          <el-input 
            v-model="configForm.configValue" 
            placeholder="请输入配置值"
            type="textarea"
            :rows="3"
          />
        </el-form-item>
        <el-form-item label="配置类型" prop="configType">
          <el-select v-model="configForm.configType" placeholder="请选择配置类型" style="width: 100%;">
            <el-option label="字符串" value="STRING" />
            <el-option label="数字" value="NUMBER" />
            <el-option label="布尔值" value="BOOLEAN" />
            <el-option label="JSON" value="JSON" />
          </el-select>
        </el-form-item>
        <el-form-item label="配置分组" prop="configGroup">
          <el-select v-model="configForm.configGroup" placeholder="请选择配置分组" style="width: 100%;">
            <el-option label="系统维护" value="MAINTENANCE" />
            <el-option label="系统监控" value="MONITOR" />
            <el-option label="备份配置" value="BACKUP" />
            <el-option label="安全配置" value="SECURITY" />
            <el-option label="系统设置" value="SETTINGS" />
            <el-option label="通用配置" value="GENERAL" />
          </el-select>
        </el-form-item>
        <el-form-item label="描述" prop="description">
          <el-input 
            v-model="configForm.description" 
            placeholder="请输入配置描述"
            type="textarea"
            :rows="2"
          />
        </el-form-item>
        <el-form-item label="可编辑" prop="editable">
          <el-switch v-model="configForm.editable" />
        </el-form-item>
      </el-form>
      
      <template #footer>
        <el-button @click="showCreateDialog = false">取消</el-button>
        <el-button 
          type="primary" 
          @click="handleConfigSubmit"
          :loading="submitting"
        >
          {{ isEditing ? '更新' : '创建' }}
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted, computed } from 'vue';
import { ElMessage, ElMessageBox, type FormInstance, type FormRules } from 'element-plus';
import { Plus, Refresh, Search } from '@element-plus/icons-vue';
import { systemConfigAPI, type SystemConfig, type SystemConfigDTO } from '@/api/systemConfig';

const loading = ref(false);
const submitting = ref(false);
const showCreateDialog = ref(false);
const isEditing = ref(false);
const configFormRef = ref<FormInstance>();
const editingConfigKey = ref<string>('');

const configs = ref<SystemConfig[]>([]);
const selectedGroup = ref('');
const searchKeyword = ref('');

const pagination = reactive({
  page: 1,
  size: 10
});

const configForm = reactive({
  configKey: '',
  configValue: '',
  configType: 'STRING',
  configGroup: 'GENERAL',
  description: '',
  editable: true
});

const configRules: FormRules = {
  configKey: [
    { required: true, message: '请输入配置键', trigger: 'blur' },
    { pattern: /^[a-zA-Z0-9._-]+$/, message: '配置键只能包含字母、数字、点、下划线和连字符', trigger: 'blur' }
  ],
  configValue: [
    { required: true, message: '请输入配置值', trigger: 'blur' }
  ],
  configType: [
    { required: true, message: '请选择配置类型', trigger: 'change' }
  ],
  configGroup: [
    { required: true, message: '请选择配置分组', trigger: 'change' }
  ]
};

const getGroupText = (group: string) => {
  const groupMap: Record<string, string> = {
    'MAINTENANCE': '系统维护',
    'MONITOR': '系统监控',
    'BACKUP': '备份配置',
    'SECURITY': '安全配置',
    'SETTINGS': '系统设置',
    'GENERAL': '通用配置'
  };
  return groupMap[group] || group;
};

const getGroupTagType = (group: string) => {
  const typeMap: Record<string, string> = {
    'MAINTENANCE': 'warning',
    'MONITOR': 'success',
    'BACKUP': 'info',
    'SECURITY': 'danger',
    'SETTINGS': '',
    'GENERAL': 'info'
  };
  return typeMap[group] || 'info';
};

const loadConfigs = async () => {
  loading.value = true;
  try {
    const response = await systemConfigAPI.getAllConfigs();
    if (response.success) {
      configs.value = response.data;
    }
  } catch (error: any) {
    ElMessage.error('加载配置失败: ' + error.message);
  } finally {
    loading.value = false;
  }
};

const filteredConfigs = computed(() => {
  let result = [...configs.value];

  if (selectedGroup.value) {
    result = result.filter(config => config.configGroup === selectedGroup.value);
  }

  if (searchKeyword.value) {
    const keyword = searchKeyword.value.toLowerCase().trim();
    result = result.filter(config => 
      config.configKey.toLowerCase().includes(keyword) ||
      (config.description && config.description.toLowerCase().includes(keyword))
    );
  }

  const start = (pagination.page - 1) * pagination.size;
  const end = start + pagination.size;
  return result.slice(start, end);
});

const handleSizeChange = (size: number) => {
  pagination.size = size;
};

const handleCurrentChange = (page: number) => {
  pagination.page = page;
};

const handleEdit = (config: SystemConfig) => {
  isEditing.value = true;
  editingConfigKey.value = config.configKey;
  
  configForm.configKey = config.configKey;
  configForm.configValue = config.configValue;
  configForm.configType = config.configType;
  configForm.configGroup = config.configGroup;
  configForm.description = config.description || '';
  configForm.editable = config.editable || true;
  
  showCreateDialog.value = true;
};

const handleDelete = async (configKey: string, description: string) => {
  try {
    await ElMessageBox.confirm(
      `确定要删除配置"${configKey}"吗？${description ? `\n描述：${description}` : ''}`,
      '警告',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }
    );

    const response = await systemConfigAPI.deleteConfig(configKey);
    if (response.success) {
      ElMessage.success('删除成功');
      loadConfigs();
    }
  } catch (error: any) {
    if (error !== 'cancel') {
      ElMessage.error('删除失败: ' + error.message);
    }
  }
};

const initializeConfig = async () => {
  try {
    await ElMessageBox.confirm(
      '确定要初始化系统配置吗？这会将所有配置恢复为默认值。',
      '初始化配置',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }
    );

    const response = await systemConfigAPI.initializeSystemConfig();
    if (response.success) {
      ElMessage.success('系统配置初始化完成');
      loadConfigs();
    }
  } catch (error: any) {
    if (error !== 'cancel') {
      ElMessage.error('初始化失败: ' + error.message);
    }
  }
};

const handleConfigSubmit = async () => {
  if (!configFormRef.value) return;

  try {
    await configFormRef.value.validate();
    submitting.value = true;

    const configDTO: SystemConfigDTO = {
      configKey: configForm.configKey,
      configValue: configForm.configValue,
      configType: configForm.configType,
      configGroup: configForm.configGroup,
      description: configForm.description,
      editable: configForm.editable
    };

    if (isEditing.value) {
      // 更新配置
      const response = await systemConfigAPI.updateConfig(editingConfigKey.value, configDTO);
      if (response.success) {
        ElMessage.success('更新成功');
        showCreateDialog.value = false;
        resetConfigForm();
        loadConfigs();
      }
    } else {
      // 创建配置
      const response = await systemConfigAPI.createConfig(configDTO);
      if (response.success) {
        ElMessage.success('创建成功');
        showCreateDialog.value = false;
        resetConfigForm();
        loadConfigs();
      }
    }
  } catch (error: any) {
    ElMessage.error('操作失败: ' + error.message);
  } finally {
    submitting.value = false;
  }
};

const resetConfigForm = () => {
  configForm.configKey = '';
  configForm.configValue = '';
  configForm.configType = 'STRING';
  configForm.configGroup = 'GENERAL';
  configForm.description = '';
  configForm.editable = true;
  isEditing.value = false;
  editingConfigKey.value = '';
};

onMounted(() => {
  loadConfigs();
});
</script>

<style scoped>
.system-config-container {
  padding: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-weight: bold;
}

.header-actions {
  display: flex;
  gap: 10px;
}

.config-filter {
  display: flex;
  gap: 10px;
  align-items: center;
  margin-bottom: 20px;
}

.pagination-container {
  display: flex;
  justify-content: flex-end;
  margin-top: 20px;
}

:deep(.el-table__row) {
  cursor: pointer;
}

:deep(.el-table__row:hover) {
  background-color: #f5f7fa;
}
</style>