<template>
  <div class="activity-list">
    <div class="page-title-bar">
      <h2>活动管理</h2>
      <el-tag type="info" size="small">共 {{ total }} 个</el-tag>
    </div>

    <!-- Filter & Actions Bar -->
    <el-card class="search-card">
      <el-row :gutter="16" class="search-row">
        <el-col :span="6">
          <el-select v-model="filterSportType" placeholder="运动类型" clearable style="width: 100%;" @change="loadData">
            <el-option label="篮球" value="篮球" />
            <el-option label="足球" value="足球" />
            <el-option label="游泳" value="游泳" />
            <el-option label="网球" value="网球" />
            <el-option label="羽毛球" value="羽毛球" />
            <el-option label="健身" value="健身" />
            <el-option label="瑜伽" value="瑜伽" />
            <el-option label="跑步" value="跑步" />
          </el-select>
        </el-col>
        <el-col :span="6">
          <el-select v-model="filterStatus" placeholder="活动状态" clearable style="width: 100%;" @change="loadData">
            <el-option label="即将开始" value="upcoming" />
            <el-option label="进行中" value="ongoing" />
            <el-option label="已结束" value="finished" />
            <el-option label="已取消" value="cancelled" />
          </el-select>
        </el-col>
        <el-col :span="6">
          <el-button type="primary" @click="loadData">
            <el-icon><Search /></el-icon>
            查询
          </el-button>
          <el-button @click="resetFilters">重置</el-button>
        </el-col>
        <el-col :span="6" style="text-align: right;">
          <el-button type="primary" @click="handleAdd">
            <el-icon><Plus /></el-icon>
            新增活动
          </el-button>
        </el-col>
      </el-row>
    </el-card>

    <!-- Activities Table -->
    <el-card class="table-card">
      <el-table
        v-loading="loading"
        :data="activityList"
        style="width: 100%"
        stripe
        border
      >
        <el-table-column prop="name" label="活动名称" min-width="160" />
        <el-table-column prop="sportType" label="运动类型" width="100" align="center">
          <template #default="{ row }">
            <el-tag size="small">{{ row.sportType }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="venueName" label="场馆" width="120" />
        <el-table-column prop="startTime" label="开始时间" width="160" />
        <el-table-column prop="endTime" label="结束时间" width="160" />
        <el-table-column label="报名人数" width="110" align="center">
          <template #default="{ row }">
            <span :style="{ color: row.currentParticipants >= row.maxParticipants ? '#f56c6c' : '#67c23a' }">
              {{ row.currentParticipants || 0 }}/{{ row.maxParticipants || 0 }}
            </span>
          </template>
        </el-table-column>
        <el-table-column label="状态" width="100" align="center">
          <template #default="{ row }">
            <el-tag :type="statusTagType(row.status)" size="small">
              {{ statusLabel(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="240" fixed="right" align="center">
          <template #default="{ row }">
            <el-button
              type="success"
              link
              size="small"
              :disabled="row.currentParticipants >= row.maxParticipants || row.status !== 'upcoming'"
              @click="handleRegister(row)"
            >
              报名
            </el-button>
            <el-button
              v-if="row.registered"
              type="warning"
              link
              size="small"
              @click="handleCancelRegister(row)"
            >
              取消报名
            </el-button>
            <el-button type="warning" link size="small" @click="handleEdit(row)">
              编辑
            </el-button>
            <el-popconfirm
              title="确定删除该活动吗？"
              confirm-button-text="确定"
              cancel-button-text="取消"
              @confirm="handleDelete(row)"
            >
              <template #reference>
                <el-button type="danger" link size="small">删除</el-button>
              </template>
            </el-popconfirm>
          </template>
        </el-table-column>
      </el-table>

      <!-- Pagination -->
      <div class="pagination-wrapper">
        <el-pagination
          v-model:current-page="pageNum"
          v-model:page-size="pageSize"
          :page-sizes="[10, 20, 50, 100]"
          :total="total"
          layout="total, sizes, prev, pager, next, jumper"
          background
          @size-change="loadData"
          @current-change="loadData"
        />
      </div>
    </el-card>

    <!-- Add/Edit Dialog -->
    <el-dialog
      v-model="dialogVisible"
      :title="dialogTitle"
      width="600px"
      :close-on-click-modal="false"
      @closed="resetForm"
    >
      <el-form
        ref="formRef"
        :model="form"
        :rules="formRules"
        label-width="100px"
      >
        <el-form-item label="活动名称" prop="name">
          <el-input v-model="form.name" placeholder="请输入活动名称" />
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
          </el-select>
        </el-form-item>
        <el-form-item label="场馆" prop="venueId">
          <el-select v-model="form.venueId" placeholder="请选择场馆" style="width: 100%;">
            <el-option label="篮球馆 A" :value="1" />
            <el-option label="游泳馆" :value="2" />
            <el-option label="网球馆" :value="3" />
            <el-option label="综合健身房" :value="4" />
            <el-option label="羽毛球馆" :value="5" />
            <el-option label="足球场" :value="6" />
          </el-select>
        </el-form-item>
        <el-form-item label="最大人数" prop="maxParticipants">
          <el-input-number v-model="form.maxParticipants" :min="1" :max="999" style="width: 180px;" />
        </el-form-item>
        <el-form-item label="开始时间" prop="startTime">
          <el-date-picker
            v-model="form.startTime"
            type="datetime"
            placeholder="请选择开始时间"
            style="width: 100%;"
            value-format="YYYY-MM-DD HH:mm:ss"
          />
        </el-form-item>
        <el-form-item label="结束时间" prop="endTime">
          <el-date-picker
            v-model="form.endTime"
            type="datetime"
            placeholder="请选择结束时间"
            style="width: 100%;"
            value-format="YYYY-MM-DD HH:mm:ss"
          />
        </el-form-item>
        <el-form-item label="活动描述">
          <el-input v-model="form.description" type="textarea" :rows="4" placeholder="活动描述" />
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
import { Search, Plus } from '@element-plus/icons-vue'
import { list, create, update, remove, register, cancelRegister } from '../api/activity'

// Table data
const loading = ref(false)
const activityList = ref([])
const total = ref(0)
const pageNum = ref(1)
const pageSize = ref(10)
const filterSportType = ref('')
const filterStatus = ref('')

// Dialog
const dialogVisible = ref(false)
const dialogTitle = ref('新增活动')
const isEdit = ref(false)
const editingId = ref(null)
const submitLoading = ref(false)
const formRef = ref(null)

const defaultForm = {
  name: '',
  sportType: '',
  venueId: null,
  maxParticipants: 30,
  startTime: '',
  endTime: '',
  description: ''
}

const form = reactive({ ...defaultForm })

const formRules = {
  name: [{ required: true, message: '请输入活动名称', trigger: 'blur' }],
  sportType: [{ required: true, message: '请选择运动类型', trigger: 'change' }],
  venueId: [{ required: true, message: '请选择场馆', trigger: 'change' }],
  maxParticipants: [{ required: true, message: '请输入最大人数', trigger: 'blur' }],
  startTime: [{ required: true, message: '请选择开始时间', trigger: 'change' }],
  endTime: [{ required: true, message: '请选择结束时间', trigger: 'change' }]
}

const statusLabel = (status) => {
  const labels = {
    upcoming: '即将开始',
    ongoing: '进行中',
    finished: '已结束',
    cancelled: '已取消'
  }
  return labels[status] || status
}

const statusTagType = (status) => {
  const types = {
    upcoming: 'primary',
    ongoing: 'success',
    finished: 'info',
    cancelled: 'danger'
  }
  return types[status] || 'info'
}

const loadData = async () => {
  loading.value = true
  try {
    const params = {
      page: pageNum.value,
      size: pageSize.value
    }
    if (filterSportType.value) params.sportType = filterSportType.value
    if (filterStatus.value) params.status = filterStatus.value

    const res = await list(params)
    activityList.value = Array.isArray(res) ? res : (res?.content || res?.records || [])
    total.value = res?.totalElements || res?.total || 0
  } catch (error) {
    console.error('加载活动列表失败:', error)
    activityList.value = []
    total.value = 0
  } finally {
    loading.value = false
  }
}

const resetFilters = () => {
  filterSportType.value = ''
  filterStatus.value = ''
  pageNum.value = 1
  loadData()
}

const handleAdd = () => {
  isEdit.value = false
  editingId.value = null
  dialogTitle.value = '新增活动'
  Object.assign(form, defaultForm)
  dialogVisible.value = true
}

const handleEdit = (row) => {
  isEdit.value = true
  editingId.value = row.id
  dialogTitle.value = '编辑活动'
  Object.assign(form, {
    name: row.name || '',
    sportType: row.sportType || '',
    venueId: row.venueId || null,
    maxParticipants: row.maxParticipants || 30,
    startTime: row.startTime || '',
    endTime: row.endTime || '',
    description: row.description || ''
  })
  dialogVisible.value = true
}

const handleDelete = async (row) => {
  try {
    await remove(row.id)
    ElMessage.success('删除成功')
    loadData()
  } catch (error) {
    console.error('删除失败:', error)
  }
}

const handleRegister = async (row) => {
  try {
    await register(row.id)
    ElMessage.success('报名成功')
    loadData()
  } catch (error) {
    console.error('报名失败:', error)
  }
}

const handleCancelRegister = async (row) => {
  try {
    await cancelRegister(row.id)
    ElMessage.success('取消报名成功')
    loadData()
  } catch (error) {
    console.error('取消报名失败:', error)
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
        await update(editingId.value, { ...form })
        ElMessage.success('更新成功')
      } else {
        await create({ ...form })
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
.search-card {
  margin-bottom: 16px;
  border-radius: 8px;
}

.search-card :deep(.el-card__body) {
  padding: 16px 20px;
}

.search-row {
  display: flex;
  align-items: center;
}

.table-card {
  border-radius: 8px;
}

.pagination-wrapper {
  display: flex;
  justify-content: flex-end;
  margin-top: 20px;
}
</style>
