<template>
  <div class="maintenance-report-container">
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
            <el-form-item label="统计周期">
              <el-select v-model="filterForm.period" placeholder="请选择统计周期" style="width: 100%">
                <el-option label="按日" value="day" />
                <el-option label="按周" value="week" />
                <el-option label="按月" value="month" />
                <el-option label="按年" value="year" />
              </el-select>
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
      <!-- 摘要统计 -->
      <el-row :gutter="20" class="summary-row">
        <el-col :span="4">
          <el-card class="summary-card">
            <div class="summary-item">
              <div class="summary-label">总维修记录</div>
              <div class="summary-value">{{ reportData.summary.totalMaintenanceRecords }}</div>
            </div>
          </el-card>
        </el-col>
        <el-col :span="4">
          <el-card class="summary-card">
            <div class="summary-item">
              <div class="summary-label">已上报</div>
              <div class="summary-value">{{ reportData.summary.reportedRecords }}</div>
            </div>
          </el-card>
        </el-col>
        <el-col :span="4">
          <el-card class="summary-card">
            <div class="summary-item">
              <div class="summary-label">维修中</div>
              <div class="summary-value">{{ reportData.summary.inProgressRecords }}</div>
            </div>
          </el-card>
        </el-col>
        <el-col :span="4">
          <el-card class="summary-card">
            <div class="summary-item">
              <div class="summary-label">已完成</div>
              <div class="summary-value">{{ reportData.summary.completedRecords }}</div>
            </div>
          </el-card>
        </el-col>
        <el-col :span="4">
          <el-card class="summary-card">
            <div class="summary-item">
              <div class="summary-label">总费用</div>
              <div class="summary-value total-cost">¥{{ formatMoney(reportData.summary.totalCost) }}</div>
            </div>
          </el-card>
        </el-col>
        <el-col :span="4">
          <el-card class="summary-card">
            <div class="summary-item">
              <div class="summary-label">平均维修天数</div>
              <div class="summary-value">{{ reportData.summary.averageRepairDays.toFixed(1) }}天</div>
            </div>
          </el-card>
        </el-col>
      </el-row>

      <!-- 图表区域 -->
      <el-row :gutter="20" class="chart-row">
        <el-col :span="8">
          <el-card header="维修状态分布">
            <div ref="statusChartRef" style="height: 300px;"></div>
          </el-card>
        </el-col>
        <el-col :span="8">
          <el-card header="设备维修次数排名">
            <div ref="deviceChartRef" style="height: 300px;"></div>
          </el-card>
        </el-col>
        <el-col :span="8">
          <el-card header="维修时间趋势">
            <div ref="timeChartRef" style="height: 300px;"></div>
          </el-card>
        </el-col>
      </el-row>

      <!-- 详细数据区域 -->
      <el-row :gutter="20" class="detail-row">
        <el-col :span="12">
          <el-card header="按设备维修统计" class="table-card">
            <el-table 
              :data="reportData.maintenanceByDevices" 
              height="300"
              stripe
              v-loading="loading"
            >
              <el-table-column prop="deviceName" label="设备名称" width="180" />
              <el-table-column prop="maintenanceCount" label="维修次数" width="100" sortable>
                <template #default="{ row }">
                  <el-tag type="info">{{ row.maintenanceCount }}</el-tag>
                </template>
              </el-table-column>
              <el-table-column prop="totalCost" label="总费用" width="120" sortable>
                <template #default="{ row }">
                  <span class="cost-cell">¥{{ formatMoney(row.totalCost) }}</span>
                </template>
              </el-table-column>
              <el-table-column label="平均费用" width="120">
                <template #default="{ row }">
                  <span class="avg-cost">
                    ¥{{ row.maintenanceCount > 0 ? formatMoney(row.totalCost / row.maintenanceCount) : '0.00' }}
                  </span>
                </template>
              </el-table-column>
              <el-table-column label="操作" width="100">
                <template #default="{ row }">
                  <el-button type="text" size="small" @click="viewDeviceMaintenance(row.deviceId)">
                    查看记录
                  </el-button>
                </template>
              </el-table-column>
            </el-table>
          </el-card>
        </el-col>
        
        <el-col :span="12">
          <el-card header="按状态统计" class="table-card">
            <el-table 
              :data="reportData.maintenanceByStatus" 
              height="300"
              stripe
              v-loading="loading"
            >
              <el-table-column prop="statusName" label="状态" width="120">
                <template #default="{ row }">
                  <el-tag :type="getStatusTagType(row.status)">
                    {{ row.statusName }}
                  </el-tag>
                </template>
              </el-table-column>
              <el-table-column prop="count" label="数量" width="100" sortable />
              <el-table-column prop="totalCost" label="总费用" width="120">
                <template #default="{ row }">
                  <span v-if="row.totalCost > 0" class="cost-cell">
                    ¥{{ formatMoney(row.totalCost) }}
                  </span>
                  <span v-else class="no-cost">-</span>
                </template>
              </el-table-column>
              <el-table-column label="占比" width="100">
                <template #default="{ row }">
                  <el-progress 
                    :percentage="getPercentage(row.count, reportData.summary.totalMaintenanceRecords)" 
                    :show-text="false"
                    :stroke-width="8"
                  />
                  <span class="percentage-text">
                    {{ getPercentage(row.count, reportData.summary.totalMaintenanceRecords) }}%
                  </span>
                </template>
              </el-table-column>
            </el-table>
          </el-card>
        </el-col>
      </el-row>
    </div>

    <div v-else class="empty-state">
      <el-empty description="请选择时间范围生成维修报表">
        <el-button type="primary" @click="loadDefaultReport">生成最近30天报表</el-button>
      </el-empty>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, onUnmounted, nextTick, computed } from 'vue';
import { useRouter } from 'vue-router';
import { ElMessage, ElLoading } from 'element-plus';
import { Search, Download, Refresh } from '@element-plus/icons-vue';
import * as echarts from 'echarts';
import { reportAPI, type MaintenanceReportData } from '@/api/reports';

const router = useRouter();

// 筛选表单
const filterForm = ref({
  startDate: '',
  endDate: '',
  period: 'month'
});

// 报表数据
const reportData = ref<MaintenanceReportData | null>(null);
const loading = ref(false);

// 图表引用
const statusChartRef = ref<HTMLElement>();
const deviceChartRef = ref<HTMLElement>();
const timeChartRef = ref<HTMLElement>();
let statusChart: echarts.ECharts | null = null;
let deviceChart: echarts.ECharts | null = null;
let timeChart: echarts.ECharts | null = null;

// 计算属性
const completedRate = computed(() => {
  if (!reportData.value) return 0;
  const { totalMaintenanceRecords, completedRecords } = reportData.value.summary;
  return totalMaintenanceRecords > 0 ? (completedRecords / totalMaintenanceRecords * 100) : 0;
});

const avgRepairCost = computed(() => {
  if (!reportData.value) return 0;
  const { totalCost, completedRecords } = reportData.value.summary;
  return completedRecords > 0 ? totalCost / completedRecords : 0;
});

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

  loading.value = true;
  
  const loadingInstance = ElLoading.service({
    lock: true,
    text: '正在生成报表...',
    background: 'rgba(0, 0, 0, 0.7)'
  });

  try {
    const response = await reportAPI.getMaintenanceReport({
      startDate: filterForm.value.startDate,
      endDate: filterForm.value.endDate,
      period: filterForm.value.period
    });
    
    if (response.success && response.data) {
      reportData.value = response.data;
      await nextTick();
      initCharts();
      ElMessage.success('报表生成成功');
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
  filterForm.value.period = 'month';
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

    const blob = await reportAPI.exportMaintenanceReportExcel({
      startDate: filterForm.value.startDate,
      endDate: filterForm.value.endDate,
      period: filterForm.value.period
    });
    
    const url = window.URL.createObjectURL(blob);
    const a = document.createElement('a');
    a.href = url;
    a.download = `维修记录报表_${filterForm.value.startDate}_${filterForm.value.endDate}.xlsx`;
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
  if (!reportData.value) return;
  
  [statusChart, deviceChart, timeChart].forEach(chart => {
    if (chart) {
      chart.dispose();
    }
  });
  
  if (statusChartRef.value) {
    statusChart = echarts.init(statusChartRef.value);
    
    const statusData = reportData.value.maintenanceByStatus.map(item => ({
      name: item.statusName,
      value: item.count
    }));
    
    const statusOption = {
      title: {
        text: '维修状态分布',
        left: 'center',
        top: 10
      },
      tooltip: {
        trigger: 'item',
        formatter: '{a} <br/>{b}: {c} ({d}%)'
      },
      legend: {
        orient: 'vertical',
        left: 'left',
        top: 'center'
      },
      series: [
        {
          name: '维修状态',
          type: 'pie',
          radius: '50%',
          center: ['60%', '50%'],
          data: statusData,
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
                '已上报': '#909399',
                '维修中': '#e6a23c',
                '已完成': '#67c23a'
              };
              return colorMap[params.name] || '#409eff';
            }
          }
        }
      ]
    };
    
    statusChart.setOption(statusOption);
  }
  
  if (deviceChartRef.value) {
    deviceChart = echarts.init(deviceChartRef.value);
    
    const deviceData = reportData.value.maintenanceByDevices.slice(0, 8);
    const deviceNames = deviceData.map(item => item.deviceName);
    const maintenanceCounts = deviceData.map(item => item.maintenanceCount);
    const totalCosts = deviceData.map(item => item.totalCost);
    
    const deviceOption = {
      title: {
        text: '设备维修次数排名 Top 8',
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
          return `${deviceNames[index]}<br/>
                  维修次数: ${maintenanceCounts[index]}<br/>
                  总费用: ¥${formatMoney(totalCosts[index])}`;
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
        type: 'category',
        data: deviceNames,
        axisLabel: {
          rotate: 45
        }
      },
      yAxis: [
        {
          type: 'value',
          name: '维修次数',
          position: 'left'
        },
        {
          type: 'value',
          name: '总费用',
          position: 'right',
          axisLabel: {
            formatter: '¥{value}'
          }
        }
      ],
      series: [
        {
          name: '维修次数',
          type: 'bar',
          data: maintenanceCounts,
          itemStyle: {
            color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
              { offset: 0, color: '#83bff6' },
              { offset: 0.5, color: '#188df0' },
              { offset: 1, color: '#188df0' }
            ])
          },
          emphasis: {
            itemStyle: {
              color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
                { offset: 0, color: '#2378f7' },
                { offset: 0.7, color: '#2378f7' },
                { offset: 1, color: '#83bff6' }
              ])
            }
          }
        },
        {
          name: '总费用',
          type: 'line',
          yAxisIndex: 1,
          data: totalCosts,
          smooth: true,
          lineStyle: {
            color: '#f56c6c',
            width: 3
          },
          itemStyle: {
            color: '#f56c6c'
          }
        }
      ]
    };
    
    deviceChart.setOption(deviceOption);
  }
  
  if (timeChartRef.value) {
    timeChart = echarts.init(timeChartRef.value);
    
    const timeData = reportData.value.repairTimeAnalysis || [];
    const periods = timeData.map(item => item.period);
    const counts = timeData.map(item => item.maintenanceCount);
    const avgDays = timeData.map(item => item.averageRepairDays);
    
    const timeOption = {
      title: {
        text: '维修时间趋势',
        left: 'center',
        top: 10
      },
      tooltip: {
        trigger: 'axis',
        axisPointer: {
          type: 'cross'
        }
      },
      legend: {
        data: ['维修次数', '平均维修天数'],
        top: 30
      },
      grid: {
        left: '3%',
        right: '4%',
        bottom: '3%',
        top: '20%',
        containLabel: true
      },
      xAxis: {
        type: 'category',
        data: periods,
        axisLabel: {
          rotate: 45
        }
      },
      yAxis: [
        {
          type: 'value',
          name: '维修次数',
          position: 'left'
        },
        {
          type: 'value',
          name: '平均天数',
          position: 'right'
        }
      ],
      series: [
        {
          name: '维修次数',
          type: 'bar',
          data: counts,
          itemStyle: {
            color: '#67c23a'
          }
        },
        {
          name: '平均维修天数',
          type: 'line',
          yAxisIndex: 1,
          data: avgDays,
          smooth: true,
          lineStyle: {
            color: '#e6a23c',
            width: 3
          },
          itemStyle: {
            color: '#e6a23c'
          }
        }
      ]
    };
    
    timeChart.setOption(timeOption);
  }
};

const formatMoney = (amount: number) => {
  return amount.toFixed(2).replace(/\B(?=(\d{3})+(?!\d))/g, ',');
};

const getStatusTagType = (status: string) => {
  switch (status) {
    case 'REPORTED': return 'info';
    case 'IN_PROGRESS': return 'warning';
    case 'COMPLETED': return 'success';
    default: return 'info';
  }
};

const getPercentage = (value: number, total: number) => {
  return total > 0 ? Math.round((value / total) * 100) : 0;
};

const viewDeviceMaintenance = (deviceId: string) => {
  router.push(`/dashboard/maintenance?deviceId=${deviceId}`);
};

onMounted(() => {
  initDefaultDate();
  loadReport();
});

onUnmounted(() => {
  [statusChart, deviceChart, timeChart].forEach(chart => {
    if (chart) {
      chart.dispose();
    }
  });
});

window.addEventListener('resize', () => {
  [statusChart, deviceChart, timeChart].forEach(chart => {
    if (chart) {
      chart.resize();
    }
  });
});
</script>

<style scoped>
.maintenance-report-container {
  padding: 0;
}

.filter-card {
  margin-bottom: 20px;
}

.summary-row {
  margin-bottom: 20px;
}

.summary-card {
  height: 100px;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: all 0.3s ease;
  cursor: pointer;
}

.summary-card:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
}

.summary-item {
  text-align: center;
  width: 100%;
}

.summary-label {
  font-size: 14px;
  color: #909399;
  margin-bottom: 8px;
  font-weight: 500;
}

.summary-value {
  font-size: 24px;
  font-weight: bold;
  color: #303133;
}

.summary-value.total-cost {
  color: #f56c6c;
}

.chart-row {
  margin-bottom: 20px;
}

.detail-row {
  margin-bottom: 20px;
}

.table-card {
  height: 400px;
  display: flex;
  flex-direction: column;
}

.table-card :deep(.el-card__body) {
  flex: 1;
  display: flex;
  flex-direction: column;
}

.cost-cell {
  color: #f56c6c;
  font-weight: 600;
}

.avg-cost {
  color: #e6a23c;
  font-weight: 600;
}

.no-cost {
  color: #909399;
  font-style: italic;
}

.percentage-text {
  display: inline-block;
  margin-left: 10px;
  font-size: 12px;
  color: #606266;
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


@media (max-width: 1200px) {
  .summary-card {
    height: 90px;
  }
  
  .summary-value {
    font-size: 20px;
  }
}

@media (max-width: 992px) {
  .summary-row .el-col {
    margin-bottom: 10px;
  }
  
  .chart-row .el-col,
  .detail-row .el-col {
    margin-bottom: 20px;
  }
}
</style>