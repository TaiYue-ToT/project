<template>
  <div class="dashboard-container">
    <!-- 顶部导航 -->
    <el-header class="dashboard-header">
      <div class="header-left">
        <h2>实验室设备管理系统</h2>
      </div>
      <div class="header-right">
        <el-dropdown @command="handleCommand">
          <span class="user-info">
            <el-icon><User /></el-icon>
            {{ userStore.user?.realName }} ({{ userStore.user?.role }})
          </span>
          <template #dropdown>
            <el-dropdown-menu>
              <el-dropdown-item command="profile">个人信息</el-dropdown-item>
              <el-dropdown-item command="logout" divided>退出登录</el-dropdown-item>
            </el-dropdown-menu>
          </template>
        </el-dropdown>
      </div>
    </el-header>

    <!-- 主体内容 -->
    <el-container class="dashboard-main">
      <!-- 侧边栏 -->
      <el-aside width="250px">
        <el-menu
          :default-active="activeMenu"
          router
          class="sidebar-menu"
          @select="handleMenuSelect"
        >
          <el-menu-item index="/dashboard/overview">
            <el-icon><Odometer /></el-icon>
            <span>系统概览</span>
          </el-menu-item>
          
          <el-sub-menu index="device">
            <template #title>
              <el-icon><Monitor /></el-icon>
              <span>设备管理</span>
            </template>
            <el-menu-item index="/dashboard/devices">设备列表</el-menu-item>
            <el-menu-item v-if="userStore.isAdmin()" index="/dashboard/devices/create">
              添加设备
            </el-menu-item>
          </el-sub-menu>

          <el-sub-menu index="borrow">
            <template #title>
              <el-icon><Document /></el-icon>
              <span>借用管理</span>
            </template>
            <el-menu-item index="/dashboard/borrow/apply">借用申请</el-menu-item>
            <el-menu-item index="/dashboard/borrow/records">借用记录</el-menu-item>
            
          </el-sub-menu>

          <!-- 维修管理菜单 -->
          <el-sub-menu index="maintenance">
            <template #title>
              <el-icon><Tools /></el-icon>
              <span>维修管理</span>
            </template>
            <el-menu-item index="/dashboard/maintenance">维修记录</el-menu-item>
          </el-sub-menu>

          <!-- 系统管理菜单 -->
          <el-sub-menu v-if="userStore.isAdmin()" index="system">
            <template #title>
              <el-icon><Setting /></el-icon>
              <span>系统管理</span>
            </template>
            <el-menu-item index="/dashboard/system-maintenance">
              <el-icon><Tools /></el-icon>
              <span>系统维护</span>
            </el-menu-item>
            <el-menu-item index="/dashboard/system-config">
              <el-icon><Setting /></el-icon>
              <span>系统配置</span>
            </el-menu-item>
            <el-menu-item index="/dashboard/categories">分类管理</el-menu-item>
            <el-menu-item index="/dashboard/manufacturers">制造商管理</el-menu-item>
            <el-menu-item index="/dashboard/users">用户管理</el-menu-item>
          </el-sub-menu>

          <!-- 报表管理菜单 -->
          <el-sub-menu index="reports">
            <template #title>
              <el-icon><DataAnalysis /></el-icon>
              <span>报表管理</span>
            </template>
            <el-menu-item index="/dashboard/reports/borrow">借用记录报表</el-menu-item>
            <el-menu-item index="/dashboard/reports/maintenance">维修记录报表</el-menu-item>
            <el-menu-item index="/dashboard/reports/device-utilization">设备使用率报表</el-menu-item>
          </el-sub-menu>
        </el-menu>
      </el-aside>

      <!-- 主内容区 -->
      <el-main class="main-content">
        <router-view />
      </el-main>
    </el-container>
  </div>
</template>

<script setup lang="ts">
import { ref, computed } from 'vue';
import { useRouter, useRoute } from 'vue-router';
import { ElMessage, ElMessageBox } from 'element-plus';
import { useUserStore } from '@/stores/user';
import { DataAnalysis } from '@element-plus/icons-vue';
import { 
  User, Odometer, Monitor, Document, Setting, Tools
} from '@element-plus/icons-vue'

const router = useRouter();
const route = useRoute();
const userStore = useUserStore();

const activeMenu = computed(() => route.path);

const handleMenuSelect = (index: string) => {
  router.push(index);
};

const handleCommand = async (command: string) => {
  if (command === 'logout') {
    try {
      await ElMessageBox.confirm('确定要退出登录吗？', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      });
      userStore.logout();
      ElMessage.success('退出成功');
      router.push('/login');
    } catch {
      // 用户取消
    }
  } else if (command === 'profile') {
    ElMessage.info('个人信息功能开发中');
  }
};
</script>

<style scoped>
.dashboard-container {
  height: 100vh;
  display: flex;
  flex-direction: column;
}

.dashboard-header {
  background-color: #fff;
  border-bottom: 1px solid #e6e6e6;
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 0 20px;
}

.header-left h2 {
  margin: 0;
  font-size: 18px;
  color: #333;
}

.user-info {
  display: flex;
  align-items: center;
  gap: 8px;
  cursor: pointer;
}

.dashboard-main {
  flex: 1;
  overflow: hidden;
}

.sidebar-menu {
  height: 100%;
  border-right: none;
}

.main-content {
  padding: 20px;
  background-color: #f5f7fa;
  overflow-y: auto;
}
</style>