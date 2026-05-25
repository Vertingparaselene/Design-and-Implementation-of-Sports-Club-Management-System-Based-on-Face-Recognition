<template>
  <div class="recommend-page">
    <div class="page-title-bar">
      <h2>智能推荐</h2>
      <span style="color:#909399;font-size:14px">基于会员身体数据，AI智能推荐运动方案</span>
    </div>

    <!-- 会员选择 -->
    <el-card class="page-card" style="margin-bottom:20px">
      <div style="display:flex;align-items:center;gap:16px">
        <span style="font-weight:600;white-space:nowrap">选择会员：</span>
        <el-select v-model="selectedMemberId" placeholder="请选择会员" filterable style="width:320px" @change="loadRecommend">
          <el-option v-for="m in members" :key="m.id" :label="`${m.memberNo} - ${m.realName || m.id}`" :value="m.id" />
        </el-select>
        <el-button type="primary" @click="loadRecommend" :loading="loading">智能分析</el-button>
      </div>
    </el-card>

    <div v-if="data">
      <!-- 会员画像 -->
      <el-card class="page-card" style="margin-bottom:20px">
        <template #header><span class="card-title">会员画像</span></template>
        <el-descriptions :column="4" border size="small">
          <el-descriptions-item label="姓名">{{ data.member?.realName || '-' }}</el-descriptions-item>
          <el-descriptions-item label="年龄">{{ data.age }}岁</el-descriptions-item>
          <el-descriptions-item label="BMI">{{ data.bmi }}
            <el-tag size="small" :type="bmiColor(data.bmiLevel)">{{ data.bmiLevel }}</el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="健身目标">{{ data.member?.fitnessGoal || '未设定' }}</el-descriptions-item>
          <el-descriptions-item label="身高">{{ data.member?.height || '-' }}cm</el-descriptions-item>
          <el-descriptions-item label="体重">{{ data.member?.weight || '-' }}kg</el-descriptions-item>
          <el-descriptions-item label="性别">{{ data.member?.gender || '-' }}</el-descriptions-item>
          <el-descriptions-item label="会员类型">{{ typeLabel(data.member?.membershipType) }}</el-descriptions-item>
        </el-descriptions>
      </el-card>

      <!-- 场馆推荐 -->
      <el-row :gutter="20" style="margin-bottom:20px">
        <el-col :span="16">
          <el-card class="page-card">
            <template #header><span class="card-title">🏟️ 场馆推荐</span></template>
            <el-tooltip v-for="v in data.venueRecommendations" :key="v.venue.id" effect="dark" placement="right">
              <template #content>
                <div style="line-height:1.8">
                  <div><strong>{{ v.venue.name }}</strong></div>
                  <div>运动类型：{{ v.venue.sportType }}</div>
                  <div>位置：{{ v.venue.location || '-' }}</div>
                  <div>容纳：{{ v.venue.capacity || '-' }}人</div>
                  <div>状态：{{ v.venue.status === 1 ? '正常运营' : '维护中' }}</div>
                </div>
              </template>
              <div class="venue-rec-item" @click="viewVenue(v.venue.id)" style="cursor:pointer">
                <div class="rec-header">
                  <span class="rec-name">{{ v.venue.name }}</span>
                  <el-progress :percentage="v.score" :color="scoreColor(v.score)" :stroke-width="8" style="width:120px" />
                  <span style="color:#409eff;font-weight:bold">{{ v.score }}分</span>
                </div>
                <p class="rec-reason">{{ v.reason }}</p>
              </div>
            </el-tooltip>
          </el-card>
        </el-col>
        <el-col :span="8">
          <el-card class="page-card">
            <template #header><span class="card-title">💡 运动策略</span></template>
            <div v-for="(s, idx) in data.strategies" :key="idx" class="strategy-item">
              <el-icon :size="20" color="#409eff"><component :is="s.icon || 'Star'" /></el-icon>
              <div>
                <div class="strategy-title">{{ s.title }}</div>
                <div class="strategy-content">{{ s.content }}</div>
              </div>
            </div>
          </el-card>
        </el-col>
      </el-row>

      <!-- 推荐课程 & 当前活动 -->
      <el-row :gutter="20">
        <el-col :span="12">
          <el-card class="page-card">
            <template #header><span class="card-title">📋 推荐课程</span></template>
            <el-table :data="data.activityRecommendations" size="small" stripe>
              <el-table-column prop="name" label="活动名称" />
              <el-table-column label="运动类型" width="100">
                <template #default="{ row }"><el-tag size="small">{{ row.sportType }}</el-tag></template>
              </el-table-column>
              <el-table-column prop="startTime" label="时间" width="160" />
              <el-table-column label="操作" width="80">
                <template #default="{ row }">
                  <el-button size="small" type="primary" link @click="$router.push('/activities')">报名</el-button>
                </template>
              </el-table-column>
            </el-table>
          </el-card>
        </el-col>
        <el-col :span="12">
          <el-card class="page-card">
            <template #header><span class="card-title">🕐 当前进行中</span></template>
            <div v-if="data.ongoingActivities?.length" class="ongoing-list">
              <div v-for="act in data.ongoingActivities" :key="act.id" class="ongoing-item">
                <div>
                  <div class="ongoing-name">{{ act.name }}</div>
                  <div class="ongoing-time">{{ act.startTime }} ~ {{ act.endTime }}</div>
                </div>
                <el-tag :type="act.sportType === 'SWIMMING' ? 'primary' : act.sportType === 'YOGA' ? 'success' : 'warning'" size="small">{{ act.sportType }}</el-tag>
              </div>
            </div>
            <el-empty v-else description="暂无进行中的活动" :image-size="60" />
          </el-card>
        </el-col>
      </el-row>
    </div>

    <el-empty v-else description="请选择会员并点击智能分析" :image-size="100" />
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { list as listMembers } from '@/api/member'
import request from '@/api/request'

const router = useRouter()
const members = ref([])
const selectedMemberId = ref(null)
const loading = ref(false)
const data = ref(null)

const bmiColor = (l) => ({ '标准': 'success', '偏瘦': 'warning', '偏胖': 'warning', '肥胖': 'danger' }[l] || 'info')
const scoreColor = (s) => s >= 80 ? '#67c23a' : s >= 60 ? '#e6a23c' : '#f56c6c'
const typeLabel = (t) => ({ MONTHLY: '月卡', QUARTERLY: '季卡', YEARLY: '年卡', LIFETIME: '终身' }[t] || t)

onMounted(async () => {
  try {
    const res = await listMembers({ page: 1, size: 100 })
    members.value = res?.content || res?.records || []
  } catch { /* ignore */ }
})

const loadRecommend = async () => {
  if (!selectedMemberId.value) return
  loading.value = true
  try {
    const res = await request.get(`/recommend/${selectedMemberId.value}`)
    data.value = res
  } finally { loading.value = false }
}

const viewVenue = (venueId) => router.push({ path: '/venues', query: { venue: venueId } })
</script>

<style scoped>
.recommend-page { max-width: 1400px; }
.card-title { font-size: 15px; font-weight: 600; }
.venue-rec-item { padding: 12px 0; border-bottom: 1px solid #f0f0f0; }
.venue-rec-item:last-child { border-bottom: none; }
.rec-header { display: flex; align-items: center; gap: 12px; margin-bottom: 6px; }
.rec-name { font-weight: 600; min-width: 120px; }
.rec-reason { font-size: 13px; color: #909399; margin: 0; }
.strategy-item { display: flex; gap: 10px; padding: 10px 0; border-bottom: 1px solid #f0f0f0; }
.strategy-item:last-child { border-bottom: none; }
.strategy-title { font-weight: 600; font-size: 14px; margin-bottom: 4px; }
.strategy-content { font-size: 12px; color: #606266; line-height: 1.6; }
.ongoing-item { display: flex; justify-content: space-between; align-items: center; padding: 10px 0; border-bottom: 1px solid #f0f0f0; }
.ongoing-item:last-child { border-bottom: none; }
.ongoing-name { font-weight: 500; }
.ongoing-time { font-size: 12px; color: #909399; margin-top: 2px; }
</style>
