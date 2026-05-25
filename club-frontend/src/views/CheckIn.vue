<template>
  <div class="checkin-page">
    <div class="page-title-bar">
      <h2>人脸签到</h2>
      <span style="color:#909399;font-size:14px">通过摄像头采集人脸，自动识别会员并完成签到</span>
    </div>

    <el-row :gutter="20">
      <!-- Face Camera Section -->
      <el-col :span="14">
        <el-card class="checkin-card">
          <template #header>
            <div class="card-header">
              <span class="card-title">
                <el-icon><Camera /></el-icon>
                人脸签到
              </span>
            </div>
          </template>

          <div class="checkin-body">
            <!-- Feature Description -->
            <el-alert
              title="人脸识别签到系统"
              type="info"
              :closable="false"
              show-icon
              class="info-alert"
            >
              <template #default>
                <p>通过摄像头采集人脸图像，与系统中已注册的会员人脸进行比对，识别成功后自动完成签到。</p>
                <p style="margin-top:4px">确保光线充足、面部正对摄像头，以获得最佳识别效果。</p>
              </template>
            </el-alert>

            <!-- Camera Component -->
            <div class="camera-area">
              <FaceCamera
                ref="faceCameraRef"
                :disabled="checkingIn"
                @captured="handleCaptured"
              />
            </div>

            <!-- 可视化识别结果 -->
            <div v-if="checkinResult" class="checkin-result">
              <div v-if="checkinResult.success" class="success-result">
                <FaceResultCard
                  :imageBase64="capturedImage"
                  :confidence="checkinResult.confidence || 0"
                  :distance="checkinResult.distance || 0"
                  :stage="checkinResult.stage || 1"
                />
                <div class="result-info">
                  <el-tag type="success" size="large" effect="dark">签到成功</el-tag>
                  <span class="member-badge">会员编号: {{ checkinResult.memberNo }}</span>
                  <span class="time-text">{{ checkinResult.checkinTime }}</span>
                  <span class="engine-text" v-if="checkinResult.engine">引擎: {{ checkinResult.engine }}</span>
                </div>
                <el-button type="primary" style="margin-top:12px;width:100%" @click="resetCheckIn">继续签到</el-button>
              </div>

              <div v-else class="fail-result">
                <el-result icon="error" title="签到失败"
                  :sub-title="checkinResult.message || '未能识别出会员身份，请重试'">
                  <template #extra>
                    <el-button type="primary" @click="resetCheckIn">重新签到</el-button>
                    <el-button @click="$router.push('/face-register')">人脸注册</el-button>
                  </template>
                </el-result>
              </div>
            </div>

            <!-- Submit Button -->
            <div v-if="capturedImage && !checkinResult" class="submit-area">
              <el-button
                type="primary"
                size="large"
                :loading="checkingIn"
                @click="submitCheckIn"
              >
                <el-icon><Select /></el-icon>
                {{ checkingIn ? '识别中...' : '确认签到' }}
              </el-button>
              <el-button size="large" @click="resetCheckIn">
                重拍
              </el-button>
            </div>
          </div>
        </el-card>
      </el-col>

      <!-- Today's Check-in Records -->
      <el-col :span="10">
        <el-card class="records-card">
          <template #header>
            <div class="card-header">
              <span class="card-title">今日签到记录</span>
              <el-tag type="success" size="small">共 {{ todayRecords.length }} 人</el-tag>
            </div>
          </template>

          <div v-if="todayRecords.length > 0" class="records-list">
            <div
              v-for="(record, index) in todayRecords"
              :key="index"
              class="record-item"
            >
              <div class="record-avatar">
                <el-avatar :size="36" icon="UserFilled" />
              </div>
              <div class="record-info">
                <div class="record-name">{{ record.memberName }}</div>
                <div class="record-time">{{ record.checkinTime }}</div>
              </div>
              <el-tag type="success" size="small">已签到</el-tag>
            </div>
          </div>
          <div v-else class="empty-tip">
            <el-empty description="暂无签到记录" :image-size="80" />
          </div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { Camera, Select } from '@element-plus/icons-vue'
import FaceCamera from '../components/FaceCamera.vue'
import FaceResultCard from '../components/FaceResultCard.vue'
import { checkIn, getTodayRecords } from '../api/checkin'

const faceCameraRef = ref(null)
const capturedImage = ref(null)
const checkingIn = ref(false)
const checkinResult = ref(null)
const todayRecords = ref([])

const handleCaptured = (imageData) => {
  capturedImage.value = imageData
  checkinResult.value = null
}

const submitCheckIn = async () => {
  if (!capturedImage.value) {
    ElMessage.warning('请先拍照')
    return
  }

  checkingIn.value = true
  try {
    const result = await checkIn({ imageBase64: capturedImage.value })
    checkinResult.value = {
      success: true,
      ...result
    }
    ElMessage.success('签到成功')
    loadTodayRecords()
  } catch (error) {
    checkinResult.value = {
      success: false,
      message: error.message || '签到失败，请重试'
    }
  } finally {
    checkingIn.value = false
  }
}

const resetCheckIn = () => {
  capturedImage.value = null
  checkinResult.value = null
}

const loadTodayRecords = async () => {
  try {
    const data = await getTodayRecords()
    todayRecords.value = Array.isArray(data) ? data : (data?.records || [])
  } catch (error) {
    console.error('加载签到记录失败:', error)
    todayRecords.value = []
  }
}

onMounted(() => {
  loadTodayRecords()
})
</script>

<style scoped>
.checkin-page {
  max-width: 1400px;
}

.checkin-card,
.records-card {
  border-radius: 8px;
}

.checkin-card :deep(.el-card__header),
.records-card :deep(.el-card__header) {
  padding: 16px 20px;
  border-bottom: 1px solid #ebeef5;
}

.card-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.card-title {
  font-size: 16px;
  font-weight: 600;
  color: #303133;
  display: flex;
  align-items: center;
  gap: 8px;
}

.checkin-body {
  padding: 0;
}

.info-alert {
  margin-bottom: 20px;
  border-radius: 8px;
}

.info-alert p {
  margin: 0;
  font-size: 13px;
  line-height: 1.6;
}

.camera-area {
  display: flex;
  justify-content: center;
  margin-bottom: 20px;
}

.checkin-result {
  margin-top: 20px;
}
.success-result {
  display: flex;
  flex-direction: column;
  align-items: center;
}
.result-info {
  display: flex;
  flex-wrap: wrap;
  justify-content: center;
  align-items: center;
  gap: 12px;
  margin-top: 16px;
}
.member-badge {
  font-size: 15px;
  font-weight: 600;
  color: #303133;
}
.time-text {
  font-size: 13px;
  color: #909399;
}
.engine-text {
  font-size: 12px;
  color: #409eff;
  background: #ecf5ff;
  padding: 2px 10px;
  border-radius: 10px;
}

.submit-area {
  display: flex;
  justify-content: center;
  gap: 16px;
  margin-top: 20px;
}

.records-card {
  height: fit-content;
  max-height: calc(100vh - 120px);
  overflow-y: auto;
}

.records-list {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.record-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 10px 8px;
  border-radius: 8px;
  transition: background 0.2s;
}

.record-item:hover {
  background: #f5f7fa;
}

.record-info {
  flex: 1;
  min-width: 0;
}

.record-name {
  font-size: 14px;
  font-weight: 500;
  color: #303133;
}

.record-time {
  font-size: 12px;
  color: #909399;
  margin-top: 2px;
}

.empty-tip {
  padding: 20px 0;
}
</style>
