<!-- views/dashboard/ReportManagement.vue -->
<template>
  <div class="report-management-container">
    <!-- 报表菜单 -->
    <el-card class="report-menu-card">
      <el-tabs v-model="activeTab" @tab-click="handleTabClick">
        <el-tab-pane label="借用记录报表" name="borrow">
          <template #label>
            <span style="display: flex; align-items: center;">
              <el-icon><Document /></el-icon>
              <span style="margin-left: 5px;">借用记录报表</span>
            </span>
          </template>
        </el-tab-pane>
        
        <el-tab-pane label="维修记录报表" name="maintenance">
          <template #label>
            <span style="display: flex; align-items: center;">
              <el-icon><Tools /></el-icon>
              <span style="margin-left: 5px;">维修记录报表</span>
            </span>
          </template>
        </el-tab-pane>
        
        <el-tab-pane label="设备使用率报表" name="device-utilization">
          <template #label>
            <span style="display: flex; align-items: center;">
              <el-icon><TrendCharts /></el-icon>
              <span style="margin-left: 5px;">设备使用率报表</span>
            </span>
          </template>
        </el-tab-pane>
      </el-tabs>
    </el-card>

    <!-- 报表内容区域 -->
    <div class="report-content">
      <router-view />
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, watch } from 'vue';
import { useRouter, useRoute } from 'vue-router';
import { Document, Tools, TrendCharts } from '@element-plus/icons-vue';

const router = useRouter();
const route = useRoute();

const activeTab = ref(route.name === 'ReportManagement' ? 'borrow' : (route.name?.toString().toLowerCase() || 'borrow'));

watch(() => route.name, (newName) => {
  if (newName) {
    const nameStr = newName.toString().toLowerCase();
    if (nameStr.includes('borrow')) activeTab.value = 'borrow';
    else if (nameStr.includes('maintenance')) activeTab.value = 'maintenance';
    else if (nameStr.includes('utilization')) activeTab.value = 'device-utilization';
  }
});

const handleTabClick = (tab: any) => {
  const tabName = tab.props.name;
  switch (tabName) {
    case 'borrow':
      router.push('/dashboard/reports/borrow');
      break;
    case 'maintenance':
      router.push('/dashboard/reports/maintenance');
      break;
    case 'device-utilization':
      router.push('/dashboard/reports/device-utilization');
      break;
  }
};
</script>

<style scoped>
.report-management-container {
  padding: 20px;
}

.report-menu-card {
  margin-bottom: 20px;
}

.report-content {
  background: #fff;
  border-radius: 4px;
  padding: 20px;
}
</style>