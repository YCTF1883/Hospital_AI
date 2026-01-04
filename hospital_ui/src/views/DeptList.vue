<template>
  <div class="page-container">
    <el-card shadow="never" class="table-card">
      <template #header>
        <div class="header-section">
          <div class="title-group">
            <span class="header-title">科室管理</span>
            <el-tag size="small" effect="plain" round class="total-tag">共 {{ deptList.length }} 个科室</el-tag>
          </div>
          <div class="header-ops">
            <el-input
                v-model="searchQuery"
                placeholder="搜索科室名称或描述..."
                prefix-icon="Search"
                clearable
                class="search-input"
            />
            <el-button v-if="role === 'ADMIN'" type="primary" icon="Plus" @click="handleAdd">
              新增科室
            </el-button>
          </div>
        </div>
      </template>

      <!-- 表格区域 -->
      <el-table
          :data="filteredDeptList"
          v-loading="loading"
          style="width: 100%"
          class="custom-table"
          :header-cell-style="{ backgroundColor: '#fafafa', color: '#606266', fontWeight: 'bold' }"
      >
        <el-table-column prop="id" label="ID" width="100">
          <template #default="scope">
            <span class="id-badge">#{{ scope.row.id }}</span>
          </template>
        </el-table-column>

        <el-table-column label="科室信息" min-width="180">
          <template #default="scope">
            <div class="dept-info-cell">
              <div class="dept-icon">
                <el-icon><OfficeBuilding /></el-icon>
              </div>
              <span class="dept-name">{{ scope.row.deptName }}</span>
            </div>
          </template>
        </el-table-column>

        <el-table-column prop="description" label="职能描述" show-overflow-tooltip>
          <template #default="scope">
            <span class="desc-text">{{ scope.row.description || '暂无详细说明' }}</span>
          </template>
        </el-table-column>

        <el-table-column label="操作" width="180" fixed="right" align="center">
          <template #default="scope">
            <div class="action-btns">
              <el-button
                  v-if="role === 'ADMIN'"
                  type="primary"
                  link
                  icon="Edit"
                  @click="editDept(scope.row)"
              >编辑</el-button>
              <el-divider direction="vertical" v-if="role === 'ADMIN'" />
              <el-button
                  v-if="role === 'ADMIN'"
                  type="danger"
                  link
                  icon="Delete"
                  @click="deleteDept(scope.row.id)"
              >删除</el-button>
            </div>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <!-- 科室对话框 -->
    <el-dialog
        v-model="showAddForm"
        :title="isEdit ? '编辑科室详情' : '创建新科室'"
        width="500px"
        class="custom-dialog"
        destroy-on-close
    >
      <el-form :model="deptForm" :rules="deptRules" ref="deptFormRef" label-position="top">
        <el-form-item label="科室名称" prop="deptName">
          <el-input v-model="deptForm.deptName" placeholder="例如：呼吸内科、放射科" />
        </el-form-item>
        <el-form-item label="职能/业务描述" prop="description">
          <el-input
              v-model="deptForm.description"
              type="textarea"
              :rows="4"
              placeholder="请详细说明科室的主要诊疗范围和业务职责..."
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <div class="dialog-footer">
          <el-button @click="showAddForm = false">取消</el-button>
          <el-button type="primary" @click="submitDeptForm" :loading="submitting" class="submit-btn">
            {{ isEdit ? '保存更改' : '立即创建' }}
          </el-button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import axios from 'axios'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search, Plus, Edit, Delete, OfficeBuilding } from '@element-plus/icons-vue'

const deptList = ref([])
const loading = ref(false)
const searchQuery = ref('')
const showAddForm = ref(false)
const isEdit = ref(false)
const submitting = ref(false)
const deptFormRef = ref(null)

const deptForm = ref({ id: null, deptName: '', description: '' })

const deptRules = {
  deptName: [
    { required: true, message: '请输入科室名称', trigger: 'blur' },
    { min: 2, max: 20, message: '长度在 2-20 个字符', trigger: 'blur' }
  ]
}

const userInfo = JSON.parse(localStorage.getItem('userInfo') || '{}')
const role = userInfo.role

// 计算属性：前端过滤
const filteredDeptList = computed(() => {
  if (!searchQuery.value) return deptList.value
  const q = searchQuery.value.toLowerCase()
  return deptList.value.filter(d =>
      d.deptName.toLowerCase().includes(q) ||
      (d.description && d.description.toLowerCase().includes(q))
  )
})

const getDeptList = async () => {
  loading.value = true
  try {
    const res = await axios.get('/api/department/list')
    deptList.value = res.data.data
  } catch (err) {
    ElMessage.error("获取科室列表失败")
  } finally {
    loading.value = false
  }
}

const handleAdd = () => {
  resetForm()
  showAddForm.value = true
}

const editDept = (row) => {
  deptForm.value = { ...row }
  isEdit.value = true
  showAddForm.value = true
}

const deleteDept = async (id) => {
  try {
    await ElMessageBox.confirm('删除科室可能会影响到关联的医生排班，确定继续吗？', '重要提醒', {
      confirmButtonText: '确定删除',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await axios.delete(`/api/department/${id}`)
    ElMessage.success('科室已移除')
    getDeptList()
  } catch (error) {
    if (error !== 'cancel') ElMessage.error('删除操作失败')
  }
}

const submitDeptForm = async () => {
  deptFormRef.value.validate(async (valid) => {
    if (!valid) return
    submitting.value = true
    try {
      let res = isEdit.value
          ? await axios.put('/api/department/update', deptForm.value)
          : await axios.post('/api/department/add', deptForm.value)

      if (res.data.code === 200) {
        ElMessage.success(isEdit.value ? '科室资料已更新' : '新科室已成功创建')
        showAddForm.value = false
        getDeptList()
      } else {
        ElMessage.error(res.data.msg)
      }
    } catch (error) {
      ElMessage.error('服务器响应错误')
    } finally {
      submitting.value = false
    }
  })
}

const resetForm = () => {
  deptForm.value = { id: null, deptName: '', description: '' }
  isEdit.value = false
}

onMounted(() => getDeptList())
</script>

<style scoped>
.page-container {
  padding: 24px;
  background-color: #f5f7fa;
  min-height: calc(100vh - 60px);
}

.table-card {
  border-radius: 12px;
  border: none;
  box-shadow: 0 4px 12px rgba(0,0,0,0.03);
}

/* 头部操作区 */
.header-section {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.title-group {
  display: flex;
  align-items: center;
  gap: 12px;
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

.total-tag {
  font-weight: normal;
}

.header-ops {
  display: flex;
  gap: 16px;
}

.search-input {
  width: 260px;
}

/* 表格定制 */
.id-badge {
  font-family: monospace;
  color: #909399;
  background-color: #f0f2f5;
  padding: 2px 6px;
  border-radius: 4px;
}

.dept-info-cell {
  display: flex;
  align-items: center;
  gap: 12px;
}

.dept-icon {
  width: 32px;
  height: 32px;
  background-color: #ecf5ff;
  color: #409EFF;
  border-radius: 8px;
  display: flex;
  justify-content: center;
  align-items: center;
}

.dept-name {
  font-weight: 600;
  color: #303133;
}

.desc-text {
  color: #606266;
  font-size: 13.5px;
}

.action-btns {
  display: flex;
  justify-content: center;
  align-items: center;
}

/* 弹窗样式 */
.custom-dialog :deep(.el-dialog__header) {
  border-bottom: 1px solid #f0f0f0;
  padding-bottom: 15px;
  margin-right: 0;
}

.submit-btn {
  padding: 10px 24px;
  font-weight: 600;
}

.dialog-footer {
  padding-top: 10px;
}
</style>