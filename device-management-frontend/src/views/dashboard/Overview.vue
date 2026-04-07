<template>
  <div class="overview-container">
    <el-row :gutter="20">
      <!-- 统计卡片 -->
      <el-col :xs="12" :sm="6" :lg="3">
        <el-card class="stat-card">
          <div class="stat-content">
            <div class="stat-icon device-icon">
              <span class="icon-text">💻</span>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ stats.totalDevices || 0 }}</div>
              <div class="stat-label">设备总数</div>
            </div>
          </div>
        </el-card>
      </el-col>

      <el-col :xs="12" :sm="6" :lg="3">
        <el-card class="stat-card">
          <div class="stat-content">
            <div class="stat-icon available-icon">
              <span class="icon-text">✅</span>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ stats.availableDevices || 0 }}</div>
              <div class="stat-label">可用设备</div>
            </div>
          </div>
        </el-card>
      </el-col>

      <el-col :xs="12" :sm="6" :lg="3">
        <el-card class="stat-card">
          <div class="stat-content">
            <div class="stat-icon borrowing-icon">
              <span class="icon-text">⏰</span>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ stats.borrowingRecords || 0 }}</div>
              <div class="stat-label">借用中</div>
            </div>
          </div>
        </el-card>
      </el-col>

      <el-col :xs="12" :sm="6" :lg="3">
        <el-card class="stat-card">
          <div class="stat-content">
            <div class="stat-icon overdue-icon">
              <span class="icon-text">⚠️</span>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ stats.overdueRecords || 0 }}</div>
              <div class="stat-label">超期未还</div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20" class="chart-row">
      <!-- 设备状态分布 -->
      <el-col :xs="24" :lg="12">
        <el-card header="设备状态分布">
          <div ref="statusChartRef" style="height: 300px;"></div>
        </el-card>
      </el-col>

      <!-- 借用记录趋势 -->
      <el-col :xs="24" :lg="12">
        <el-card header="最近借用记录">
          <el-table :data="recentRecords" style="width: 100%" v-loading="loading">
            <el-table-column prop="deviceName" label="设备名称" />
            <el-table-column prop="userName" label="借用人" />
            <el-table-column prop="borrowTime" label="借用时间">
              <template #default="{ row }">
                {{ formatDate(row.borrowTime) }}
              </template>
            </el-table-column>
            <el-table-column prop="borrowStatus" label="状态">
              <template #default="{ row }">
                <el-tag :type="getStatusTagType(row.borrowStatus)">
                  {{ BORROW_STATUS_TEXT[row.borrowStatus] || row.borrowStatus }}
                </el-tag>
              </template>
            </el-table-column>
          </el-table>
          <div v-if="recentRecords.length === 0 && !loading" class="empty-table">
            暂无借用记录
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20" class="quick-actions-row">
      <el-col :span="24">
        <el-card header="快速操作">
          <div class="quick-actions">
            <el-button type="primary" @click="router.push('/dashboard/borrow/apply')">
              <span style="margin-right: 5px;">➕</span>
              借用申请
            </el-button>
            <el-button @click="router.push('/dashboard/devices')">
              <span style="margin-right: 5px;">🔍</span>
              浏览设备
            </el-button>
            <el-button v-if="userStore.isAdmin()" @click="router.push('/dashboard/devices/create')">
              <span style="margin-right: 5px;">➕</span>
              添加设备
            </el-button>
            <el-button v-if="userStore.isAdmin()" @click="router.push('/dashboard/borrow/approval')">
              <span style="margin-right: 5px;">✅</span>
              审批管理
            </el-button>
          </div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, onUnmounted, nextTick } from 'vue';
import { useRouter } from 'vue-router';
import { ElMessage } from 'element-plus';
import * as echarts from 'echarts';
import { useUserStore } from '@/stores/user';
import { deviceAPI } from '@/api/device';
import { borrowAPI } from '@/api/borrow';
import { BORROW_STATUS_TEXT, EQUIPMENT_STATUS } from '@/types';

const router = useRouter();
const userStore = useUserStore();

const stats = ref({
  totalDevices: 0,
  availableDevices: 0,
  borrowingRecords: 0,
  overdueRecords: 0,
  underRepairDevices: 0,
  scrappedDevices: 0
});

const recentRecords = ref<any[]>([]);
const statusChartRef = ref<HTMLElement>();
let statusChart: echarts.ECharts | null = null;
const loading = ref(false);

const formatDate = (dateString: string) => {
  if (!dateString) return '';
  try {
    return new Date(dateString).toLocaleString();
  } catch (e) {
    return dateString;
  }
};

const getStatusTagType = (status: string) => {
  const map: any = {
    BORROWING: 'warning',
    RETURNED: 'success',
    OVERDUE: 'danger'
  };
  return map[status] || 'info';
};

const loadStats = async () => {
  loading.value = true;
  try {
    const [devicesRes, recordsRes] = await Promise.allSettled([
      deviceAPI.getAllForUser(),
      borrowAPI.getAllRecords()
    ]);

    let devices: any[] = [];
    let records: any[] = [];

    if (devicesRes.status === 'fulfilled' && devicesRes.value) {
      console.log('设备API完整响应:', devicesRes.value);
      
      const responseData = devicesRes.value.data || devicesRes.value;
      
      if (Array.isArray(responseData)) {
        devices = responseData;
        console.log('解析后的设备数据数组:', devices);
        
        if (devices.length > 0) {
          console.log('第一个设备的完整数据结构:');
          console.log('所有字段:', Object.keys(devices[0]));
          console.log('设备详情:', devices[0]);
        }
      } else if (responseData && typeof responseData === 'object') {
        for (const key in responseData) {
          if (Array.isArray(responseData[key])) {
            devices = responseData[key];
            console.log(`从字段 ${key} 找到设备数组`);
            break;
          }
        }
      }
    } else {
      console.error('获取设备数据失败:', devicesRes);
    }

    if (recordsRes.status === 'fulfilled' && recordsRes.value) {
      console.log('借用记录API完整响应:', recordsRes.value);
      
      const responseData = recordsRes.value.data || recordsRes.value;
      
      if (Array.isArray(responseData)) {
        records = responseData;
        console.log('解析后的借用记录数组:', records);
        
        if (records.length > 0) {
          console.log('第一条借用记录的完整数据结构:');
          console.log('所有字段:', Object.keys(records[0]));
          console.log('记录详情:', records[0]);
        }
      }
    } else {
      console.error('获取借用记录失败:', recordsRes);
    }

    // 统计设备状态
    stats.value.totalDevices = devices.length;
    
    console.log('所有设备状态统计:');
    devices.forEach((device, index) => {
      console.log(`设备${index} - 状态字段:`, {
        device_status: device.device_status,
        status: device.status,
        deviceStatus: device.deviceStatus,
        equipment_status: device.equipment_status,
        '所有包含status的字段': Object.keys(device).filter(key => 
          key.toLowerCase().includes('status') || key.toLowerCase().includes('state')
        )
      });
    });

    // 统计可用设备
    stats.value.availableDevices = devices.filter(d => {
      const status = d.device_status || d.status || d.deviceStatus || d.equipment_status;
      console.log('设备状态检查:', {
        device_name: d.device_name || d.deviceName,
        status: status,
        isAvailable: status === 'IN_STOCK' || status === '在库' || status === '可用'
      });
      return status === 'IN_STOCK' || status === '在库' || status === '可用';
    }).length;

    // 统计维修中设备
    stats.value.underRepairDevices = devices.filter(d => {
      const status = d.device_status || d.status || d.deviceStatus || d.equipment_status;
      return status === 'UNDER_REPAIR' || status === '维修中';
    }).length;

    // 统计报废设备
    stats.value.scrappedDevices = devices.filter(d => {
      const status = d.device_status || d.status || d.deviceStatus || d.equipment_status;
      return status === 'SCRAPPED' || status === '报废';
    }).length;

    // 统计借用记录
    console.log('所有借用记录状态统计:');
    records.forEach((record, index) => {
      console.log(`记录${index} - 状态字段:`, {
        borrow_status: record.borrow_status,
        borrowStatus: record.borrowStatus,
        status: record.status,
        '所有包含status的字段': Object.keys(record).filter(key => 
          key.toLowerCase().includes('status') || key.toLowerCase().includes('state')
        )
      });
    });

    // 统计借用中记录
    stats.value.borrowingRecords = records.filter(r => {
      const status = r.borrow_status || r.borrowStatus || r.status;
      console.log('借用记录状态检查:', {
        device_name: r.device_name || r.deviceName,
        status: status,
        isBorrowing: status === 'BORROWING' || status === '借用中'
      });
      return status === 'BORROWING' || status === '借用中';
    }).length;

    // 统计超期记录
    stats.value.overdueRecords = records.filter(r => {
      const status = r.borrow_status || r.borrowStatus || r.status;
      return status === 'OVERDUE' || status === '超期';
    }).length;

    console.log('最终统计数据:', stats.value);

    // 最近借用记录
recentRecords.value = records
  .filter(r => {
    // 只显示借用中的记录
    const status = r.borrow_status || r.borrowStatus || r.status;
    return status === 'BORROWING' || status === '借用中';
  })
  .slice(0, 5)
  .map(record => {
    console.log('单条借用记录的完整字段:', {
      所有字段: Object.keys(record),
      设备相关字段: Object.keys(record).filter(key => 
        key.toLowerCase().includes('device') || key.toLowerCase().includes('equipment')
      ),
      用户相关字段: Object.keys(record).filter(key => 
        key.toLowerCase().includes('user') || key.toLowerCase().includes('borrower')
      ),
      时间相关字段: Object.keys(record).filter(key => 
        key.toLowerCase().includes('time') || key.toLowerCase().includes('date')
      ),
      状态相关字段: Object.keys(record).filter(key => 
        key.toLowerCase().includes('status')
      )
    });

    return {
      // 设备名称
      deviceName: record.device_name || 
                 record.deviceName || 
                 record.equipment_name || 
                 record.equipmentName ||
                 record.device?.device_name ||
                 record.device?.deviceName ||
                 '未知设备',
      
      // 借用人 
      userName: record.user_name || 
               record.userName || 
               record.borrower_name || 
               record.borrowerName ||
               record.user?.real_name ||
               record.user?.realName ||
               record.user?.username ||
               '未知用户',
      
      // 借用时间 
      borrowTime: record.borrow_time || 
                 record.borrowTime || 
                 record.borrow_date || 
                 record.borrowDate ||
                 record.create_time ||
                 record.createTime ||
                 record.application_time ||
                 '',
      
      // 借用状态
      borrowStatus: record.borrow_status || 
                   record.borrowStatus || 
                   record.status || 
                   ''
    };
  });

console.log('处理后的最近借用记录:', recentRecords.value);

    await nextTick();
    initChart();
    
  } catch (error) {
    console.error('加载统计数据失败:', error);
    ElMessage.error('加载统计数据失败: ' + (error as Error).message);
  } finally {
    loading.value = false;
  }
};
const initChart = () => {
  if (!statusChartRef.value) {
    console.warn('图表容器未找到');
    return;
  }

  if (statusChart) {
    statusChart.dispose();
    statusChart = null;
  }

  // 初始化图表
  statusChart = echarts.init(statusChartRef.value);
  
  // 准备图表数据
  const chartData = [
    { 
      value: stats.value.availableDevices, 
      name: '在库',
      itemStyle: { color: '#67c23a' }
    },
    { 
      value: stats.value.borrowingRecords, 
      name: '借出',
      itemStyle: { color: '#e6a23c' }
    },
    { 
      value: stats.value.underRepairDevices, 
      name: '维修中',
      itemStyle: { color: '#909399' }
    },
    { 
      value: stats.value.scrappedDevices, 
      name: '报废',
      itemStyle: { color: '#f56c6c' }
    }
  ];

  // 过滤掉值为0的数据，避免显示0%的项目
  const filteredData = chartData.filter(item => item.value > 0);

  const option = {
    tooltip: {
      trigger: 'item',
      formatter: '{a} <br/>{b}: {c} ({d}%)'
    },
    legend: {
      orient: 'vertical',
      right: 10,
      top: 'center',
      data: filteredData.map(item => item.name)
    },
    series: [
      {
        name: '设备状态分布',
        type: 'pie',
        radius: ['40%', '70%'],
        center: ['40%', '50%'],
        avoidLabelOverlap: false,
        itemStyle: {
          borderRadius: 10,
          borderColor: '#fff',
          borderWidth: 2
        },
        label: {
          show: false,
          position: 'center'
        },
        emphasis: {
          label: {
            show: true,
            fontSize: '16',
            fontWeight: 'bold'
          }
        },
        labelLine: {
          show: false
        },
        data: filteredData
      }
    ]
  };

  if (filteredData.length === 0) {
    option.graphic = {
      type: 'text',
      left: 'center',
      top: 'middle',
      style: {
        text: '暂无数据',
        fontSize: 14,
        fill: '#999'
      }
    };
  }

  statusChart.setOption(option);
  
  // 监听窗口大小变化
  window.addEventListener('resize', handleResize);
};

const handleResize = () => {
  if (statusChart) {
    statusChart.resize();
  }
};

onMounted(() => {
  loadStats();
});

onUnmounted(() => {
  if (statusChart) {
    statusChart.dispose();
    statusChart = null;
  }
  if ((window as any)._chartResizeHandler) {
    window.removeEventListener('resize', (window as any)._chartResizeHandler);
    delete (window as any)._chartResizeHandler;
  }
});
</script>

<style scoped>
.overview-container {
  padding: 0;
}

.stat-card {
  margin-bottom: 20px;
}

.stat-content {
  display: flex;
  align-items: center;
  gap: 15px;
}

.stat-icon {
  width: 50px;
  height: 50px;
  border-radius: 8px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 24px;
  color: white;
}

.icon-text {
  font-size: 24px;
}

.device-icon { background: #409eff; }
.available-icon { background: #67c23a; }
.borrowing-icon { background: #e6a23c; }
.overdue-icon { background: #f56c6c; }

.stat-value {
  font-size: 24px;
  font-weight: bold;
  color: #303133;
}

.stat-label {
  color: #909399;
  font-size: 14px;
}

.chart-row {
  margin-top: 20px;
}

.quick-actions-row {
  margin-top: 20px;
}

.quick-actions {
  display: flex;
  gap: 10px;
  flex-wrap: wrap;
}

.empty-table {
  text-align: center;
  padding: 20px;
  color: #909399;
}
</style>