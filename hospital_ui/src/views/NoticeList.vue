<template>
  <div class="page-container">
    <el-card shadow="never" class="main-card">
      <template #header>
        <div class="header-section">
          <div class="title-group">
            <el-icon :size="20" color="#409EFF"><BellFilled /></el-icon>
            <span class="header-title">医院资讯与系统公告</span>
          </div>
          <div class="header-ops">
            <el-input
                v-model="searchQuery"
                placeholder="搜索公告标题或内容..."
                prefix-icon="Search"
                clearable
                class="search-input"
            />
            <el-button v-if="role === 'ADMIN'" type="primary" icon="Plus" @click="handleAdd">
              发布新公告
            </el-button>
          </div>
        </div>
      </template>

      <!-- 公告列表表格 -->
      <el-table
          v-loading="loading"
          :data="filteredNotices"
          style="width: 100%"
          class="custom-table clickable-rows"
          @row-click="goToDetail"
          :header-cell-style="{ backgroundColor: '#fafafa', color: '#606266', fontWeight: 'bold' }"
      >
        <el-table-column label="公告标题" min-width="400">
          <template #default="scope">
            <div class="title-cell">
              <span class="title-text">{{ scope.row.title }}</span>
              <el-tag v-if="isRecent(scope.row.createTime)" size="small" type="danger" effect="dark" class="new-tag">NEW</el-tag>
            </div>
          </template>
        </el-table-column>

        <el-table-column prop="createTime" label="发布日期" width="200">
          <template #default="scope">
            <div class="date-cell">
              <el-icon><Calendar /></el-icon>
              <span>{{ scope.row.createTime }}</span>
            </div>
          </template>
        </el-table-column>

        <el-table-column label="管理操作" width="180" v-if="role === 'ADMIN'" fixed="right" align="center">
          <template #default="scope">
            <div class="action-btns" @click.stop>
              <el-tooltip content="编辑公告" placement="top">
                <el-button type="primary" icon="Edit" link @click="editNotice(scope.row)">编辑</el-button>
              </el-tooltip>
              <el-divider direction="vertical" />
              <el-tooltip content="撤回/删除公告" placement="top">
                <el-button type="danger" icon="Delete" link @click="deleteNotice(scope.row.id)">删除</el-button>
              </el-tooltip>
            </div>
          </template>
        </el-table-column>

        <template #empty>
          <el-empty description="当前暂无公告发布" :image-size="100" />
        </template>
      </el-table>
    </el-card>

    <!-- 公告编辑对话框 -->
    <el-dialog
        v-model="showAddForm"
        :title="isEdit ? '编辑公告内容' : '拟定新公告'"
        width="700px"
        class="custom-dialog"
    >
      <el-form :model="noticeForm" :rules="noticeRules" ref="noticeFormRef" label-position="top">
        <el-form-item label="公告标题" prop="title">
          <el-input
              v-model="noticeForm.title"
              placeholder="请输入引人注目的标题..."
              maxlength="100"
              show-word-limit
          />
        </el-form-item>
        <el-form-item label="详细内容" prop="content">
          <el-input
              v-model="noticeForm.content"
              type="textarea"
              :rows="12"
              placeholder="请在此录入公告正文，支持换行排版..."
              show-word-limit
              maxlength="2000"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <div class="dialog-footer">
          <el-button @click="showAddForm = false">取消</el-button>
          <el-button type="primary" @click="submitNoticeForm" :loading="submitting" class="submit-btn">确认发布</el-button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import { useRouter } from 'vue-router'
import axios from 'axios'
import { ElMessage, ElMessageBox } from 'element-plus'
import { BellFilled, Search, Plus, Edit, Delete, Calendar } from '@element-plus/icons-vue'

const router = useRouter()
const notices = ref([])
const loading = ref(false)
const searchQuery = ref('')
const showAddForm = ref(false)
const isEdit = ref(false)
const submitting = ref(false)
const noticeFormRef = ref(null)

const noticeForm = ref({ id: null, title: '', content: '' })

const noticeRules = {
  title: [{ required: true, message: '标题是必填项', trigger: 'blur' }, { min: 2, max: 100, message: '长度在2-100个字符', trigger: 'blur' }],
  content: [{ required: true, message: '内容不能为空', trigger: 'blur' }, { min: 5, message: '内容太短了', trigger: 'blur' }]
}

const userInfo = JSON.parse(localStorage.getItem('userInfo') || '{}')
const role = userInfo.role

// 计算属性：前端检索
const filteredNotices = computed(() => {
  if (!searchQuery.value) return notices.value
  const q = searchQuery.value.toLowerCase()
  return notices.value.filter(n =>
      n.title.toLowerCase().includes(q) || n.content.toLowerCase().includes(q)
  )
})

const getNotices = async () => {
  loading.value = true
  try {
    const res = await axios.get('/api/notice/list')
    if (res.data.code === 200) {
      notices.value = res.data.data
    }
  } catch (err) {
    ElMessage.error("同步公告列表失败")
  } finally {
    loading.value = false
  }
}

// 判断是否为 3 天内的新公告
const isRecent = (dateStr) => {
  const date = new Date(dateStr)
  const now = new Date()
  const diff = (now - date) / (1000 * 60 * 60 * 24)
  return diff < 3
}

const goToDetail = (row) => {
  router.push(`/notice-detail/${row.id}`)
}

const handleAdd = () => {
  resetForm()
  showAddForm.value = true
}

const editNotice = (row) => {
  noticeForm.value = { ...row }
  isEdit.value = true
  showAddForm.value = true
}

const deleteNotice = async (id) => {
  try {
    await ElMessageBox.confirm('删除公告后，所有用户将无法查看此内容。确定继续？', '风险提示', {
      type: 'warning',
      confirmButtonText: '确定删除',
      cancelButtonText: '取消'
    })
    await axios.delete(`/api/notice/${id}`)
    ElMessage.success('公告已下线并删除')
    getNotices()
  } catch (error) {}
}

const submitNoticeForm = async () => {
  noticeFormRef.value.validate(async (valid) => {
    if (!valid) return
    submitting.value = true
    try {
      let res = isEdit.value
          ? await axios.put('/api/notice/update', noticeForm.value)
          : await axios.post('/api/notice/add', noticeForm.value)

      if (res.data.code === 200) {
        ElMessage.success(isEdit.value ? '公告已更新' : '公告已成功发布')
        showAddForm.value = false
        getNotices()
      }
    } catch (error) {
      ElMessage.error('服务器提交失败')
    } finally {
      submitting.value = false
    }
  })
}

const resetForm = () => {
  noticeForm.value = { id: null, title: '', content: '' }
  isEdit.value = false
}

onMounted(getNotices)
</script>

<style scoped>
.page-container {
  padding: 24px;
  background-color: #f5f7fa;
  min-height: 100vh;
}

.main-card {
  border: none;
  border-radius: 12px;
  box-shadow: 0 4px 12px rgba(0,0,0,0.03);
}

.header-section {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
.header-title {
  font-size: 18px;
  font-weight: 600;
  color: #303133;
}
.search-input { width: 280px; }

/* 表格样式 */
.custom-table {
  border-radius: 8px;
  overflow: hidden;
}
.clickable-rows :deep(.el-table__row) {
  cursor: pointer;
  transition: background-color 0.2s;
}
.clickable-rows :deep(.el-table__row:hover) {
  background-color: #f0f7ff !important;
}

.title-cell {
  display: flex;
  align-items: center;
  gap: 12px;
}
.title-text {
  font-weight: 600;
  color: #303133;
  font-size: 15px;
}
.new-tag {
  transform: scale(0.85);
  font-weight: bold;
}

.date-cell {
  display: flex;
  align-items: center;
  gap: 8px;
  color: #909399;
  font-size: 13.5px;
}

.action-btns {
  display: flex;
  justify-content: center;
  align-items: center;
}

/* 弹窗定制 */
.custom-dialog :deep(.el-dialog__header) {
  border-bottom: 1px solid #f0f2f5;
  padding-bottom: 15px;
  margin-right: 0;
}
.submit-btn {
  padding: 10px 24px;
  font-weight: 600;
}
</style>