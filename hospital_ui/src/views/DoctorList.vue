<template>
  <div class="page-container">
    <!-- 1. 顶部搜索与操作区 -->
    <el-card shadow="never" class="search-card">
      <div class="search-header">
        <div class="title-group">
          <span class="header-title">医生多条件查询</span>
          <span class="header-desc">支持按姓名、科室进行精确查找</span>
        </div>
        <div class="header-actions">
          <el-button v-if="role === 'PATIENT'" link icon="ChatDotRound" @click="$router.push('/ai-consult')">
            AI 智能导诊
          </el-button>
          <el-button v-if="role === 'ADMIN'" type="primary" icon="Plus" @click="handleAdd">添加医生</el-button>
          <el-button v-else-if="role === 'DOCTOR'" type="success" icon="Calendar" @click="$router.push('/doctor-appointments')">我的排班</el-button>
        </div>
      </div>

      <el-divider />

      <el-form :inline="true" :model="query" class="query-form">
        <el-form-item label="医生姓名">
          <el-input v-model="query.name" placeholder="输入姓名搜索" prefix-icon="Search" clearable />
        </el-form-item>
        <el-form-item label="所属科室">
          <el-select v-model="query.deptId" placeholder="全院科室" clearable style="width: 200px">
            <el-option v-for="item in deptOptions" :key="item.id" :label="item.deptName" :value="item.id" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" icon="Search" @click="getDoctorList">执行查询</el-button>
          <el-button icon="Refresh" @click="resetQuery">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 2. 结果展示表格 -->
    <el-card shadow="never" class="table-card mt-20">
      <el-table
          v-loading="loading"
          :data="doctorList"
          style="width: 100%"
          class="custom-table"
          :header-cell-style="{ backgroundColor: '#fafafa', color: '#606266', fontWeight: 'bold' }"
      >
        <el-table-column label="医生信息" min-width="200">
          <template #default="scope">
            <div class="doctor-profile">
              <el-avatar :size="40" class="doc-avatar">{{ scope.row.name.charAt(0) }}</el-avatar>
              <div class="doc-meta">
                <span class="doc-name">{{ scope.row.name }}</span>
                <span class="doc-title">{{ scope.row.title }}</span>
              </div>
            </div>
          </template>
        </el-table-column>

        <el-table-column prop="deptName" label="所在科室" width="140">
          <template #default="scope">
            <el-tag effect="plain" class="dept-tag">{{ scope.row.deptName }}</el-tag>
          </template>
        </el-table-column>

        <el-table-column label="擅长领域" min-width="250">
          <template #default="scope">
            <div class="specialty-text">{{ scope.row.specialty || '暂未录入擅长领域信息' }}</div>
          </template>
        </el-table-column>

        <el-table-column label="挂号费用" width="120">
          <template #default="scope">
            <span class="fee-text">¥{{ scope.row.fee.toFixed(2) }}</span>
          </template>
        </el-table-column>

        <el-table-column label="操作" width="220" fixed="right" align="center">
          <template #default="scope">
            <div class="action-wrapper">
              <el-button
                  type="success"
                  size="small"
                  icon="Calendar"
                  @click="goToAppt(scope.row)"
              >立即预约</el-button>

              <template v-if="role === 'ADMIN'">
                <el-divider direction="vertical" />
                <el-tooltip content="编辑资料" placement="top">
                  <el-button type="primary" icon="Edit" link @click="editDoctor(scope.row)" />
                </el-tooltip>
                <el-tooltip content="移除医生" placement="top">
                  <el-button type="danger" icon="Delete" link @click="deleteDoctor(scope.row.id)" />
                </el-tooltip>
              </template>
            </div>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <!-- 3. 添加/编辑医生对话框 -->
    <el-dialog
        v-model="showAddForm"
        :title="isEdit ? '编辑医生档案' : '录入新医生'"
        width="550px"
        class="custom-dialog"
        destroy-on-close
    >
      <el-form :model="doctorForm" :rules="doctorRules" ref="doctorFormRef" label-position="top">
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="姓名" prop="name">
              <el-input v-model="doctorForm.name" placeholder="请输入姓名" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="所属科室" prop="deptId">
              <el-select v-model="doctorForm.deptId" placeholder="选择科室" style="width: 100%">
                <el-option v-for="item in deptOptions" :key="item.id" :label="item.deptName" :value="item.id" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="职称" prop="title">
              <el-input v-model="doctorForm.title" placeholder="如：主任医师" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="挂号费 (元)" prop="fee">
              <el-input-number v-model="doctorForm.fee" :min="0" :precision="2" style="width: 100%" />
            </el-form-item>
          </el-col>
        </el-row>

        <el-form-item label="擅长领域及个人简介" prop="specialty">
          <el-input
              v-model="doctorForm.specialty"
              type="textarea"
              :rows="4"
              placeholder="描述该医生的专长、研究方向及过往荣誉..."
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <div class="dialog-footer">
          <el-button @click="showAddForm = false">放弃</el-button>
          <el-button type="primary" @click="submitDoctorForm" :loading="submitting">保存档案</el-button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import axios from 'axios'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search, Plus, Calendar, Edit, Delete, Refresh, ChatDotRound } from '@element-plus/icons-vue'

const router = useRouter()
const loading = ref(false)
const query = ref({ name: '', deptId: null })
const deptOptions = ref([])
const doctorList = ref([])
const showAddForm = ref(false)
const isEdit = ref(false)
const submitting = ref(false)
const doctorFormRef = ref(null)

const doctorForm = ref({ id: null, name: '', deptId: null, title: '', specialty: '', fee: 0 })

const doctorRules = {
  name: [{ required: true, message: '请输入姓名', trigger: 'blur' }, { min: 2, max: 10, message: '2-10个字符', trigger: 'blur' }],
  deptId: [{ required: true, message: '请选择科室', trigger: 'change' }],
  title: [{ required: true, message: '请输入职称', trigger: 'blur' }],
  fee: [{ required: true, message: '请输入费率', trigger: 'blur' }]
}

const userInfo = JSON.parse(localStorage.getItem('userInfo') || '{}')
const role = userInfo.role

const goToAppt = (row) => {
  router.push({ path: '/appt-form', query: { doctorId: row.id, doctorName: row.name } })
}

const getDeptList = async () => {
  try {
    const res = await axios.get('/api/doctor/depts')
    deptOptions.value = res.data.data
  } catch (err) { console.error("加载科室失败") }
}

const getDoctorList = async () => {
  loading.value = true
  try {
    const res = await axios.get('/api/doctor/search', { params: query.value })
    doctorList.value = res.data.data
  } catch (err) { console.error("查询失败") }
  finally { loading.value = false }
}

const handleAdd = () => {
  resetForm()
  showAddForm.value = true
}

const resetQuery = () => {
  query.value = { name: '', deptId: null }
  getDoctorList()
}

const editDoctor = (row) => {
  Object.assign(doctorForm.value, row)
  isEdit.value = true
  showAddForm.value = true
}

const deleteDoctor = async (id) => {
  try {
    await ElMessageBox.confirm('移除该医生资料将影响历史挂号记录查询，确定继续？', '严重警告', {
      type: 'error',
      confirmButtonText: '确定移除',
      cancelButtonText: '取消'
    })
    await axios.delete(`/api/doctor/${id}`)
    ElMessage.success('移除成功')
    getDoctorList()
  } catch (error) { if (error !== 'cancel') ElMessage.error('删除操作失败') }
}

const submitDoctorForm = async () => {
  doctorFormRef.value.validate(async (valid) => {
    if (!valid) return
    submitting.value = true
    try {
      let res = isEdit.value ? await axios.put('/api/doctor/update', doctorForm.value) : await axios.post('/api/doctor/add', doctorForm.value)
      if (res.data.code === 200) {
        ElMessage.success('操作成功')
        showAddForm.value = false
        getDoctorList()
      }
    } catch (error) { ElMessage.error('操作失败') }
    finally { submitting.value = false }
  })
}

const resetForm = () => {
  doctorForm.value = { id: null, name: '', deptId: null, title: '', specialty: '', fee: 0 }
  isEdit.value = false
}

onMounted(() => {
  getDeptList()
  getDoctorList()
})
</script>

<style scoped>
.page-container {
  padding: 24px;
  background-color: #f5f7fa;
  min-height: 100vh;
}

.mt-20 { margin-top: 20px; }

/* 搜索卡片样式 */
.search-card {
  border-radius: 12px;
  border: none;
  box-shadow: 0 4px 12px rgba(0,0,0,0.03) !important;
}
.search-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
.header-title {
  font-size: 18px;
  font-weight: 600;
  color: #303133;
  position: relative;
  padding-left: 14px;
}
.header-title::before {
  content: '';
  position: absolute;
  left: 0;
  top: 50%;
  transform: translateY(-50%);
  width: 4px;
  height: 18px;
  background-color: #409EFF;
  border-radius: 2px;
}
.header-desc {
  font-size: 13px;
  color: #909399;
  margin-left: 12px;
}

/* 表格内元素样式 */
.table-card {
  border-radius: 12px;
  border: none;
}
.doctor-profile {
  display: flex;
  align-items: center;
  gap: 12px;
}
.doc-avatar {
  background: linear-gradient(135deg, #409EFF, #73c0de);
  font-weight: bold;
}
.doc-meta {
  display: flex;
  flex-direction: column;
}
.doc-name {
  font-weight: bold;
  font-size: 15px;
  color: #303133;
}
.doc-title {
  font-size: 12px;
  color: #909399;
  margin-top: 2px;
}
.dept-tag {
  font-weight: 500;
}
.specialty-text {
  font-size: 13px;
  color: #606266;
  line-height: 1.6;
}
.fee-text {
  font-weight: bold;
  color: #E6A23C;
  font-size: 16px;
}

.action-wrapper {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
}

/* 弹窗样式 */
.custom-dialog :deep(.el-dialog__header) {
  border-bottom: 1px solid #f0f0f0;
  padding-bottom: 15px;
  margin-right: 0;
}
</style>