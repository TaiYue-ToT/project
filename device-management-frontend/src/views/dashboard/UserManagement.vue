<template>
  <div class="user-management-container">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>用户管理</span>
          <div>
            <el-input
              v-model="searchParams.keyword"
              placeholder="搜索用户名、真实姓名、部门、手机号、邮箱"
              style="width: 300px; margin-right: 10px;"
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
            <el-button type="primary" @click="showCreateDialog = true">
              <el-icon><Plus /></el-icon>
              添加用户
            </el-button>
          </div>
        </div>
      </template>

      <el-table :data="paginatedUsers" v-loading="loading">
        <el-table-column prop="userId" label="用户ID" width="80" />
        <el-table-column prop="username" label="用户名" width="150" />
        <el-table-column prop="realName" label="真实姓名" width="120" />
        <el-table-column prop="role" label="角色" width="100">
          <template #default="{ row }">
            <el-tag :type="getRoleTagType(row.role)">
              {{ getRoleText(row.role) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="department" label="部门" width="150" />
        <el-table-column prop="phone" label="手机号" width="150" />
        <el-table-column prop="email" label="邮箱" min-width="180" />
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="{ row }">
            <el-button size="small" @click="handleEdit(row)">
              编辑
            </el-button>
            <el-button 
              size="small" 
              type="danger"
              @click="handleDelete(row.userId, row.realName)"
              :disabled="row.userId === userStore.user?.userId"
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
          :total="filteredUsers.length"
          :page-sizes="[10, 20, 50, 100]"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
        />
      </div>
    </el-card>

    <!-- 添加/编辑用户对话框 -->
    <el-dialog
      v-model="showCreateDialog"
      :title="isEditing ? '编辑用户' : '添加用户'"
      width="500px"
    >
      <el-form
        ref="userFormRef"
        :model="userForm"
        :rules="userRules"
        label-width="80px"
      >
        <el-form-item label="用户名" prop="username">
          <el-input 
            v-model="userForm.username" 
            placeholder="请输入用户名"
            :disabled="isEditing"
          />
        </el-form-item>
        <el-form-item label="密码" prop="password" v-if="!isEditing">
          <el-input 
            v-model="userForm.password" 
            type="password"
            placeholder="请输入密码"
            show-password
          />
        </el-form-item>
        <el-form-item label="真实姓名" prop="realName">
          <el-input 
            v-model="userForm.realName" 
            placeholder="请输入真实姓名"
          />
        </el-form-item>
        <el-form-item label="角色" prop="role">
          <el-select v-model="userForm.role" placeholder="请选择角色" style="width: 100%;">
            <el-option label="学生" value="STUDENT" />
            <el-option label="教师" value="TEACHER" />
            <el-option label="管理员" value="ADMIN" />
          </el-select>
        </el-form-item>
        <el-form-item label="部门" prop="department">
          <el-input 
            v-model="userForm.department" 
            placeholder="请输入部门"
          />
        </el-form-item>
        <el-form-item label="手机号" prop="phone">
          <el-input 
            v-model="userForm.phone" 
            placeholder="请输入手机号"
          />
        </el-form-item>
        <el-form-item label="邮箱" prop="email">
          <el-input 
            v-model="userForm.email" 
            placeholder="请输入邮箱"
          />
        </el-form-item>
      </el-form>

      <template #footer>
        <el-button @click="showCreateDialog = false">取消</el-button>
        <el-button 
          type="primary" 
          @click="handleUserSubmit"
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
import { userAPI } from '@/api/user';
import { useUserStore } from '@/stores/user';

const userStore = useUserStore();

const loading = ref(false);
const submitting = ref(false);
const showCreateDialog = ref(false);
const isEditing = ref(false);
const userFormRef = ref<FormInstance>();
const editingUserId = ref<number | null>(null);

const users = ref<any[]>([]);

const searchParams = reactive({
  keyword: '',
  page: 1,
  size: 10
});

const userForm = reactive({
  username: '',
  password: '',
  realName: '',
  role: 'STUDENT',
  department: '',
  phone: '',
  email: ''
});

const userRules: FormRules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    { min: 3, max: 20, message: '用户名长度在 3 到 20 个字符', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, max: 20, message: '密码长度在 6 到 20 个字符', trigger: 'blur' }
  ],
  realName: [
    { required: true, message: '请输入真实姓名', trigger: 'blur' }
  ],
  role: [
    { required: true, message: '请选择角色', trigger: 'change' }
  ],
  department: [
    { required: true, message: '请输入部门', trigger: 'blur' }
  ],
  phone: [
    { required: true, message: '请输入手机号', trigger: 'blur' },
    { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号', trigger: 'blur' }
  ],
  email: [
    { required: true, message: '请输入邮箱', trigger: 'blur' },
    { type: 'email', message: '请输入正确的邮箱地址', trigger: 'blur' }
  ]
};

// 角色显示文本
const getRoleText = (role: string) => {
  const roleMap: any = {
    'STUDENT': '学生',
    'TEACHER': '教师',
    'ADMIN': '管理员'
  };
  return roleMap[role] || role;
};

const getRoleTagType = (role: string) => {
  const map: any = {
    STUDENT: '',
    TEACHER: 'warning',
    ADMIN: 'danger'
  };
  return map[role] || 'info';
};

const getRoleChineseText = (role: string) => {
  const roleMap: any = {
    'STUDENT': '学生',
    'TEACHER': '教师', 
    'ADMIN': '管理员'
  };
  return roleMap[role] || role;
};

// 过滤用户
const filteredUsers = computed(() => {
  if (!users.value.length) return [];
  
  let result = [...users.value];

  if (searchParams.keyword) {
    const keyword = searchParams.keyword.toLowerCase().trim();
    result = result.filter(user => 
      (user.username && user.username.toLowerCase().includes(keyword)) ||
      (user.realName && user.realName.toLowerCase().includes(keyword)) ||
      (user.department && user.department.toLowerCase().includes(keyword)) ||
      (user.phone && user.phone.includes(keyword)) ||
      (user.email && user.email.toLowerCase().includes(keyword))
    );
  }

  console.log('搜索条件:', searchParams.keyword);
  console.log('搜索前用户数:', users.value.length);
  console.log('搜索后用户数:', result.length);

  return result;
});

// 分页用户
const paginatedUsers = computed(() => {
  const start = (searchParams.page - 1) * searchParams.size;
  const end = start + searchParams.size;
  return filteredUsers.value.slice(start, end);
});

const loadUsers = async () => {
  loading.value = true;
  try {
    const response = await userAPI.getAllUsers();
    console.log('用户数据响应:', response);
    
    if (response.data) {
      users.value = response.data;
      console.log('用户列表:', users.value);
    } else {
      users.value = [];
    }
  } catch (error: any) {
    console.error('加载用户列表失败:', error);
    ElMessage.error('加载用户列表失败: ' + error.message);
  } finally {
    loading.value = false;
  }
};

const handleSearch = () => {
  searchParams.page = 1;
};

const handleSizeChange = (size: number) => {
  searchParams.size = size;
};

const handleCurrentChange = (page: number) => {
  searchParams.page = page;
};

const handleEdit = (user: any) => {
  isEditing.value = true;
  editingUserId.value = user.userId;
  
  Object.assign(userForm, {
    username: user.username || '',
    password: '', // 编辑时不显示密码
    realName: user.realName || '',
    role: user.role || 'STUDENT',
    department: user.department || '',
    phone: user.phone || '',
    email: user.email || ''
  });
  
  showCreateDialog.value = true;
  console.log('编辑用户:', user);
};

const handleDelete = async (userId: number, realName: string) => {
  if (!userId) {
    ElMessage.error('无法获取用户ID，无法删除');
    return;
  }

  try {
    await ElMessageBox.confirm(
      `确定要删除用户"${realName}"吗？此操作不可恢复。`,
      '警告',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }
    );

    console.log('删除用户，ID:', userId);
    
    const response = await userAPI.deleteUser(userId);
    
    if (response.success) {
      ElMessage.success('删除成功');
      loadUsers();
    } else {
      throw new Error(response.message || '删除失败');
    }
  } catch (error: any) {
    if (error !== 'cancel') {
      console.error('删除用户失败:', error);
      ElMessage.error('删除失败: ' + error.message);
    }
  }
};

const handleUserSubmit = async () => {
  if (!userFormRef.value) return;

  try {
    await userFormRef.value.validate();
    submitting.value = true;

    if (isEditing.value) {
      if (!editingUserId.value) {
        ElMessage.error('无法获取用户ID');
        return;
      }

      const updateData = { 
        ...userForm,
        role: getRoleChineseText(userForm.role) 
      };
      
      if (!updateData.password) {
        delete updateData.password;
      }

      console.log('更新用户:', {
        userId: editingUserId.value,
        data: updateData
      });

      const response = await userAPI.updateUser(editingUserId.value, updateData);
      
      if (response.success) {
        ElMessage.success('更新成功');
        showCreateDialog.value = false;
        resetUserForm();
        loadUsers();
      } else {
        throw new Error(response.message || '更新失败');
      }
    } else {
      const createData = {
        ...userForm,
        role: getRoleChineseText(userForm.role) 
      };
      
      console.log('创建用户:', createData);
      const response = await userAPI.register(createData);
      
      if (response.success) {
        ElMessage.success('创建成功');
        showCreateDialog.value = false;
        resetUserForm();
        loadUsers();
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

const resetUserForm = () => {
  userForm.username = '';
  userForm.password = '';
  userForm.realName = '';
  userForm.role = 'STUDENT';
  userForm.department = '';
  userForm.phone = '';
  userForm.email = '';
  isEditing.value = false;
  editingUserId.value = null;
};

onMounted(() => {
  loadUsers();
});
</script>

<style scoped>
.user-management-container {
  padding: 0;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.pagination-container {
  display: flex;
  justify-content: flex-end;
  margin-top: 20px;
}
</style>