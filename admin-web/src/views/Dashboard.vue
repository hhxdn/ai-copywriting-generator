<template>
  <div class="dashboard">
    <el-row :gutter="20">
      <el-col :span="6">
        <el-card>
          <div class="stat-card">
      <div class="stat-icon" style="background: #409eff">
              <el-icon><User /></el-icon>
            </div>
            <div class="stat-content">
              <div class="stat-title">总用户数</div>
              <div class="stat-value">{{ stats.totalUsers }}</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card>
          <div class="stat-card">
         <div class="stat-icon" style="background: #67c23a">
      <el-icon><Tickets /></el-icon>
         </div>
        <div class="stat-content">
              <div class="stat-title">今日生成</div>
            <div class="stat-value">{{ stats.todayGeneration }}</div>
         </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card>
          <div class="stat-card">
            <div class="stat-icon" style="background: #e6a23c">
              <el-icon><Money /></el-icon>
            </div>
            <div class="stat-content">
              <div class="stat-title">今日收入</div>
           <div class="stat-value">¥{{ stats.todayIncome }}</div>
            </div>
          </div>
     </el-card>
      </el-col>
      <el-col :span="6">
        <el-card>
          <div class="stat-card">
          <div class="stat-icon" style="background: #f56c6c">
              <el-icon><TrendCharts /></el-icon>
            </div>
          <div class="stat-content">
           <div class="stat-title">付费用户</div>
              <div class="stat-value">{{ stats.vipUsers }}</div>
            </div>
        </div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20" style="margin-top: 20px">
      <el-col :span="12">
      <el-card>
          <template #header>
          <span>生成趋势</span>
          </template>
       <div ref="chartRef" style="height: 300px"></div>
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card>
          <template #header>
            <span>收入趋势</span>
          </template>
          <div ref="incomeChartRef" style="height: 300px"></div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import * as echarts from 'echarts'

const stats = ref({
  totalUsers: 1250,
  todayGeneration: 3420,
  todayIncome: 1580,
  vipUsers: 125
})

const chartRef = ref()
const incomeChartRef = ref()

onMounted(() => {
  initChart()
  initIncomeChart()
})

const initChart = () => {
  const chart = echarts.init(chartRef.value)
  chart.setOption({
    xAxis: {
    type: 'category',
      data: ['周一', '周二', '周三', '周四', '周五', '周六', '周日']
    },
    yAxis: {
      type: 'value'
    },
    series: [{
      data: [820, 932, 901, 934, 1290, 1330, 1320],
      type: 'line',
      smooth: true
    }]
  })
}

const initIncomeChart = () => {
  const chart = echarts.init(incomeChartRef.value)
  chart.setOption({
    xAxis: {
      type: 'category',
      data: ['周一', '周二', '周三', '周四', '周五', '周六', '周日']
    },
    yAxis: {
      type: 'value'
    },
    series: [{
      data: [1200, 1500, 1800, 2100, 2400, 2700, 3000],
      type: 'bar'
    }]
  })
}
</script>

<style scoped>
.stat-card {
  display: flex;
  align-items: center;
}

.stat-icon {
  width: 60px;
  height: 60px;
  border-radius: 8px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 28px;
  color: #fff;
  margin-right: 15px;
}

.stat-content {
  flex: 1;
}

.stat-title {
  font-size: 14px;
  color: #909399;
  margin-bottom: 8px;
}

.stat-value {
  font-size: 24px;
  font-weight: bold;
  color: #303133;
}
</style>
