<template>
  <div class="device-utilization-report-container">
    <!-- 筛选条件 -->
    <el-card class="filter-card" shadow="never">
      <el-form :model="filterForm" label-width="100px">
        <el-row :gutter="20">
          <el-col :span="8">
            <el-form-item label="开始日期">
              <el-date-picker
                v-model="filterForm.startDate"
                type="date"
                placeholder="选择开始日期"
                value-format="YYYY-MM-DD"
                style="width: 100%"
              />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="结束日期">
              <el-date-picker
                v-model="filterForm.endDate"
                type="date"
                placeholder="选择结束日期"
                value-format="YYYY-MM-DD"
                style="width: 100%"
              />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="显示设备数">
              <el-input-number
                v-model="filterForm.limit"
                :min="1"
                :max="50"
                placeholder="显示前N个设备"
                style="width: 100%"
              />
            </el-form-item>
          </el-col>
        </el-row>
        
        <el-form-item>
          <el-button type="primary" @click="loadReport" :loading="loading">
            <el-icon><Search /></el-icon>
            生成报表
          </el-button>
                    <el-button @click="resetFilter">
            <el-icon><Refresh /></el-icon>
            重置
          </el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 报表内容 -->
    <div v-if="reportData" class="report-content">
      <!-- 总体统计 -->
      <el-row :gutter="20" class="overall-row">
        <el-col :span="24">
          <el-card class="overall-card">
            <div class="overall-stats">
              <div class="overall-item">
                <div class="overall-label">统计设备数</div>
                <div class="overall-value">{{ reportData.deviceUtilizations.length }}</div>
              </div>
              <div class="overall-item">
                <div class="overall-label">平均使用率</div>
                <div class="overall-value highlight">{{ reportData.averageUtilizationRate.toFixed(2) }}%</div>
              </div>
              <div class="overall-item">
                <div class="overall-label">总借用次数</div>
                <div class="overall-value">{{ reportData.totalBorrowCount }}</div>
              </div>
              <div class="overall-item">
                <div class="overall-label">统计时间段</div>
                <div class="overall-value">
                  {{ formatDate(reportData.timeRange.startDate) }} 至 {{ formatDate(reportData.timeRange.endDate) }}
                </div>
              </div>
            </div>
          </el-card>
        </el-col>
      </el-row>

      <!-- 图表区域 -->
      <el-row :gutter="20" class="chart-row">
        <el-col :span="12">
          <el-card header="设备使用率排名" class="chart-card">
            <div ref="utilizationChartRef" style="height: 400px;"></div>
          </el-card>
        </el-col>
        <el-col :span="12">
          <el-card header="借用次数分布" class="chart-card">
            <div ref="borrowChartRef" style="height: 400px;"></div>
          </el-card>
        </el-col>
      </el-row>

      <!-- 详细数据表格 -->
      <el-row class="table-row">
        <el-col :span="24">
          <el-card header="设备使用率详细数据" class="table-card">
            <el-table 
              :data="reportData.deviceUtilizations" 
              stripe
              border
              v-loading="loading"
            >
              <el-table-column type="index" label="排名" width="80" align="center" />
              <el-table-column prop="deviceName" label="设备名称" width="200">
                <template #default="{ row }">
                  <div class="device-name-cell">
                    <span class="device-name">{{ row.deviceName }}</span>
                    <span class="device-id">({{ row.deviceId }})</span>
                  </div>
                </template>
              </el-table-column>
              <el-table-column prop="borrowCount" label="借用次数" width="120" align="center">
                <template #default="{ row }">
                  <el-tag :type="getBorrowCountTagType(row.borrowCount)">
                    {{ row.borrowCount }}
                  </el-tag>
                </template>
              </el-table-column>
              <el-table-column prop="totalBorrowDays" label="总借用天数" width="120" align="center">
                <template #default="{ row }">
                  <span class="borrow-days">{{ row.totalBorrowDays }}天</span>
                </template>
              </el-table-column>
              <el-table-column prop="utilizationRate" label="使用率" width="150">
                <template #default="{ row }">
                  <div class="utilization-cell">
                    <div class="rate-info">
                      <span class="rate-value">{{ row.utilizationRate.toFixed(2) }}%</span>
                    </div>
                    <el-progress 
                      :percentage="Math.min(row.utilizationRate, 100)"
                      :show-text="false"
                      :stroke-width="8"
                      :color="getRateColor(row.utilizationRate)"
                    />
                  </div>
                </template>
              </el-table-column>
              <el-table-column label="操作" width="100" fixed="right" align="center">
                <template #default="{ row }">
                  <el-button type="text" size="small" @click="viewDeviceBorrowRecords(row.deviceId)">
                    借用记录
                  </el-button>
                </template>
              </el-table-column>
            </el-table>
          </el-card>
        </el-col>
      </el-row>
    </div>

    <div v-else class="empty-state">
      <el-empty description="请选择时间范围生成设备使用率报表">
        <el-button type="primary" @click="loadDefaultReport">生成最近30天报表</el-button>
      </el-empty>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, onUnmounted, nextTick } from 'vue';
import { useRouter } from 'vue-router';
import { ElMessage, ElLoading } from 'element-plus';
import { Search, Download, Refresh } from '@element-plus/icons-vue';
import * as echarts from 'echarts';
import { reportAPI, type DeviceUtilizationData } from '@/api/reports';

const router = useRouter();

// 筛选表单
const filterForm = ref({
  startDate: '',
  endDate: '',
  limit: 10
});

// 报表数据
const reportData = ref<DeviceUtilizationData | null>(null);
const loading = ref(false);

// 图表引用
const utilizationChartRef = ref<HTMLElement>();
const borrowChartRef = ref<HTMLElement>();
let utilizationChart: echarts.ECharts | null = null;
let borrowChart: echarts.ECharts | null = null;

// 初始化默认日期（最近30天）
const initDefaultDate = () => {
  const endDate = new Date();
  const startDate = new Date();
  startDate.setDate(startDate.getDate() - 30);
  
  filterForm.value.endDate = endDate.toISOString().split('T')[0];
  filterForm.value.startDate = startDate.toISOString().split('T')[0];
};

// 加载报表
const loadReport = async () => {
  if (!filterForm.value.startDate || !filterForm.value.endDate) {
    ElMessage.warning('请选择开始日期和结束日期');
    return;
  }

  if (filterForm.value.limit < 1 || filterForm.value.limit > 50) {
    ElMessage.warning('显示设备数必须在1-50之间');
    return;
  }

  loading.value = true;
  
  const loadingInstance = ElLoading.service({
    lock: true,
    text: '正在生成设备使用率报表...',
    background: 'rgba(0, 0, 0, 0.7)'
  });

  try {
    const response = await reportAPI.getDeviceUtilizationReport({
      startDate: filterForm.value.startDate,
      endDate: filterForm.value.endDate,
      limit: filterForm.value.limit
    });
    
    if (response.success && response.data) {
      reportData.value = response.data;
      await nextTick();
      initCharts();
      ElMessage.success('设备使用率报表生成成功');
    } else {
      ElMessage.error(response.message || '获取报表失败');
    }
  } catch (error: any) {
    console.error('加载报表失败:', error);
    ElMessage.error('加载报表失败: ' + (error.message || '未知错误'));
  } finally {
    loading.value = false;
    loadingInstance.close();
  }
};

// 加载默认报表（最近30天）
const loadDefaultReport = () => {
  initDefaultDate();
  loadReport();
};

// 重置筛选条件
const resetFilter = () => {
  initDefaultDate();
  filterForm.value.limit = 10;
  reportData.value = null;
};

const exportExcel = async () => {
  if (!filterForm.value.startDate || !filterForm.value.endDate) {
    ElMessage.warning('请先选择时间范围');
    return;
  }

  try {
    const loadingInstance = ElLoading.service({
      lock: true,
      text: '正在导出Excel...',
      background: 'rgba(0, 0, 0, 0.7)'
    });

    const blob = await reportAPI.exportBorrowReportExcel({
      startDate: filterForm.value.startDate,
      endDate: filterForm.value.endDate
    });
    
    const url = window.URL.createObjectURL(blob);
    const a = document.createElement('a');
    a.href = url;
    a.download = `设备使用率报表_${filterForm.value.startDate}_${filterForm.value.endDate}.xlsx`;
    document.body.appendChild(a);
    a.click();
    window.URL.revokeObjectURL(url);
    document.body.removeChild(a);
    
    loadingInstance.close();
    ElMessage.success('导出成功');
  } catch (error: any) {
    console.error('导出失败:', error);
    ElMessage.error('导出失败: ' + (error.message || '未知错误'));
  }
};


const initCharts = () => {
  if (!reportData.value || reportData.value.deviceUtilizations.length === 0) return;
  

  if (utilizationChart) {
    utilizationChart.dispose();
    utilizationChart = null;
  }
  if (borrowChart) {
    borrowChart.dispose();
    borrowChart = null;
  }
  
  const devices = reportData.value.deviceUtilizations;
  

  if (utilizationChartRef.value) {
    utilizationChart = echarts.init(utilizationChartRef.value);
    
    const sortedDevices = [...devices].sort((a, b) => b.utilizationRate - a.utilizationRate);
    const deviceNames = sortedDevices.map(item => item.deviceName);
    const utilizationRates = sortedDevices.map(item => item.utilizationRate);
    
    const utilizationOption = {
      title: {
        text: '设备使用率排名',
        left: 'center',
        top: 10
      },
      tooltip: {
        trigger: 'axis',
        axisPointer: {
          type: 'shadow'
        },
        formatter: function(params: any) {
          const data = params[0];
          const index = data.dataIndex;
          const device = sortedDevices[index];
          return `${device.deviceName}<br/>
                  使用率: ${device.utilizationRate.toFixed(2)}%<br/>
                  借用次数: ${device.borrowCount}<br/>
                  借用天数: ${device.totalBorrowDays}天`;
        }
      },
      grid: {
        left: '3%',
        right: '4%',
        bottom: '3%',
        top: '15%',
        containLabel: true
      },
      xAxis: {
        type: 'value',
        name: '使用率 (%)',
        max: 100,
        axisLabel: {
          formatter: '{value}%'
        }
      },
      yAxis: {
        type: 'category',
        data: deviceNames,
        inverse: true,
        axisLabel: {
          formatter: function(value: string) {
            return value.length > 10 ? value.substring(0, 10) + '...' : value;
          }
        }
      },
      series: [
        {
          name: '使用率',
          type: 'bar',
          data: utilizationRates,
          itemStyle: {
            color: function(params: any) {
              const value = params.value;
              if (value >= 60) return '#67c23a';
              if (value >= 30) return '#e6a23c';
              return '#f56c6c';
            }
          },
          label: {
            show: true,
            position: 'right',
            formatter: '{c}%'
          }
        }
      ]
    };
    
    utilizationChart.setOption(utilizationOption);
  }
  

  if (borrowChartRef.value) {
    borrowChart = echarts.init(borrowChartRef.value);
    

    const groups = {
      高: devices.filter(d => d.borrowCount >= 10).length,
      中: devices.filter(d => d.borrowCount >= 5 && d.borrowCount < 10).length,
      低: devices.filter(d => d.borrowCount < 5).length
    };
    
    const pieData = [
      { name: '高借用次数(≥10次)', value: groups.高 },
      { name: '中借用次数(5-9次)', value: groups.中 },
      { name: '低借用次数(<5次)', value: groups.低 }
    ].filter(item => item.value > 0);
    
    const borrowOption = {
      title: {
        text: '设备借用次数分布',
        left: 'center',
        top: 10
      },
      tooltip: {
        trigger: 'item',
        formatter: '{a} <br/>{b}: {c}台 ({d}%)'
      },
      legend: {
        orient: 'vertical',
        left: 'left',
        top: 'center'
      },
      series: [
        {
          name: '借用次数分布',
          type: 'pie',
          radius: '50%',
          center: ['60%', '50%'],
          data: pieData,
          emphasis: {
            itemStyle: {
              shadowBlur: 10,
              shadowOffsetX: 0,
              shadowColor: 'rgba(0, 0, 0, 0.5)'
            }
          },
          itemStyle: {
            color: function(params: any) {
              const colorMap: Record<string, string> = {
                '高借用次数(≥10次)': '#f56c6c',
                '中借用次数(5-9次)': '#e6a23c',
                '低借用次数(<5次)': '#67c23a'
              };
              return colorMap[params.name] || '#409eff';
            }
          },
          label: {
            formatter: '{b}: {c}台 ({d}%)'
          }
        }
      ]
    };
    
    borrowChart.setOption(borrowOption);
  }
};

const formatDate = (dateString: string) => {
  return new Date(dateString).toLocaleDateString('zh-CN');
};

const getBorrowCountTagType = (count: number) => {
  if (count >= 10) return 'danger';
  if (count >= 5) return 'warning';
  return 'success';
};

const getRateColor = (rate: number) => {
  if (rate >= 60) return '#67c23a';
  if (rate >= 30) return '#e6a23c';
  return '#f56c6c';
};

const viewDeviceBorrowRecords = (deviceId: string) => {
  router.push(`/dashboard/borrow/records?deviceId=${deviceId}`);
};

onMounted(() => {
  initDefaultDate();
  loadReport();
});

onUnmounted(() => {
  if (utilizationChart) {
    utilizationChart.dispose();
  }
  if (borrowChart) {
    borrowChart.dispose();
  }
});

window.addEventListener('resize', () => {
  if (utilizationChart) {
    utilizationChart.resize();
  }
  if (borrowChart) {
    borrowChart.resize();
  }
});
</script>

<style scoped>
.device-utilization-report-container {
  padding: 0;
}

.filter-card {
  margin-bottom: 20px;
}

.overall-row {
  margin-bottom: 20px;
}

.overall-card {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
}

.overall-stats {
  display: flex;
  justify-content: space-around;
  align-items: center;
  padding: 20px 0;
}

.overall-item {
  text-align: center;
  padding: 0 15px;
}

.overall-label {
  font-size: 14px;
  color: rgba(255, 255, 255, 0.9);
  margin-bottom: 8px;
  opacity: 0.9;
}

.overall-value {
  font-size: 24px;
  font-weight: bold;
}

.overall-value.highlight {
  color: #ffd700;
  font-size: 28px;
}

.chart-row {
  margin-bottom: 20px;
}

.chart-card {
  height: 460px;
}

.table-row {
  margin-bottom: 20px;
}

.table-card {
  min-height: 500px;
  display: flex;
  flex-direction: column;
}

.table-card :deep(.el-card__body) {
  flex: 1;
  display: flex;
  flex-direction: column;
}

.device-name-cell {
  display: flex;
  flex-direction: column;
}

.device-name {
  font-weight: 600;
  color: #303133;
}

.device-id {
  font-size: 12px;
  color: #909399;
  margin-top: 2px;
}

.borrow-days {
  color: #409eff;
  font-weight: 600;
}

.utilization-cell {
  padding: 8px 0;
}

.rate-info {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 4px;
}

.rate-value {
  font-weight: bold;
  color: #303133;
  font-size: 14px;
}

.empty-state {
  display: flex;
  justify-content: center;
  align-items: center;
  min-height: 400px;
  background: #fff;
  border-radius: 4px;
  margin-top: 20px;
}

/* 响应式设计 */
@media (max-width: 1200px) {
  .overall-stats {
    flex-wrap: wrap;
    gap: 20px;
  }
  
  .overall-item {
    flex: 0 0 calc(50% - 20px);
  }
}

@media (max-width: 768px) {
  .chart-row .el-col {
    margin-bottom: 20px;
  }
  
  .overall-item {
    flex: 0 0 100%;
  }
}
</style>