<template>
  <div class="face-register">
    <div class="page-title-bar">
      <h2>人脸注册</h2>
      <span style="color:#909399;font-size:14px">为会员注册人脸信息，用于后续签到识别</span>
    </div>

    <el-row :gutter="20">
      <!-- Face Registration Section -->
      <el-col :span="14">
        <el-card class="register-card">
          <template #header>
            <div class="card-header">
              <span class="card-title">
                <el-icon><PictureFilled /></el-icon>
                人脸信息注册
              </span>
            </div>
          </template>

          <div class="register-body">
            <!-- Member Selection -->
            <div class="member-select-area">
              <el-form :inline="true">
                <el-form-item label="选择会员">
                  <el-select
                    v-model="selectedMemberId"
                    placeholder="请选择要注册人脸的会员"
                    filterable
                    style="width: 320px"
                    :disabled="registering"
                  >
                    <el-option
                      v-for="m in members"
                      :key="m.id"
                      :label="`${m.memberNo || ''} - ${m.name || m.realName || ''}`"
                      :value="m.id"
                    >
                      <span style="float: left">{{ m.memberNo || m.id }}</span>
                      <span style="float: right; color: #8492a6; font-size: 13px">
                        {{ m.name || m.realName }}
                      </span>
                    </el-option>
                  </el-select>
                </el-form-item>

                <el-form-item v-if="selectedMember" label="会员状态">
                  <el-tag v-if="selectedMember.faceRegistered" type="success" size="small">
                    已注册
                  </el-tag>
                  <el-tag v-else type="info" size="small">
                    未注册
                  </el-tag>
                </el-form-item>
              </el-form>
            </div>

            <!-- Instructions -->
            <el-alert
              title="人脸注册须知"
              type="warning"
              :closable="false"
              show-icon
              class="info-alert"
            >
              <template #default>
                <ol style="margin: 0; padding-left: 20px; line-height: 1.8;">
                  <li>请确保拍摄环境光线充足</li>
                  <li>正面对准摄像头，保持面部清晰可见</li>
                  <li>请勿佩戴墨镜、口罩等遮挡面部的物品</li>
                  <li>每位会员只需注册一次人脸信息</li>
                  <li>如已注册过人脸，重新注册将覆盖之前的信息</li>
                </ol>
              </template>
            </el-alert>

            <!-- Camera Component -->
            <div class="camera-area">
              <FaceCamera
                ref="faceCameraRef"
                :disabled="registering || !selectedMemberId"
                @captured="handleCaptured"
              />
            </div>

            <!-- Registration Result -->
            <div v-if="registerResult" class="register-result">
              <el-result
                v-if="registerResult.success"
                icon="success"
                title="人脸注册成功"
                :sub-title="registerResult.message"
              >
                <template #extra>
                  <el-button type="primary" @click="resetRegister">
                    继续注册
                  </el-button>
                </template>
              </el-result>

              <el-result
                v-else
                icon="error"
                title="注册失败"
                :sub-title="registerResult.message || '人脸注册失败，请重试'"
              >
                <template #extra>
                  <el-button type="primary" @click="resetRegister">
                    重新注册
                  </el-button>
                </template>
              </el-result>
            </div>

            <!-- Submit Button -->
            <div v-if="capturedImage && selectedMemberId && !registerResult" class="submit-area">
              <el-button
                type="primary"
                size="large"
                :loading="registering"
                @click="submitRegister"
              >
                <el-icon><Upload /></el-icon>
                {{ registering ? '注册中...' : '确认注册' }}
              </el-button>
              <el-button size="large" @click="resetRegister">
                重拍
              </el-button>
            </div>
          </div>
        </el-card>
      </el-col>

      <!-- Registered Members List -->
      <el-col :span="10">
        <el-card class="members-card">
          <template #header>
            <div class="card-header">
              <span class="card-title">已注册人脸会员</span>
              <el-tag type="success" size="small">
                共 {{ registeredMembers.length }} 人
              </el-tag>
            </div>
          </template>

          <div v-if="registeredMembers.length > 0" class="registered-list">
            <div
              v-for="member in registeredMembers"
              :key="member.id"
              class="registered-item"
            >
              <div class="registered-avatar">
                <el-avatar :size="36" icon="UserFilled" />
              </div>
              <div class="registered-info">
                <div class="registered-name">{{ member.name || member.realName }}</div>
                <div class="registered-no">{{ member.memberNo }}</div>
              </div>
              <el-popconfirm
                title="确定删除该会员的人脸信息吗？"
                confirm-button-text="确定"
                cancel-button-text="取消"
                @confirm="handleDeleteFace(member)"
              >
                <template #reference>
                  <el-button type="danger" link size="small">
                    <el-icon><Delete /></el-icon>
                  </el-button>
                </template>
              </el-popconfirm>
            </div>
          </div>
          <div v-else class="empty-tip">
            <el-empty description="暂无会员注册人脸" :image-size="80" />
          </div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { PictureFilled, Upload, Delete } from '@element-plus/icons-vue'
import FaceCamera from '../components/FaceCamera.vue'
import { list as listMembers } from '../api/member'
import { registerFace, deleteFace as removeFace } from '../api/face'

const faceCameraRef = ref(null)
const selectedMemberId = ref(null)
const members = ref([])
const capturedImage = ref(null)
const registering = ref(false)
const registerResult = ref(null)

const selectedMember = computed(() => {
  return members.value.find(m => m.id === selectedMemberId.value)
})

const registeredMembers = computed(() => {
  return members.value.filter(m => m.faceRegistered)
})

const loadMembers = async () => {
  try {
    const res = await listMembers({ page: 1, size: 1000 })
    members.value = Array.isArray(res) ? res : (res?.content || res?.records || [])
  } catch (error) {
    console.error('加载会员列表失败:', error)
    members.value = []
  }
}

const handleCaptured = (imageData) => {
  capturedImage.value = imageData
  registerResult.value = null
}

const submitRegister = async () => {
  if (!capturedImage.value) {
    ElMessage.warning('请先拍照')
    return
  }
  if (!selectedMemberId.value) {
    ElMessage.warning('请先选择会员')
    return
  }

  registering.value = true
  try {
    await registerFace({
      memberId: selectedMemberId.value,
      imageBase64: capturedImage.value
    })
    registerResult.value = {
      success: true,
      message: '人脸信息注册成功！'
    }
    ElMessage.success('人脸注册成功')
    loadMembers()
  } catch (error) {
    registerResult.value = {
      success: false,
      message: error.message || '人脸注册失败，请重试'
    }
  } finally {
    registering.value = false
  }
}

const resetRegister = () => {
  capturedImage.value = null
  registerResult.value = null
}

const handleDeleteFace = async (member) => {
  try {
    await removeFace(member.faceId || member.id)
    ElMessage.success('人脸信息已删除')
    loadMembers()
  } catch (error) {
    console.error('删除人脸信息失败:', error)
  }
}

onMounted(() => {
  loadMembers()
})
</script>

<style scoped>
.face-register {
  max-width: 1400px;
}

.register-card,
.members-card {
  border-radius: 8px;
}

.register-card :deep(.el-card__header),
.members-card :deep(.el-card__header) {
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

.register-body {
  padding: 0;
}

.member-select-area {
  margin-bottom: 16px;
}

.info-alert {
  margin-bottom: 20px;
  border-radius: 8px;
}

.camera-area {
  display: flex;
  justify-content: center;
  margin-bottom: 20px;
}

.register-result {
  margin-top: 20px;
}

.submit-area {
  display: flex;
  justify-content: center;
  gap: 16px;
  margin-top: 20px;
}

.members-card {
  max-height: calc(100vh - 120px);
  overflow-y: auto;
}

.registered-list {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.registered-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 10px 8px;
  border-radius: 8px;
  transition: background 0.2s;
}

.registered-item:hover {
  background: #f5f7fa;
}

.registered-info {
  flex: 1;
  min-width: 0;
}

.registered-name {
  font-size: 14px;
  font-weight: 500;
  color: #303133;
}

.registered-no {
  font-size: 12px;
  color: #909399;
  margin-top: 2px;
}

.empty-tip {
  padding: 20px 0;
}
</style>
