<template>
  <div class="page-container">
    <el-card shadow="never" class="table-card">
      <template #header>
        <div class="header-wrapper">
          <div class="title-group">
            <span class="header-title">用户管理</span>
            <span class="header-desc">管理系统内所有账号的权限与信息</span>
          </div>
          <div class="header-ops">
            <el-input
                v-model="searchQuery"
                placeholder="搜索用户名/姓名/手机号"
                prefix-icon="Search"
                clearable
                class="search-input"
            />
            <el-button v-if="role === 'ADMIN'" type="primary" icon="Plus" @click="handleAdd">添加新用户</el-button>
          </div>
        </div>
      </template>

      <!-- 用户列表表格 -->
      <el-table
          :data="filteredUserList"
          v-loading="loading"
          style="width: 100%"
          :header-cell-style="{ backgroundColor: '#fafafa', color: '#606266', fontWeight: 'bold' }"
      >
        <el-table-column label="用户信息" min-width="180">
          <template #default="scope">
            <div class="user-info-cell">
              <el-avatar :size="32" :src="scope.row.avatar" class="user-avatar">
                {{ scope.row.realName?.charAt(0) || scope.row.username?.charAt(0) }}
              </el-avatar>
              <div class="user-detail">
                <div class="user-name">{{ scope.row.username }}</div>
                <div class="user-id">ID: {{ scope.row.id }}</div>
              </div>
            </div>
          </template>
        </el-table-column>

        <el-table-column prop="realName" label="真实姓名" width="120" />

        <el-table-column label="角色权限" width="120">
          <template #default="scope">
            <el-tag
                :type="getRoleType(scope.row.role)"
                effect="light"
                round
                class="role-tag"
            >
              {{ scope.row.role }}
            </el-tag>
          </template>
        </el-table-column>

        <el-table-column prop="phone" label="联系方式" width="150">
          <template #default="scope">
            <span class="phone-text">{{ scope.row.phone }}</span>
          </template>
        </el-table-column>

        <el-table-column label="性别" width="80">
          <template #default="scope">
            <el-tag :type="scope.row.gender === 1 ? '' : 'danger'" size="small" plain>
              {{ scope.row.gender === 1 ? '男' : '女' }}
            </el-tag>
          </template>
        </el-table-column>

        <el-table-column label="操作" width="180" fixed="right" align="center">
          <template #default="scope">
            <div class="action-btns">
              <el-tooltip content="编辑用户信息" placement="top">
                <el-button
                    v-if="role === 'ADMIN'"
                    type="primary"
                    icon="Edit"
                    link
                    @click="editUser(scope.row)"
                >编辑</el-button>
              </el-tooltip>
              <el-divider direction="vertical" v-if="role === 'ADMIN'" />
              <el-tooltip content="删除该用户" placement="top">
                <el-button
                    v-if="role === 'ADMIN'"
                    type="danger"
                    icon="Delete"
                    link
                    @click="deleteUser(scope.row.id)"
                >删除</el-button>
              </el-tooltip>
            </div>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <!-- 用户对话框 -->
    <el-dialog
        v-model="showAddForm"
        :title="isEdit ? '编辑用户信息' : '创建新账号'"
        width="550px"
        destroy-on-close
        class="custom-dialog"
    >
      <el-form :model="userForm" :rules="userRules" ref="userFormRef" label-position="top">
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="用户名" prop="username">
              <el-input v-model="userForm.username" :disabled="isEdit" placeholder="用于登录的唯一ID" prefix-icon="User" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="真实姓名" prop="realName">
              <el-input v-model="userForm.realName" placeholder="请输入姓名" prefix-icon="Postcard" />
            </el-form-item>
          </el-col>
        </el-row>

        <el-form-item v-if="!isEdit" label="设置密码" prop="password">
          <el-input v-model="userForm.password" type="password" placeholder="建议包含字母与数字" prefix-icon="Lock" show-password />
        </el-form-item>

        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="分配角色" prop="role">
              <el-select v-model="userForm.role" placeholder="选择权限组" style="width: 100%;">
                <el-option label="普通患者" value="PATIENT" />
                <el-option label="主治医生" value="DOCTOR" />
                <el-option label="系统管理员" value="ADMIN" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="联系电话" prop="phone">
              <el-input v-model="userForm.phone" placeholder="11位手机号" prefix-icon="Iphone" />
            </el-form-item>
          </el-col>
        </el-row>

        <el-form-item label="性别" prop="gender">
          <el-radio-group v-model="userForm.gender" class="gender-radio">
            <el-radio-button :label="1">男</el-radio-button>
            <el-radio-button :label="0">女</el-radio-button>
          </el-radio-group>
        </el-form-item>
      </el-form>

      <template #footer>
        <div class="dialog-footer">
          <el-button @click="showAddForm = false">放弃修改</el-button>
          <el-button type="primary" @click="submitUserForm" :loading="submitting" class="submit-btn">
            {{ isEdit ? '保存更新' : '立即创建' }}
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
import { Search, Plus, User, Lock, Postcard, Iphone, Edit, Delete } from '@element-plus/icons-vue'

const userList = ref([])
const loading = ref(false)
const searchQuery = ref('')
const showAddForm = ref(false)
const isEdit = ref(false)
const submitting = ref(false)
const userFormRef = ref(null)

const userForm = ref({
  id: null,
  username: '',
  password: '',
  realName: '',
  role: 'PATIENT',
  phone: '',
  gender: 1
})

const userRules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    { min: 3, max: 15, message: '3-15个字符', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, message: '不少于6位', trigger: 'blur' }
  ],
  realName: [{ required: true, message: '请输入姓名', trigger: 'blur' }],
  role: [{ required: true, message: '请选择角色', trigger: 'change' }],
  phone: [
    { required: true, message: '请输入手机号', trigger: 'blur' },
    { pattern: /^1[3-9]\d{9}$/, message: '格式不正确', trigger: 'blur' }
  ]
}

const userInfo = JSON.parse(localStorage.getItem('userInfo') || '{}')
const role = userInfo.role

// 计算属性：前端模糊搜索
const filteredUserList = computed(() => {
  if (!searchQuery.value) return userList.value
  const q = searchQuery.value.toLowerCase()
  return userList.value.filter(u =>
      u.username.toLowerCase().includes(q) ||
      u.realName?.toLowerCase().includes(q) ||
      u.phone.includes(q)
  )
})

const getUserList = async () => {
  loading.value = true
  try {
    const res = await axios.get('/api/user/list')
    userList.value = res.data.data
  } catch (err) {
    ElMessage.error("数据加载失败")
  } finally {
    loading.value = false
  }
}

const getRoleType = (role) => {
  const map = { 'ADMIN': 'danger', 'DOCTOR': 'warning', 'PATIENT': 'success' }
  return map[role] || 'info'
}

const handleAdd = () => {
  resetForm()
  showAddForm.value = true
}

const editUser = (row) => {
  userForm.value = { ...row }
  isEdit.value = true
  showAddForm.value = true
}

const deleteUser = async (id) => {
  try {
    await ElMessageBox.confirm('此操作将永久删除该账号且无法恢复，确定继续？', '严重警告', {
      confirmButtonText: '确定删除',
      cancelButtonText: '取消',
      type: 'error',
      buttonSize: 'default'
    })
    await axios.delete(`/api/user/${id}`)
    ElMessage.success('用户已成功移除')
    getUserList()
  } catch (error) {
    if (error !== 'cancel') ElMessage.error('删除操作失败')
  }
}

const submitUserForm = async () => {
  userFormRef.value.validate(async (valid) => {
    if (!valid) return
    submitting.value = true
    try {
      let res = isEdit.value
          ? await axios.put('/api/user/update', userForm.value)
          : await axios.post('/api/user/register', userForm.value)

      if (res.data.code === 200) {
        ElMessage.success(isEdit.value ? '信息已更新' : '账号已创建')
        showAddForm.value = false
        getUserList()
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
  userForm.value = { id: null, username: '', password: '', realName: '', role: 'PATIENT', phone: '', gender: 1 }
  isEdit.value = false
}

onMounted(() => getUserList())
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
}

/* 头部布局优化 */
.header-wrapper {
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
  font-weight: normal;
}

.header-ops {
  display: flex;
  gap: 16px;
}

.search-input {
  width: 280px;
}

/* 表格内元素美化 */
.user-info-cell {
  display: flex;
  align-items: center;
  gap: 12px;
}

.user-avatar {
  background-color: #409EFF;
  font-weight: bold;
}

.user-name {
  font-weight: 600;
  color: #303133;
  line-height: 1.2;
}

.user-id {
  font-size: 11px;
  color: #909399;
  margin-top: 2px;
}

.role-tag {
  font-weight: 500;
  padding: 0 10px;
}

.phone-text {
  font-family: monospace;
  color: #606266;
}

.action-btns {
  display: flex;
  justify-content: center;
  align-items: center;
}

/* 弹窗样式定制 */
.custom-dialog :deep(.el-dialog__header) {
  margin-right: 0;
  padding-bottom: 20px;
  border-bottom: 1px solid #f0f0f0;
}

.gender-radio :deep(.el-radio-button__inner) {
  padding: 10px 30px;
}

.submit-btn {
  padding: 10px 25px;
  font-weight: 600;
}

.dialog-footer {
  padding-top: 10px;
}
</style>