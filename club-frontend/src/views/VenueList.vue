<template>
  <div class="venue-list">
    <div class="page-header">
      <h2>场馆管理</h2>
      <el-button type="primary" @click="handleAdd">
        <el-icon><Plus /></el-icon>
        新增场馆
      </el-button>
    </div>

    <!-- Venue Cards Grid -->
    <el-row :gutter="20">
      <el-col :span="8" v-for="venue in venues" :key="venue.id" style="margin-bottom:20px">
        <el-card shadow="hover" class="venue-card" @click="showVenueDetail(venue)">
          <div class="venue-card-body">
            <div class="venue-icon">
              <el-icon :size="36" color="#409eff"><OfficeBuilding /></el-icon>
            </div>
            <div class="venue-status-tag">
              <el-tag
                :type="venue.status === 1 ? 'success' : 'danger'"
                size="small"
                effect="dark"
              >
                {{ venue.status === 1 ? '正常运营' : '维护中' }}
              </el-tag>
            </div>
          </div>
          <h3 class="venue-name">{{ venue.name }}</h3>
          <div class="venue-details">
            <div class="detail-item">
              <span class="detail-label">运动类型</span>
              <span class="detail-value">
                <el-tag size="small" effect="plain">{{ venue.sportType }}</el-tag>
              </span>
            </div>
            <div class="detail-item">
              <span class="detail-label">容纳人数</span>
              <span class="detail-value">{{ venue.capacity || '-' }} 人</span>
            </div>
            <div class="detail-item">
              <span class="detail-label">位置</span>
              <span class="detail-value">{{ venue.location || '-' }}</span>
            </div>
            <div v-if="venue.description" class="detail-item">
              <span class="detail-label">描述</span>
              <span class="detail-value venue-desc">{{ venue.description }}</span>
            </div>
          </div>
          <div class="venue-actions">
            <el-button size="small" @click="handleEdit(venue)">
              <el-icon><Edit /></el-icon>
              编辑
            </el-button>
            <el-popconfirm
              title="确定删除该场馆吗？"
              confirm-button-text="确定"
              cancel-button-text="取消"
              @confirm="handleDelete(venue)"
            >
              <template #reference>
                <el-button size="small" type="danger">
                  <el-icon><Delete /></el-icon>
                  删除
                </el-button>
              </template>
            </el-popconfirm>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <div v-if="venues.length === 0" class="empty-state">
      <el-empty description="暂无场馆数据">
        <el-button type="primary" @click="handleAdd">添加场馆</el-button>
      </el-empty>
    </div>

    <!-- 场馆活动弹窗 -->
    <el-dialog v-model="venueDialogVisible" :title="selectedVenue?.name" width="600px">
      <el-descriptions v-if="selectedVenue" :column="2" border size="small" style="margin-bottom:16px">
        <el-descriptions-item label="运动类型">{{ selectedVenue.sportType }}</el-descriptions-item>
        <el-descriptions-item label="容纳人数">{{ selectedVenue.capacity || '-' }}人</el-descriptions-item>
        <el-descriptions-item label="位置">{{ selectedVenue.location || '-' }}</el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-tag :type="selectedVenue.status === 1 ? 'success' : 'danger'" size="small">{{ selectedVenue.status === 1 ? '正常' : '维护' }}</el-tag>
        </el-descriptions-item>
      </el-descriptions>
      <h4 style="margin-bottom:12px">当前进行中 / 即将开始的活动</h4>
      <el-table :data="venueActivities" size="small" v-loading="venueActLoading" stripe>
        <el-table-column prop="name" label="活动名称" />
        <el-table-column label="时间" width="170">
          <template #default="{ row }">{{ row.startTime }} ~ {{ row.endTime }}</template>
        </el-table-column>
        <el-table-column label="状态" width="90">
          <template #default="{ row }"><el-tag :type="row.status==='ONGOING'?'success':'primary'" size="small">{{ row.status==='ONGOING'?'进行中':'即将开始' }}</el-tag></template>
        </el-table-column>
      </el-table>
      <el-empty v-if="!venueActLoading && venueActivities.length === 0" description="暂无活动" :image-size="60" />
    </el-dialog>

    <!-- Add/Edit Dialog -->
    <el-dialog
      v-model="dialogVisible"
      :title="dialogTitle"
      width="520px"
      :close-on-click-modal="false"
      @closed="resetForm"
    >
      <el-form
        ref="formRef"
        :model="form"
        :rules="formRules"
        label-width="90px"
      >
        <el-form-item label="场馆名称" prop="name">
          <el-input v-model="form.name" placeholder="请输入场馆名称" />
        </el-form-item>
        <el-form-item label="运动类型" prop="sportType">
          <el-select v-model="form.sportType" placeholder="请选择运动类型" style="width: 100%;">
            <el-option label="篮球" value="篮球" />
            <el-option label="足球" value="足球" />
            <el-option label="游泳" value="游泳" />
            <el-option label="网球" value="网球" />
            <el-option label="羽毛球" value="羽毛球" />
            <el-option label="健身" value="健身" />
            <el-option label="瑜伽" value="瑜伽" />
            <el-option label="跑步" value="跑步" />
            <el-option label="综合" value="综合" />
            <el-option label="其他" value="其他" />
          </el-select>
        </el-form-item>
        <el-form-item label="容纳人数" prop="capacity">
          <el-input-number v-model="form.capacity" :min="1" :max="9999" style="width: 180px;" />
        </el-form-item>
        <el-form-item label="位置" prop="location">
          <el-input v-model="form.location" placeholder="请输入场馆位置" />
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-radio-group v-model="form.status">
            <el-radio :value="1">正常运营</el-radio>
            <el-radio :value="0">维护中</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="描述">
          <el-input v-model="form.description" type="textarea" :rows="3" placeholder="场馆描述" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitLoading" @click="submitForm">
          {{ isEdit ? '更新' : '添加' }}
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { Plus, Edit, Delete, OfficeBuilding } from '@element-plus/icons-vue'
import request from '../api/request'

const venues = ref([])

const dialogVisible = ref(false)
const dialogTitle = ref('新增场馆')
const isEdit = ref(false)
const editingId = ref(null)
const submitLoading = ref(false)
const formRef = ref(null)

const defaultForm = {
  name: '',
  sportType: '',
  capacity: 50,
  location: '',
  status: 1,
  description: ''
}

const form = reactive({ ...defaultForm })

const formRules = {
  name: [{ required: true, message: '请输入场馆名称', trigger: 'blur' }],
  sportType: [{ required: true, message: '请选择运动类型', trigger: 'change' }],
  capacity: [{ required: true, message: '请输入容纳人数', trigger: 'blur' }]
}

const venueDialogVisible = ref(false)
const selectedVenue = ref(null)
const venueActivities = ref([])
const venueActLoading = ref(false)

const showVenueDetail = async (venue) => {
  selectedVenue.value = venue
  venueDialogVisible.value = true
  venueActLoading.value = true
  try {
    const res = await request.get(`/recommend/venue/${venue.id}/activities`)
    venueActivities.value = res?.activities || []
  } catch { venueActivities.value = [] }
  finally { venueActLoading.value = false }
}

const loadData = async () => {
  try {
    const res = await request.get('/venues')
    venues.value = Array.isArray(res) ? res : (res?.records || [])
  } catch (error) {
    console.error('加载场馆列表失败:', error)
    venues.value = []
  }
}

const handleAdd = () => {
  isEdit.value = false
  editingId.value = null
  dialogTitle.value = '新增场馆'
  Object.assign(form, defaultForm)
  dialogVisible.value = true
}

const handleEdit = (venue) => {
  isEdit.value = true
  editingId.value = venue.id
  dialogTitle.value = '编辑场馆'
  Object.assign(form, {
    name: venue.name || '',
    sportType: venue.sportType || '',
    capacity: venue.capacity || 50,
    location: venue.location || '',
    status: venue.status ?? 1,
    description: venue.description || ''
  })
  dialogVisible.value = true
}

const handleDelete = async (venue) => {
  try {
    await request.delete(`/venues/${venue.id}`)
    ElMessage.success('删除成功')
    loadData()
  } catch (error) {
    console.error('删除失败:', error)
  }
}

const resetForm = () => {
  if (formRef.value) {
    formRef.value.resetFields()
  }
}

const submitForm = async () => {
  if (!formRef.value) return
  await formRef.value.validate(async (valid) => {
    if (!valid) return
    submitLoading.value = true
    try {
      if (isEdit.value) {
        await request.put(`/venues/${editingId.value}`, { ...form })
        ElMessage.success('更新成功')
      } else {
        await request.post('/venues', { ...form })
        ElMessage.success('添加成功')
      }
      dialogVisible.value = false
      loadData()
    } finally {
      submitLoading.value = false
    }
  })
}

onMounted(() => {
  loadData()
})
</script>

<style scoped>
.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.page-header h2 {
  margin: 0;
  font-size: 20px;
  font-weight: 600;
  color: #303133;
}

.venue-card {
  border-radius: 8px;
  transition: transform 0.2s;
}

.venue-card:hover {
  transform: translateY(-2px);
}

.venue-card-body {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  margin-bottom: 12px;
}

.venue-icon {
  width: 48px;
  height: 48px;
  background: #ecf5ff;
  border-radius: 10px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.venue-name {
  font-size: 18px;
  font-weight: 600;
  color: #303133;
  margin: 0 0 16px;
}

.venue-details {
  margin-bottom: 16px;
}

.detail-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 6px 0;
  border-bottom: 1px dashed #ebeef5;
}

.detail-item:last-child {
  border-bottom: none;
}

.detail-label {
  font-size: 13px;
  color: #909399;
}

.detail-value {
  font-size: 13px;
  color: #606266;
}

.venue-desc {
  max-width: 180px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.venue-actions {
  display: flex;
  gap: 8px;
  padding-top: 12px;
  border-top: 1px solid #ebeef5;
}

.empty-state {
  padding: 60px 0;
}
</style>
