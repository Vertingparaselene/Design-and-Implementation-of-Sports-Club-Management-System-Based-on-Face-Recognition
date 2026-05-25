<template>
  <div class="member-detail">
    <div class="page-title-bar">
      <h2>
        <el-button text @click="$router.back()" style="font-size:20px"><el-icon><ArrowLeft /></el-icon></el-button>
        会员详情
      </h2>
    </div>

    <!-- Member Info Card -->
    <el-card v-loading="loading" class="info-card">
      <template #header>
        <div class="card-header">
          <span>基本信息</span>
          <div>
            <el-button type="warning" size="small" @click="handleEdit">编辑</el-button>
            <el-button type="primary" size="small" @click="$router.push('/face-register')">
              人脸注册
            </el-button>
          </div>
        </div>
      </template>
      <el-descriptions :column="3" border>
        <el-descriptions-item label="会员编号">{{ member.memberNo || '-' }}</el-descriptions-item>
        <el-descriptions-item label="姓名">{{ member.name || '-' }}</el-descriptions-item>
        <el-descriptions-item label="性别">
          {{ member.gender === 'male' ? '男' : member.gender === 'female' ? '女' : '-' }}
        </el-descriptions-item>
        <el-descriptions-item label="手机号">{{ member.phone || '-' }}</el-descriptions-item>
        <el-descriptions-item label="会员类型">
          <el-tag v-if="member.memberType === 'vip'" type="warning" size="small">VIP</el-tag>
          <el-tag v-else-if="member.memberType === 'annual'" type="success" size="small">年卡</el-tag>
          <el-tag v-else size="small">普通</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="有效期至">{{ member.expireDate || '-' }}</el-descriptions-item>
        <el-descriptions-item label="人脸状态">
          <el-tag :type="member.faceRegistered ? 'success' : 'info'" size="small">
            {{ member.faceRegistered ? '已注册' : '未注册' }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="注册时间">{{ member.createTime || '-' }}</el-descriptions-item>
        <el-descriptions-item label="备注" :span="2">{{ member.remark || '-' }}</el-descriptions-item>
      </el-descriptions>
    </el-card>

    <!-- Check-in History Table -->
    <el-card style="margin-top:20px" class="table-card">
      <template #header>
        <span>签到记录</span>
      </template>
      <el-table :data="checkinRecords" style="width: 100%" stripe v-loading="checkinLoading">
        <el-table-column prop="checkinTime" label="签到时间" width="180" />
        <el-table-column prop="venueName" label="场馆" />
        <el-table-column label="签到方式" width="120" align="center">
          <template #default="{ row }">
            <el-tag v-if="row.checkType === 'face'" type="success" size="small">人脸签到</el-tag>
            <el-tag v-else type="info" size="small">手动签到</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="记录时间" width="180" />
      </el-table>
      <div v-if="checkinRecords.length === 0 && !checkinLoading" class="empty-tip">
        暂无签到记录
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ArrowLeft } from '@element-plus/icons-vue'
import { getById } from '../api/member'
import { getRecords } from '../api/checkin'

const route = useRoute()
const router = useRouter()

const loading = ref(false)
const checkinLoading = ref(false)
const member = reactive({})
const checkinRecords = ref([])

const loadMember = async () => {
  const id = route.params.id
  if (!id) return
  loading.value = true
  try {
    const data = await getById(id)
    Object.assign(member, data)
  } catch (error) {
    console.error('加载会员信息失败:', error)
  } finally {
    loading.value = false
  }
}

const loadCheckinRecords = async () => {
  checkinLoading.value = true
  try {
    const data = await getRecords({ memberId: route.params.id })
    checkinRecords.value = Array.isArray(data) ? data : (data?.records || [])
  } catch (error) {
    console.error('加载签到记录失败:', error)
    checkinRecords.value = []
  } finally {
    checkinLoading.value = false
  }
}

const handleEdit = () => {
  router.push('/members')
}

onMounted(() => {
  loadMember()
  loadCheckinRecords()
})
</script>

<style scoped>
.member-detail {
  max-width: 1200px;
}

.info-card {
  border-radius: 8px;
}

.info-card :deep(.el-card__header) {
  padding: 16px 20px;
  border-bottom: 1px solid #ebeef5;
}

.card-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  font-size: 16px;
  font-weight: 600;
}

.table-card {
  border-radius: 8px;
}

.table-card :deep(.el-card__header) {
  padding: 16px 20px;
  font-size: 16px;
  font-weight: 600;
  border-bottom: 1px solid #ebeef5;
}

.empty-tip {
  text-align: center;
  padding: 40px 0;
  color: #909399;
  font-size: 14px;
}
</style>
