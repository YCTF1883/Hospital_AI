<template>
  <div class="page-container">
    <el-card shadow="never" class="main-card">
      <template #header>
        <div class="header-section">
          <div class="title-group">
            <span class="header-title">药品库存与档案管理</span>
            <span class="header-desc">监控全院药房实时库存与药品调拨</span>
          </div>
          <div class="header-ops">
            <el-button v-if="role === 'ADMIN'" type="primary" icon="Plus" @click="handleAdd">
              新增药品入库
            </el-button>
          </div>
        </div>
      </template>

      <!-- 顶部搜索栏 -->
      <div class="filter-bar">
        <el-form :inline="true" :model="searchForm" class="search-form">
          <el-form-item label="药品检索">
            <el-input v-model="searchForm.name" placeholder="请输入药品名称" prefix-icon="Search" clearable />
          </el-form-item>
          <el-form-item label="分类筛选">
            <el-select v-model="searchForm.category" placeholder="全部类别" clearable style="width: 150px">
              <el-option label="处方药" value="处方药" />
              <el-option label="非处方药" value="非处方药" />
              <el-option label="中成药" value="中成药" />
              <el-option label="西药" value="西药" />
            </el-select>
          </el-form-item>
          <el-form-item>
            <el-button type="primary" plain icon="Refresh" @click="resetSearch">重置</el-button>
          </el-form-item>
        </el-form>
      </div>

      <!-- 数据表格 -->
      <el-table
          :data="filteredDrugs"
          v-loading="loading"
          style="width: 100%"
          class="custom-table"
          :header-cell-style="{ backgroundColor: '#fafafa', color: '#606266', fontWeight: 'bold' }"
      >
        <el-table-column label="药品基本信息" min-width="180">
          <template #default="scope">
            <div class="drug-info-cell">
              <div class="drug-icon-box">
                <el-icon><Box /></el-icon>
              </div>
              <div class="drug-name-box">
                <div class="drug-name">{{ scope.row.name }}</div>
                <div class="drug-id">ID: {{ scope.row.id }}</div>
              </div>
            </div>
          </template>
        </el-table-column>

        <el-table-column label="药品类别" width="120">
          <template #default="scope">
            <el-tag :type="getCategoryType(scope.row.category)" effect="light">
              {{ scope.row.category }}
            </el-tag>
          </template>
        </el-table-column>

        <el-table-column prop="manufacturer" label="生产厂家" show-overflow-tooltip />

        <el-table-column label="单价" width="120">
          <template #default="scope">
            <span class="price-text">¥{{ scope.row.price.toFixed(2) }}</span>
          </template>
        </el-table-column>

        <el-table-column label="当前库存" width="140">
          <template #default="scope">
            <div class="stock-status">
              <el-tag :type="getStockType(scope.row.stock)" class="stock-tag">
                {{ scope.row.stock }}
              </el-tag>
              <span class="stock-hint">{{ getStockLabel(scope.row.stock) }}</span>
            </div>
          </template>
        </el-table-column>

        <el-table-column label="操作" width="180" v-if="role === 'ADMIN'" fixed="right" align="center">
          <template #default="scope">
            <div class="action-btns">
              <el-button type="primary" link icon="Edit" @click="editDrug(scope.row)">编辑</el-button>
              <el-divider direction="vertical" />
              <el-button type="danger" link icon="Delete" @click="deleteDrug(scope.row.id)">删除</el-button>
            </div>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <!-- 弹窗表单 -->
    <el-dialog
        v-model="showAddForm"
        :title="isEdit ? '编辑药品档案' : '录入新药品'"
        width="600px"
        class="custom-dialog"
    >
      <el-form :model="drugForm" :rules="drugRules" ref="drugFormRef" label-position="top">
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="药品通用名称" prop="name">
              <el-input v-model="drugForm.name" placeholder="输入名称" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="管理类别" prop="category">
              <el-select v-model="drugForm.category" placeholder="请选择" style="width: 100%">
                <el-option label="处方药" value="处方药" />
                <el-option label="非处方药" value="非处方药" />
                <el-option label="中成药" value="中成药" />
                <el-option label="西药" value="西药" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>

        <el-form-item label="生产厂商" prop="manufacturer">
          <el-input v-model="drugForm.manufacturer" placeholder="输入完整厂家名称" prefix-icon="OfficeBuilding" />
        </el-form-item>

        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="零售价格 (元)" prop="price">
              <el-input-number v-model="drugForm.price" :min="0" :precision="2" style="width: 100%" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="入库数量" prop="stock">
              <el-input-number v-model="drugForm.stock" :min="0" style="width: 100%" />
            </el-form-item>
          </el-col>
        </el-row>

        <el-form-item label="药品说明/禁忌摘要" prop="description">
          <el-input v-model="drugForm.description" type="textarea" :rows="3" placeholder="录入主要功效与使用禁忌..." />
        </el-form-item>
      </el-form>
      <template #footer>
        <div class="dialog-footer">
          <el-button @click="showAddForm = false">取消</el-button>
          <el-button type="primary" @click="submitDrugForm" :loading="submitting" class="submit-btn">保存并生效</el-button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import axios from 'axios'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Box, Search, OfficeBuilding, Edit, Delete, Plus, Refresh } from '@element-plus/icons-vue'

const drugs = ref([])
const loading = ref(false)
const showAddForm = ref(false)
const isEdit = ref(false)
const submitting = ref(false)
const drugFormRef = ref(null)

const searchForm = ref({ name: '', category: '' })

// 药品表单
const drugForm = ref({ id: null, name: '', category: '', manufacturer: '', price: 0, stock: 0, description: '' })

const drugRules = {
  name: [{ required: true, message: '请输入名称', trigger: 'blur' }],
  category: [{ required: true, message: '请选择类别', trigger: 'change' }],
  price: [{ required: true, message: '请输入价格', trigger: 'blur' }],
  stock: [{ required: true, message: '请输入库存', trigger: 'blur' }]
}

const userInfo = JSON.parse(localStorage.getItem('userInfo') || '{}')
const role = userInfo.role

// 计算属性：前端检索
const filteredDrugs = computed(() => {
  return drugs.value.filter(item => {
    const matchName = item.name.toLowerCase().includes(searchForm.value.name.toLowerCase())
    const matchCat = !searchForm.value.category || item.category === searchForm.value.category
    return matchName && matchCat
  })
})

const getDrugs = async () => {
  loading.value = true
  try {
    // 模拟数据加载
    setTimeout(() => {
      drugs.value = [
        { id: 1, name: '阿莫西林胶囊', category: '处方药', manufacturer: '扬子江药业集团', price: 25.50, stock: 12, description: '广谱抗生素，用于治疗敏感菌所致的感染' },
        { id: 2, name: '感冒灵颗粒', category: '非处方药', manufacturer: '三九医药股份有限公司', price: 15.80, stock: 45, description: '用于治疗感冒引起的头痛、发热、鼻塞等症状' },
        { id: 3, name: '板蓝根颗粒', category: '中成药', manufacturer: '同仁堂科技', price: 12.00, stock: 150, description: '清热解毒，用于肺胃热盛所致的咽喉肿痛等症' }
      ]
      loading.value = false
    }, 500)
  } catch (err) { loading.value = false }
}

const getCategoryType = (cat) => {
  const map = { '处方药': 'danger', '非处方药': 'success', '中成药': 'warning', '西药': 'primary' }
  return map[cat] || 'info'
}

const getStockType = (num) => {
  if (num < 20) return 'danger'
  if (num < 50) return 'warning'
  return 'success'
}

const getStockLabel = (num) => {
  if (num < 20) return '紧急'
  if (num < 50) return '偏低'
  return '充足'
}

const handleAdd = () => {
  resetForm()
  showAddForm.value = true
}

const resetSearch = () => {
  searchForm.value = { name: '', category: '' }
}

const editDrug = (row) => {
  drugForm.value = { ...row }
  isEdit.value = true
  showAddForm.value = true
}

const deleteDrug = async (id) => {
  try {
    await ElMessageBox.confirm('此操作将永久移除该药品档案，确定继续？', '严重警告', { type: 'error' })
    drugs.value = drugs.value.filter(item => item.id !== id)
    ElMessage.success('药品已出库并注销')
  } catch (err) {}
}

const submitDrugForm = async () => {
  drugFormRef.value.validate(async (valid) => {
    if (!valid) return
    submitting.value = true
    setTimeout(() => {
      if (isEdit.value) {
        const index = drugs.value.findIndex(item => item.id === drugForm.value.id)
        if (index !== -1) drugs.value[index] = { ...drugForm.value }
      } else {
        drugs.value.push({ ...drugForm.value, id: drugs.value.length + 1 })
      }
      showAddForm.value = false
      submitting.value = false
      ElMessage.success('档案已更新')
    }, 500)
  })
}

const resetForm = () => {
  drugForm.value = { id: null, name: '', category: '', manufacturer: '', price: 0, stock: 0, description: '' }
  isEdit.value = false
}

onMounted(getDrugs)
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

/* 过滤栏 */
.filter-bar {
  background-color: #f8fbff;
  padding: 20px 20px 0;
  border-radius: 8px;
  margin-bottom: 24px;
}

/* 表格内元素 */
.drug-info-cell {
  display: flex;
  align-items: center;
  gap: 12px;
}
.drug-icon-box {
  width: 36px;
  height: 36px;
  background: #ecf5ff;
  color: #409EFF;
  border-radius: 8px;
  display: flex;
  justify-content: center;
  align-items: center;
}
.drug-name { font-weight: 600; color: #303133; margin-bottom: 2px; }
.drug-id { font-size: 11px; color: #909399; font-family: monospace; }

.price-text { font-weight: bold; color: #E6A23C; font-size: 15px; }

.stock-status {
  display: flex;
  align-items: center;
  gap: 8px;
}
.stock-tag { min-width: 45px; text-align: center; font-weight: bold; }
.stock-hint { font-size: 12px; color: #909399; }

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