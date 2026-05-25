<template>
  <div class="member-list">
    <div class="page-title-bar">
      <h2>会员管理</h2>
      <el-tag type="info" size="small">共 {{ total }} 人</el-tag>
    </div>

    <!-- Search & Actions Bar -->
    <el-card class="search-card">
      <el-row :gutter="16" class="search-row">
        <el-col :span="8">
          <el-input
            v-model="searchKeyword"
            placeholder="搜索会员姓名/手机号"
            clearable
            @keyup.enter="handleSearch"
            @clear="handleSearch"
          >
            <template #prefix>
              <el-icon><Search /></el-icon>
            </template>
          </el-input>
        </el-col>
        <el-col :span="4">
          <el-button type="primary" @click="handleSearch">
            <el-icon><Search /></el-icon>
            搜索
          </el-button>
          <el-button @click="resetSearch">重置</el-button>
        </el-col>
        <el-col :span="12" style="text-align: right;">
          <el-select v-model="memberTypeFilter" placeholder="会员类型" clearable style="width: 140px; margin-right: 10px;" @change="loadData">
            <el-option label="普通会员" value="normal" />
            <el-option label="VIP会员" value="vip" />
            <el-option label="年卡会员" value="annual" />
          </el-select>
          <el-button type="primary" @click="handleAdd">
            <el-icon><Plus /></el-icon>
            添加会员
          </el-button>
        </el-col>
      </el-row>
    </el-card>

    <!-- Members Table -->
    <el-card class="table-card">
      <el-table
        v-loading="loading"
        :data="memberList"
        style="width: 100%"
        stripe
        border
      >
        <el-table-column prop="memberNo" label="会员编号" width="120" align="center" />
        <el-table-column prop="name" label="姓名" width="100" />
        <el-table-column prop="phone" label="手机号" width="140" />
        <el-table-column prop="gender" label="性别" width="70" align="center">
          <template #default="{ row }">
            {{ row.gender === 'male' ? '男' : row.gender === 'female' ? '女' : '-' }}
          </template>
        </el-table-column>
        <el-table-column prop="memberType" label="会员类型" width="110" align="center">
          <template #default="{ row }">
            <el-tag v-if="row.memberType === 'vip'" type="warning" size="small">VIP</el-tag>
            <el-tag v-else-if="row.memberType === 'annual'" type="success" size="small">年卡</el-tag>
            <el-tag v-else size="small">普通</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="expireDate" label="有效期至" width="120" />
        <el-table-column label="人脸状态" width="100" align="center">
          <template #default="{ row }">
            <el-tag v-if="row.faceRegistered" type="success" size="small">已注册</el-tag>
            <el-tag v-else type="info" size="small">未注册</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="注册时间" width="160" />
        <el-table-column label="操作" width="200" fixed="right" align="center">
          <template #default="{ row }">
            <el-button type="primary" link size="small" @click="handleView(row)">
              查看
            </el-button>
            <el-button type="warning" link size="small" @click="handleEdit(row)">
              编辑
            </el-button>
            <el-popconfirm
              title="确定删除该会员吗？"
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
      width="560px"
      :close-on-click-modal="false"
      @closed="resetForm"
    >
      <el-form
        ref="formRef"
        :model="form"
        :rules="formRules"
        label-width="100px"
      >
        <el-form-item label="会员编号" prop="memberNo">
          <el-input v-model="form.memberNo" placeholder="自动生成或手动输入" :disabled="isEdit" />
        </el-form-item>
        <el-form-item label="姓名" prop="name">
          <el-input v-model="form.name" placeholder="请输入姓名" />
        </el-form-item>
        <el-form-item label="性别" prop="gender">
          <el-radio-group v-model="form.gender">
            <el-radio value="male">男</el-radio>
            <el-radio value="female">女</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="手机号" prop="phone">
          <el-input v-model="form.phone" placeholder="请输入手机号" />
        </el-form-item>
        <el-form-item label="会员类型" prop="memberType">
          <el-select v-model="form.memberType" placeholder="请选择会员类型" style="width: 100%;">
            <el-option label="普通会员" value="normal" />
            <el-option label="VIP会员" value="vip" />
            <el-option label="年卡会员" value="annual" />
          </el-select>
        </el-form-item>
        <el-form-item label="有效期至" prop="expireDate">
          <el-date-picker
            v-model="form.expireDate"
            type="date"
            placeholder="请选择有效期"
            style="width: 100%;"
            value-format="YYYY-MM-DD"
          />
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="form.remark" type="textarea" :rows="3" placeholder="备注信息" />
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
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Search, Plus } from '@element-plus/icons-vue'
import { list, create, update, remove, search } from '../api/member'

const router = useRouter()

// Table data
const loading = ref(false)
const memberList = ref([])
const total = ref(0)
const pageNum = ref(1)
const pageSize = ref(10)
const searchKeyword = ref('')
const memberTypeFilter = ref('')

// Dialog
const dialogVisible = ref(false)
const dialogTitle = ref('添加会员')
const isEdit = ref(false)
const editingId = ref(null)
const submitLoading = ref(false)
const formRef = ref(null)

const defaultForm = {
  memberNo: '',
  name: '',
  gender: 'male',
  phone: '',
  memberType: 'normal',
  expireDate: '',
  remark: ''
}

const form = reactive({ ...defaultForm })

const formRules = {
  name: [{ required: true, message: '请输入姓名', trigger: 'blur' }],
  phone: [
    { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号', trigger: 'blur' }
  ],
  memberType: [{ required: true, message: '请选择会员类型', trigger: 'change' }]
}

const loadData = async () => {
  loading.value = true
  try {
    const params = {
      page: pageNum.value,
      size: pageSize.value
    }
    if (searchKeyword.value) {
      params.keyword = searchKeyword.value
    }
    if (memberTypeFilter.value) {
      params.memberType = memberTypeFilter.value
    }

    let res
    if (searchKeyword.value) {
      res = await search(searchKeyword.value)
    } else {
      res = await list(params)
    }

    const data = Array.isArray(res) ? { records: res, total: res.length } : res
    memberList.value = data?.content || data?.records || []
    total.value = data?.total || 0
  } catch (error) {
    console.error('加载会员列表失败:', error)
    memberList.value = []
    total.value = 0
  } finally {
    loading.value = false
  }
}

const handleSearch = () => {
  pageNum.value = 1
  loadData()
}

const resetSearch = () => {
  searchKeyword.value = ''
  memberTypeFilter.value = ''
  pageNum.value = 1
  loadData()
}

const handleAdd = () => {
  isEdit.value = false
  editingId.value = null
  dialogTitle.value = '添加会员'
  Object.assign(form, defaultForm)
  dialogVisible.value = true
}

const handleEdit = (row) => {
  isEdit.value = true
  editingId.value = row.id
  dialogTitle.value = '编辑会员'
  Object.assign(form, {
    memberNo: row.memberNo || '',
    name: row.name || '',
    gender: row.gender || 'male',
    phone: row.phone || '',
    memberType: row.memberType || 'normal',
    expireDate: row.expireDate || '',
    remark: row.remark || ''
  })
  dialogVisible.value = true
}

const handleView = (row) => {
  router.push(`/members/${row.id}`)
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
