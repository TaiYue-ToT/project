<!-- views/dashboard/reports/BorrowReport.vue - 修正版 -->
<template>
  <div class="borrow-report-container">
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
        <el-col :span="6">
          <el-card class="summary-card">
            <div class="summary-item">
              <div class="summary-label">总借用记录</div>
              <div class="summary-value">{{ reportData.summary.totalBorrowRecords }}</div>
            </div>
          </el-card>
        </el-col>
        <el-col :span="6">
          <el-card class="summary-card">
            <div class="summary-item">
              <div class="summary-label">借用中</div>
              <div class="summary-value">{{ reportData.summary.borrowingRecords }}</div>
            </div>
          </el-card>
        </el-col>
        <el-col :span="6">
          <el-card class="summary-card">
            <div class="summary-item">
              <div class="summary-label">已归还</div>
              <div class="summary-value">{{ reportData.summary.returnedRecords }}</div>
            </div>
          </el-card>
        </el-col>
        <el-col :span="6">
          <el-card class="summary-card">
            <div class="summary-item">
              <div class="summary-label">准时归还率</div>
              <div class="summary-value">{{ reportData.summary.returnOnTimeRate.toFixed(2) }}%</div>
            </div>
          </el-card>
        </el-col>
      </el-row>

      <!-- 图表区域 -->
      <el-row :gutter="20" class="chart-row">
        <el-col :span="12">
          <el-card header="借用趋势">
            <div ref="trendChartRef" style="height: 300px;"></div>
          </el-card>
        </el-col>
        <el-col :span="12">
          <el-card header="设备借用排名">
            <div ref="deviceChartRef" style="height: 300px;"></div>
          </el-card>
        </el-col>
      </el-row>

      <!-- 数据表格区域 -->
      <el-row :gutter="20" class="table-row">
        <el-col :span="12">
          <el-card header="按设备统计">
            <el-table :data="reportData.borrowByDevices" height="300" v-loading="loading">
              <el-table-column prop="deviceName" label="设备名称" width="180" />
              <el-table-column prop="borrowCount" label="借用次数" width="100" />
              <el-table-column prop="overdueCount" label="超期次数" width="100" />
              <el-table-column label="超期率" width="100">
                <template #default="{ row }">
                  {{ row.borrowCount > 0 ? ((row.overdueCount / row.borrowCount) * 100).toFixed(2) + '%' : '0%' }}
                </template>
              </el-table-column>
            </el-table>
          </el-card>
        </el-col>
        
        <el-col :span="12">
          <el-card header="按用户统计">
            <el-table :data="reportData.borrowByUsers" height="300" v-loading="loading">
              <el-table-column prop="userName" label="用户姓名" width="150" />
              <el-table-column prop="borrowCount" label="借用次数" width="100" />
              <el-table-column prop="overdueCount" label="超期次数" width="100" />
              <el-table-column label="超期率" width="100">
                <template #default="{ row }">
                  {{ row.borrowCount > 0 ? ((row.overdueCount / row.borrowCount) * 100).toFixed(2) + '%' : '0%' }}
                </template>
              </el-table-column>
            </el-table>
          </el-card>
        </el-col>
      </el-row>

      <!-- 超期记录 -->
      <el-row class="overdue-row">
        <el-col :span="24">
          <el-card header="超期未还记录">
            <el-table :data="reportData.overdueRecords" v-loading="loading">
              <el-table-column prop="deviceName" label="设备名称" width="180" />
              <el-table-column prop="userName" label="借用人" width="150" />
              <el-table-column prop="expectedReturn" label="应归还日期" width="120">
                <template #default="{ row }">
                  {{ formatDate(row.expectedReturn) }}
                </template>
              </el-table-column>
              <el-table-column prop="overdueDays" label="超期天数" width="100">
                <template #default="{ row }">
                  <el-tag :type="row.overdueDays > 30 ? 'danger' : 'warning'">
                    {{ row.overdueDays }} 天
                  </el-tag>
                </template>
              </el-table-column>
              <el-table-column label="操作" width="120">
                <template #default="{ row }">
                  <el-button type="text" @click="viewRecordDetail(row.recordId)">
                    查看详情
                  </el-button>
                </template>
              </el-table-column>
            </el-table>
          </el-card>
        </el-col>
      </el-row>
    </div>

    <div v-else class="empty-state">
      <el-empty description="请选择时间范围生成报表">
        <el-button type="primary" @click="loadDefaultReport">生成最近30天报表</el-button>
      </el-empty>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, onUnmounted, nextTick } from 'vue';
import { useRouter } from 'vue-router';
import { ElMessage } from 'element-plus';
import { Search, Download, Refresh } from '@element-plus/icons-vue';
import * as echarts from 'echarts';
import { reportAPI, type BorrowReportData } from '@/api/reports';

const router = useRouter();

// 筛选表单
const filterForm = ref({
  startDate: '',
  endDate: '',
  period: 'month'
});

// 报表数据
const reportData = ref<BorrowReportData | null>(null);
const loading = ref(false);

// 图表引用
const trendChartRef = ref<HTMLElement>();
const deviceChartRef = ref<HTMLElement>();
let trendChart: echarts.ECharts | null = null;
let deviceChart: echarts.ECharts | null = null;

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
  try {
    const response = await reportAPI.getBorrowReport({
      startDate: filterForm.value.startDate,
      endDate: filterForm.value.endDate,
      period: filterForm.value.period
    });
    
    if (response.success && response.data) {
      reportData.value = response.data;
      await nextTick();
      initCharts();
    } else {
      ElMessage.error(response.message || '获取报表失败');
    }
  } catch (error) {
    console.error('加载报表失败:', error);
    ElMessage.error('加载报表失败');
  } finally {
    loading.value = false;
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
    const blob = await reportAPI.exportBorrowReportExcel({
      startDate: filterForm.value.startDate,
      endDate: filterForm.value.endDate,
      period: filterForm.value.period
    });
    
    const url = window.URL.createObjectURL(blob);
    const a = document.createElement('a');
    a.href = url;
    a.download = `借用记录报表_${filterForm.value.startDate}_${filterForm.value.endDate}.xlsx`;
    document.body.appendChild(a);
    a.click();
    window.URL.revokeObjectURL(url);
    document.body.removeChild(a);
    
    ElMessage.success('导出成功');
  } catch (error) {
    console.error('导出失败:', error);
    ElMessage.error('导出失败');
  }
};


const initCharts = () => {
  if (!reportData.value) return;

  if (trendChart) {
    trendChart.dispose();
    trendChart = null;
  }
  if (deviceChart) {
    deviceChart.dispose();
    deviceChart = null;
  }
  

  if (trendChartRef.value) {
    trendChart = echarts.init(trendChartRef.value);
    
    const trendOption = {
      title: {
        text: '借用趋势',
        left: 'center'
      },
      tooltip: {
        trigger: 'axis'
      },
      xAxis: {
        type: 'category',
        data: reportData.value.borrowTrends.map(item => item.period),
        axisLabel: {
          rotate: 45
        }
      },
      yAxis: {
        type: 'value',
        name: '借用次数'
      },
      series: [{
        name: '借用次数',
        type: 'line',
        data: reportData.value.borrowTrends.map(item => item.borrowCount),
        smooth: true,
        itemStyle: {
          color: '#409eff'
        },
        areaStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: 'rgba(64, 158, 255, 0.5)' },
            { offset: 1, color: 'rgba(64, 158, 255, 0.1)' }
          ])
        }
      }]
    };
    
    trendChart.setOption(trendOption);
  }
  
  if (deviceChartRef.value) {
    deviceChart = echarts.init(deviceChartRef.value);
    
    const deviceData = reportData.value.borrowByDevices.slice(0, 10);
    
    const deviceOption = {
      title: {
        text: '设备借用排名 Top 10',
        left: 'center'
      },
      tooltip: {
        trigger: 'axis',
        axisPointer: {
          type: 'shadow'
        }
      },
      xAxis: {
        type: 'category',
        data: deviceData.map(item => item.deviceName),
        axisLabel: {
          rotate: 45
        }
      },
      yAxis: {
        type: 'value',
        name: '借用次数'
      },
      series: [{
        name: '借用次数',
        type: 'bar',
        data: deviceData.map(item => item.borrowCount),
        itemStyle: {
          color: function(params: any) {
            const colorList = ['#67c23a', '#e6a23c', '#f56c6c', '#409eff', '#909399'];
            return colorList[params.dataIndex % colorList.length];
          }
        }
      }]
    };
    
    deviceChart.setOption(deviceOption);
  }
};

// 格式化日期
const formatDate = (dateString: string) => {
  return new Date(dateString).toLocaleDateString();
};

// 查看记录详情
const viewRecordDetail = (recordId: number) => {
  router.push(`/dashboard/borrow/records?recordId=${recordId}`);
};

// 组件挂载时加载默认报表
onMounted(() => {
  initDefaultDate();
  loadReport();
});

// 组件卸载时销毁图表
onUnmounted(() => {
  if (trendChart) {
    trendChart.dispose();
  }
  if (deviceChart) {
    deviceChart.dispose();
  }
});
</script>

<style scoped>
.borrow-report-container {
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
}

.summary-item {
  text-align: center;
}

.summary-label {
  font-size: 14px;
  color: #909399;
  margin-bottom: 8px;
}

.summary-value {
  font-size: 24px;
  font-weight: bold;
  color: #303133;
}

.chart-row {
  margin-bottom: 20px;
}

.table-row {
  margin-bottom: 20px;
}

.overdue-row {
  margin-bottom: 20px;
}

.empty-state {
  display: flex;
  justify-content: center;
  align-items: center;
  min-height: 400px;
  background: #fff;
  border-radius: 4px;
}
</style>