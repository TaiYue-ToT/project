<template>
  <div class="category-management-container">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>分类管理</span>
          <el-button type="primary" @click="handleCreate">
            <el-icon><Plus /></el-icon>
            添加分类
          </el-button>
        </div>
      </template>

      <el-table :data="categories" v-loading="loading">
        <el-table-column prop="category_id" label="分类ID" width="100" />
        <el-table-column prop="category_name" label="分类名称" width="200" />
        <el-table-column prop="description" label="分类描述" show-overflow-tooltip />
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="{ row, $index }">
            <el-button size="small" @click="handleEditWithIndex(row, $index)">
              编辑
            </el-button>
            <el-button 
              size="small" 
              type="danger"
              @click="handleDelete(row.category_id, row.category_name)"
            >
              删除
            </el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <!-- 添加/编辑分类对话框 -->
    <el-dialog
      v-model="showCreateDialog"
      :title="isEditing ? '编辑分类' : '添加分类'"
      width="500px"
    >
      <el-form
        ref="categoryFormRef"
        :model="categoryForm"
        :rules="categoryRules"
        label-width="80px"
      >
        <el-form-item label="分类名称" prop="category_name">
          <el-input 
            v-model="categoryForm.category_name" 
            placeholder="请输入分类名称"
          />
        </el-form-item>
        <el-form-item label="分类描述" prop="description">
          <el-input
            v-model="categoryForm.description"
            type="textarea"
            :rows="3"
            placeholder="请输入分类描述"
          />
        </el-form-item>
      </el-form>

      <template #footer>
        <el-button @click="showCreateDialog = false">取消</el-button>
        <el-button 
          type="primary" 
          @click="handleCategorySubmit"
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
import { categoryAPI } from '@/api/category';

const editingCategoryId = ref<number | null>(null);
const loading = ref(false);
const submitting = ref(false);
const showCreateDialog = ref(false);
const isEditing = ref(false);
const categoryFormRef = ref<FormInstance>();

const categories = ref<any[]>([]);

const categoryForm = reactive({
  category_name: '',
  description: ''
});

const categoryRules: FormRules = {
  category_name: [
    { required: true, message: '请输入分类名称', trigger: 'blur' },
    { min: 2, max: 50, message: '分类名称长度在 2 到 50 个字符', trigger: 'blur' }
  ]
};

// 加载分类数据
const loadCategories = async () => {
  loading.value = true;
  try {
    console.log('=== 开始加载分类数据 ===');
    const response = await categoryAPI.getAllForAdmin();
    console.log('API响应:', response);
    console.log('分类数据:', response.data);
    
    // 检查每个分类的数据结构
    if (response.data && Array.isArray(response.data)) {
      response.data.forEach((category, index) => {
        console.log(`分类${index}:`, category);
        console.log(`  ID: ${category.category_id}, 名称: ${category.category_name}`);
        console.log(`  完整字段:`, Object.keys(category));
      });
    }
    
    categories.value = response.data || [];
    console.log('=== 分类数据加载完成 ===');
  } catch (error: any) {
    console.error('加载分类列表失败:', error);
    ElMessage.error('加载分类列表失败: ' + error.message);
  } finally {
    loading.value = false;
  }
};

// 创建分类
const handleCreate = () => {
  console.log('=== 创建分类 ===');
  resetCategoryForm();
  showCreateDialog.value = true;
};

// 带索引的编辑方法
const handleEditWithIndex = (row: any, index: number) => {
  console.log(`=== 编辑第${index}行 ===`);
  console.log('行数据:', row);
  console.log('行索引:', index);
  handleEdit(row);
};

// 编辑分类
const handleEdit = (category: any) => {
  console.log('=== 开始编辑分类 ===');
  console.log('接收到的分类数据:', category);
  console.log('分类ID:', category.category_id);
  console.log('分类名称:', category.category_name);
  console.log('所有字段:', Object.keys(category));
  
  // 检查分类ID是否存在
  if (!category.category_id) {
    console.error('错误：分类数据缺少category_id字段');
    ElMessage.error('无效的分类数据：缺少分类ID');
    return;
  }
  
  isEditing.value = true;
  editingCategoryId.value = category.category_id;
  
  // 填充表单数据
  categoryForm.category_name = category.category_name || '';
  categoryForm.description = category.description || '';
  
  showCreateDialog.value = true;
  
  console.log('=== 编辑设置完成 ===');
  console.log('编辑模式:', isEditing.value);
  console.log('编辑分类ID:', editingCategoryId.value);
  console.log('表单数据:', categoryForm);
};

// 删除分类
const handleDelete = async (id: number, name: string) => {
  try {
    await ElMessageBox.confirm(
      `确定要删除分类"${name}"吗？此操作不可恢复。`,
      '警告',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }
    );

    await categoryAPI.deleteById(id);
    ElMessage.success('删除成功');
    loadCategories();
  } catch (error) {
    // 用户取消或删除失败
  }
};

// 提交分类
const handleCategorySubmit = async () => {
  if (!categoryFormRef.value) return;

  try {
    await categoryFormRef.value.validate();
    submitting.value = true;

    console.log('=== 开始提交分类 ===');
    console.log('是否编辑模式:', isEditing.value);
    console.log('编辑分类ID:', editingCategoryId.value);
    console.log('表单数据:', categoryForm);
    console.log('当前所有分类:', categories.value);

    if (isEditing.value) {
      // 更新分类
      console.log('=== 执行更新操作 ===');
      
      if (!editingCategoryId.value) {
        console.error('错误：编辑模式下分类ID为空');
        console.log('尝试通过名称查找ID...');
        
        // 备用方案：通过名称查找ID
        const foundCategory = categories.value.find(
          c => c.category_name === categoryForm.category_name
        );
        console.log('通过名称找到的分类:', foundCategory);
        
        if (foundCategory && foundCategory.category_id) {
          editingCategoryId.value = foundCategory.category_id;
          console.log('使用备用ID:', editingCategoryId.value);
        } else {
          ElMessage.error('无法获取分类ID，请重新选择要编辑的分类');
          return;
        }
      }
      
      console.log('最终使用的分类ID:', editingCategoryId.value);
      console.log('开始调用更新API...');
      
      await categoryAPI.updateWithDescription(
        editingCategoryId.value,
        categoryForm.category_name,
        categoryForm.description
      );
      ElMessage.success('更新成功');
      console.log('=== 更新成功 ===');
    } else {
      // 创建分类
      console.log('=== 执行创建操作 ===');
      await categoryAPI.create(categoryForm);
      ElMessage.success('创建成功');
      console.log('=== 创建成功 ===');
    }

    showCreateDialog.value = false;
    resetCategoryForm();
    loadCategories();
  } catch (error: any) {
    console.error('操作失败:', error);
    console.error('错误详情:', error.response || error);
    ElMessage.error('操作失败: ' + (error.message || '未知错误'));
  } finally {
    submitting.value = false;
  }
};

// 重置表单
const resetCategoryForm = () => {
  console.log('=== 重置表单 ===');
  categoryForm.category_name = '';
  categoryForm.description = '';
  isEditing.value = false;
  editingCategoryId.value = null;
  console.log('重置后状态 - 编辑模式:', isEditing.value, '编辑ID:', editingCategoryId.value);
};

onMounted(() => {
  console.log('=== 组件挂载 ===');
  loadCategories();
});
</script>

<style scoped>
.category-management-container {
  padding: 0;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
</style>