<template>
  <el-form
    :model="form"
    :rules="rules"
    ref="formRef"
    label-width="80px"
    @submit.prevent="handleSubmit"
  >
    <el-form-item label="用户名" prop="username">
      <el-input
        v-model="form.username"
        placeholder="请输入用户名"
        @blur="checkUsername"
      />
    </el-form-item>

    <el-form-item label="密码" prop="password">
      <el-input
        v-model="form.password"
        type="password"
        placeholder="请输入密码"
        show-password
      />
    </el-form-item>

    <el-form-item label="确认密码" prop="confirmPassword">
      <el-input
        v-model="form.confirmPassword"
        type="password"
        placeholder="请再次输入密码"
        show-password
      />
    </el-form-item>

    <el-form-item label="真实姓名" prop="realName">
      <el-input v-model="form.realName" placeholder="请输入真实姓名" />
    </el-form-item>

   <el-form-item label="角色" prop="role">
      <el-select v-model="form.role" placeholder="请选择角色" style="width: 100%">
        <el-option label="学生" value="学生" />
        <el-option label="教师" value="教师" />
        <!--<el-option label="管理员" value="管理员" />-->
      </el-select>
	 <div class="role-hint">
        <el-icon><InfoFilled /></el-icon>
        <span>注：管理员账户需由现有管理员创建</span>
      </div>
    </el-form-item>

    <el-form-item label="部门" prop="department">
      <el-input v-model="form.department" placeholder="请输入部门" />
    </el-form-item>

    <el-form-item label="手机号" prop="phone">
      <el-input v-model="form.phone" placeholder="请输入手机号" />
    </el-form-item>

    <el-form-item label="邮箱" prop="email">
      <el-input v-model="form.email" placeholder="请输入邮箱" />
    </el-form-item>

    <el-form-item>
      <div class="form-actions">
        <el-button @click="handleCancel">取消</el-button>
        <el-button type="primary" :loading="loading" @click="handleSubmit">
          {{ loading ? '注册中...' : '注册' }}
        </el-button>
      </div>
    </el-form-item>
  </el-form>
</template>

<script setup lang="ts">
import { ref, reactive } from 'vue';
import { ElMessage, type FormInstance, type FormRules } from 'element-plus';
import { userAPI } from '@/api/user';
import { useUserStore } from '@/stores/user';

const emit = defineEmits<{
  success: [];
  cancel: [];
}>();

const userStore = useUserStore();
const formRef = ref<FormInstance>();
const loading = ref(false);

const form = reactive({
  username: '',
  password: '',
  confirmPassword: '',
  realName: '',
  role: '学生', // 默认值改为中文
  department: '',
  phone: '',
  email: ''
});

// 验证规则保持不变
const validateConfirmPassword = (rule: any, value: string, callback: any) => {
  if (value !== form.password) {
    callback(new Error('两次输入的密码不一致'));
  } else {
    callback();
  }
};

const rules: FormRules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    { min: 3, max: 20, message: '用户名长度在 3 到 20 个字符', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, max: 20, message: '密码长度在 6 到 20 个字符', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请确认密码', trigger: 'blur' },
    { validator: validateConfirmPassword, trigger: 'blur' }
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

const checkUsername = async () => {
  if (!form.username) return;
  
  try {
    const response = await userAPI.checkUsername(form.username);
    if (response.data) {
      ElMessage.warning('用户名已存在');
    }
  } catch (error) {
    // 检查失败不影响注册
  }
};

const handleSubmit = async () => {
  if (!formRef.value) return;

  try {
    await formRef.value.validate();
    loading.value = true;

    const { confirmPassword, ...registerData } = form;
    
    console.log('发送注册数据:', registerData);
    
    await userStore.register(registerData);
    
    ElMessage.success('注册成功');
    emit('success');
  } catch (error: any) {
    console.error('注册失败:', error);
    ElMessage.error(error.message || '注册失败');
  } finally {
    loading.value = false;
  }
};

const handleCancel = () => {
  emit('cancel');
};
</script>

<style scoped>
.form-actions {
  display: flex;
  justify-content: flex-end;
  gap: 10px;
  width: 100%;
}
</style>