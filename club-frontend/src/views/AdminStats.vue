<template>
  <div class="admin-stats">
    <div class="page-title-bar">
      <h2>数据统计</h2>
      <span style="color:#909399;font-size:14px">系统运行数据概览</span>
    </div>

    <el-row :gutter="20">
      <el-col :span="6" v-for="card in statCards" :key="card.label">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-content">
            <div class="stat-icon" :style="{ background: card.color }">
              <el-icon :size="28" color="#fff"><component :is="card.icon" /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ stats[card.key] ?? 0 }}</div>
              <div class="stat-label">{{ card.label }}</div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20" style="margin-top: 20px">
      <el-col :span="14">
        <el-card>
          <template #header><span style="font-weight:600">活动状态分布</span></template>
          <div style="display:flex;justify-content:space-around;padding:20px 0">
            <div v-for="item in activityStats" :key="item.label" style="text-align:center">
              <div style="font-size:32px;font-weight:bold" :style="{ color: item.color }">{{ item.value }}</div>
              <div style="color:#909399;margin-top:8px">{{ item.label }}</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="10">
        <el-card>
          <template #header><span style="font-weight:600">系统概览</span></template>
          <el-descriptions :column="1" border size="small">
            <el-descriptions-item label="总用户数">{{ stats.totalUsers ?? 0 }}</el-descriptions-item>
            <el-descriptions-item label="总会员数">{{ stats.totalMembers ?? 0 }}</el-descriptions-item>
            <el-descriptions-item label="总场馆数">{{ stats.totalVenues ?? 0 }}</el-descriptions-item>
            <el-descriptions-item label="总活动数">{{ stats.totalActivities ?? 0 }}</el-descriptions-item>
            <el-descriptions-item label="今日签到">{{ stats.todayCheckins ?? 0 }}</el-descriptions-item>
            <el-descriptions-item label="本月新会员">{{ stats.newMembersThisMonth ?? 0 }}</el-descriptions-item>
          </el-descriptions>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { UserFilled, Select, Tickets, OfficeBuilding, Calendar } from '@element-plus/icons-vue'
import { adminApi } from '@/api/admin'

const stats = reactive({})

const statCards = [
  { key: 'totalMembers', label: '总会员数', icon: 'UserFilled', color: '#409eff' },
  { key: 'todayCheckins', label: '今日签到', icon: 'Select', color: '#67c23a' },
  { key: 'ongoingActivities', label: '进行中活动', icon: 'Tickets', color: '#e6a23c' },
  { key: 'totalVenues', label: '场馆数量', icon: 'OfficeBuilding', color: '#f56c6c' }
]

const activityStats = ref([
  { label: '即将开始', value: 0, color: '#409eff' },
  { label: '进行中', value: 0, color: '#67c23a' },
  { label: '已结束', value: 0, color: '#909399' }
])

onMounted(async () => {
  try {
    const res = await adminApi.getStats()
    Object.assign(stats, res)
    activityStats.value[0].value = res.upcomingActivities || 0
    activityStats.value[1].value = res.ongoingActivities || 0
    activityStats.value[2].value = (res.totalActivities || 0) - (res.upcomingActivities || 0) - (res.ongoingActivities || 0)
  } catch { /* ignore */ }
})
</script>

<style scoped>
.stat-card :deep(.el-card__body) { padding: 20px; }
.stat-content { display: flex; align-items: center; gap: 16px; }
.stat-icon { width: 60px; height: 60px; border-radius: 12px; display: flex; align-items: center; justify-content: center; flex-shrink: 0; }
.stat-value { font-size: 28px; font-weight: bold; color: #303133; }
.stat-label { font-size: 14px; color: #909399; margin-top: 4px; }
</style>
