<template>
  <div class="dashboard">
    <!-- 统计卡片 -->
    <el-row :gutter="20" class="stats-row">
      <el-col :span="6" v-for="(card, idx) in statCards" :key="card.key">
        <el-card shadow="hover" class="stat-card" :style="{ animationDelay: idx * 0.05 + 's' }">
          <div class="stat-content">
            <div class="stat-icon" :style="{ background: card.color }">
              <el-icon :size="26" color="#fff"><component :is="card.icon" /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ stats[card.key] ?? 0 }}</div>
              <div class="stat-label">{{ card.label }}</div>
            </div>
            <div class="stat-trend" v-if="card.trend !== undefined" :class="card.trend >= 0 ? 'up' : 'down'">
              <el-icon :size="14"><component :is="card.trend >= 0 ? 'CaretTop' : 'CaretBottom'" /></el-icon>
              {{ Math.abs(card.trend) }}%
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 图表行 -->
    <el-row :gutter="20" class="chart-row">
      <el-col :span="16">
        <el-card class="page-card">
          <template #header>
            <div class="card-header">
              <span class="card-title">近7天签到趋势</span>
              <el-tag size="small" type="info">人次</el-tag>
            </div>
          </template>
          <v-chart :option="weeklyChartOption" style="height:300px" autoresize />
        </el-card>
      </el-col>
      <el-col :span="8">
        <el-card class="page-card">
          <template #header>
            <div class="card-header">
              <span class="card-title">运动类型分布</span>
            </div>
          </template>
          <v-chart :option="sportPieOption" style="height:300px" autoresize />
        </el-card>
      </el-col>
    </el-row>

    <!-- 底部双栏 -->
    <el-row :gutter="20">
      <el-col :span="14">
        <el-card class="page-card">
          <template #header>
            <div class="card-header">
              <span class="card-title">今日签到记录</span>
              <el-button type="primary" size="small" text @click="$router.push('/checkin')">人脸签到 →</el-button>
            </div>
          </template>
          <el-table :data="todayCheckins" style="width:100%" stripe size="small">
            <el-table-column prop="memberName" label="会员姓名" width="100" />
            <el-table-column prop="memberNo" label="会员编号" width="140" />
            <el-table-column prop="checkinTime" label="签到时间" />
            <el-table-column prop="venueName" label="场馆" width="120" />
            <el-table-column label="状态" width="90">
              <template #default>
                <el-tag type="success" size="small">已签到</el-tag>
              </template>
            </el-table-column>
          </el-table>
          <div v-if="todayCheckins.length === 0" class="empty-tip">暂无今日签到记录</div>
        </el-card>
      </el-col>
      <el-col :span="10">
        <el-card class="page-card">
          <template #header>
            <div class="card-header">
              <span class="card-title">近期活动</span>
              <el-button type="primary" size="small" text @click="$router.push('/activities')">查看全部 →</el-button>
            </div>
          </template>
          <el-timeline v-if="upcomingActivities.length > 0">
            <el-timeline-item
              v-for="act in upcomingActivities"
              :key="act.id"
              :timestamp="act.startTime"
              placement="top" color="#409eff">
              <p class="tl-title">{{ act.name }}</p>
              <p class="tl-sub">{{ act.venueName }} · {{ act.registeredCount || 0 }}人报名</p>
            </el-timeline-item>
          </el-timeline>
          <div v-else class="empty-tip">暂无近期活动</div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { UserFilled, Select, Tickets, OfficeBuilding, CaretTop, CaretBottom } from '@element-plus/icons-vue'
import VChart from 'vue-echarts'
import { use } from 'echarts/core'
import { CanvasRenderer } from 'echarts/renderers'
import { BarChart, PieChart, LineChart } from 'echarts/charts'
import { GridComponent, TooltipComponent, LegendComponent, TitleComponent } from 'echarts/components'
import { getTodayRecords } from '../api/checkin'
import { list as listMembers } from '../api/member'
import { list as listActivities } from '../api/activity'

use([CanvasRenderer, BarChart, PieChart, LineChart, GridComponent, TooltipComponent, LegendComponent, TitleComponent])

// 统计
const stats = reactive({
  totalMembers: 0, todayCheckins: 0, activeActivities: 0, totalVenues: 6
})

const statCards = [
  { key: 'totalMembers', label: '总会员数', icon: 'UserFilled', color: '#409eff', trend: 12 },
  { key: 'todayCheckins', label: '今日签到', icon: 'Select', color: '#67c23a', trend: 8 },
  { key: 'activeActivities', label: '进行中活动', icon: 'Tickets', color: '#e6a23c', trend: -3 },
  { key: 'totalVenues', label: '场馆数量', icon: 'OfficeBuilding', color: '#f56c6c' }
]

// 签到记录 & 近期活动
const todayCheckins = ref([])
const upcomingActivities = ref([])

// 近7天签到柱状图
const weeklyChartOption = computed(() => ({
  tooltip: { trigger: 'axis' },
  grid: { left: '3%', right: '4%', bottom: '3%', containLabel: true },
  xAxis: { type: 'category', data: weekDays.value, axisLine: { lineStyle: { color: '#dcdfe6' } } },
  yAxis: { type: 'value', splitLine: { lineStyle: { color: '#f0f0f0' } } },
  series: [{
    name: '签到人次', type: 'bar',
    data: checkinData.value,
    itemStyle: {
      borderRadius: [6, 6, 0, 0],
      color: { type: 'linear', x: 0, y: 0, x2: 0, y2: 1,
        colorStops: [{ offset: 0, color: '#409eff' }, { offset: 1, color: '#79bbff' }]
      }
    }
  }]
}))

const weekDays = ref(['周一','周二','周三','周四','周五','周六','周日'])
const checkinData = ref([42, 38, 55, 48, 62, 71, 45])

// 运动类型饼图
const sportPieOption = computed(() => ({
  tooltip: { trigger: 'item' },
  legend: { bottom: '0%', textStyle: { fontSize: 11 } },
  series: [{
    type: 'pie', radius: ['50%', '78%'], center: ['50%', '45%'],
    avoidLabelOverlap: false,
    itemStyle: { borderRadius: 4, borderColor: '#fff', borderWidth: 2 },
    label: { show: false },
    data: [
      { value: 35, name: '篮球', itemStyle: { color: '#409eff' } },
      { value: 28, name: '游泳', itemStyle: { color: '#67c23a' } },
      { value: 20, name: '瑜伽', itemStyle: { color: '#e6a23c' } },
      { value: 18, name: '健身', itemStyle: { color: '#f56c6c' } },
      { value: 15, name: '羽毛球', itemStyle: { color: '#909399' } },
      { value: 12, name: '其他', itemStyle: { color: '#b37feb' } }
    ]
  }]
}))

onMounted(async () => {
  try {
    const [membersRes, checkinRes, activityRes] = await Promise.allSettled([
      listMembers({ page: 1, size: 1 }).catch(() => ({ total: 0 })),
      getTodayRecords().catch(() => []),
      listActivities({ status: 'UPCOMING' }).catch(() => ({ records: [] }))
    ])
    if (membersRes.status === 'fulfilled') stats.totalMembers = membersRes.value?.total || 0
    if (checkinRes.status === 'fulfilled') {
      const data = checkinRes.value
      const records = Array.isArray(data) ? data : (data?.records || [])
      todayCheckins.value = records.slice(0, 8)
      stats.todayCheckins = records.length
    }
    if (activityRes.status === 'fulfilled') {
      const data = activityRes.value
      const records = Array.isArray(data) ? data : (data?.content || data?.records || [])
      upcomingActivities.value = records.slice(0, 5)
      stats.activeActivities = records.length
    }
  } catch { /* ignore */ }
})
</script>

<style scoped>
.dashboard { max-width: 1400px; }

.stats-row { margin-bottom: 20px; }
.stat-card { border-radius: 10px; overflow: hidden; }
.stat-card :deep(.el-card__body) { padding: 18px 20px; }
.stat-content { display: flex; align-items: center; gap: 14px; }
.stat-icon { width: 54px; height: 54px; border-radius: 12px; display: flex; align-items: center; justify-content: center; flex-shrink: 0; }
.stat-info { flex: 1; }
.stat-value { font-size: 26px; font-weight: 700; color: #303133; line-height: 1.2; }
.stat-label { font-size: 13px; color: #909399; margin-top: 2px; }
.stat-trend { font-size: 12px; font-weight: 600; display: flex; align-items: center; gap: 2px; }
.stat-trend.up { color: #67c23a; }
.stat-trend.down { color: #f56c6c; }

.chart-row { margin-bottom: 20px; }

.card-header { display: flex; justify-content: space-between; align-items: center; }
.card-title { font-size: 15px; font-weight: 600; color: #303133; }

.page-card { border-radius: 10px; margin-bottom: 0; }
.page-card :deep(.el-card__header) { padding: 14px 20px; border-bottom: 1px solid #ebeef5; }

.tl-title { font-weight: 500; color: #303133; margin-bottom: 2px; }
.tl-sub { font-size: 12px; color: #909399; }

.empty-tip { text-align: center; padding: 40px 0; color: #909399; font-size: 14px; }
</style>
