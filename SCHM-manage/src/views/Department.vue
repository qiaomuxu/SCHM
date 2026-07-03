<template>
  <div>
    <el-card shadow="hover">
      <template #header>
        <div class="card-header">
          <span>科室管理</span>
          <div style="display:flex;gap:12px;align-items:center">
            <el-input v-model="searchKey" placeholder="搜索科室名称" prefix-icon="Search" clearable size="small" style="width:220px" />
            <el-button type="primary" size="small" @click="openDialog()">新增科室</el-button>
          </div>
        </div>
      </template>
      <div class="batch-bar" v-if="selectedIds.length > 0">
        <span>已选中 <b>{{ selectedIds.length }}</b> 项</span>
        <el-button size="small" type="danger" plain @click="handleBatchDelete">批量删除</el-button>
        <el-button size="small" @click="selectedIds = []">取消选择</el-button>
      </div>
      <el-table ref="tableRef" :data="filteredList" stripe v-loading="loading" style="width: 100%" @selection-change="onSelectionChange">
        <el-table-column type="selection" width="50" />
        <el-table-column prop="id" label="编号" width="80" />
        <el-table-column prop="name" label="科室名称" />
        <el-table-column prop="description" label="科室描述" show-overflow-tooltip />
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'danger'">{{ row.status === 1 ? '启用' : '禁用' }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="180" />
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="{ row }">
            <el-button size="small" @click="openDialog(row)">编辑</el-button>
            <el-popconfirm title="确定删除此科室吗？" @confirm="handleDelete(row.id)">
              <template #reference>
                <el-button size="small" type="danger">删除</el-button>
              </template>
            </el-popconfirm>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <!-- 新增/编辑对话框 -->
    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="500px" @close="resetForm">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-form-item label="科室名称" prop="name">
          <el-input v-model="form.name" placeholder="请输入科室名称" />
        </el-form-item>
        <el-form-item label="科室描述" prop="description">
          <el-input v-model="form.description" type="textarea" :rows="3" placeholder="请输入科室描述" />
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-switch v-model="form.status" :active-value="1" :inactive-value="0" active-text="启用" inactive-text="禁用" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="handleSave">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, watch } from 'vue'
import { getDepartments, createDepartment, updateDepartment, deleteDepartment, batchDeleteDepartments } from '@/api/department.js'
import { ElMessage } from 'element-plus'

const list = ref([])
const loading = ref(false)
const searchKey = ref('')

const filteredList = computed(() => {
  if (!searchKey.value) return list.value
  const keyword = searchKey.value.toLowerCase()
  return list.value.filter(item => item.name?.toLowerCase().includes(keyword))
})
const dialogVisible = ref(false)
const saving = ref(false)
const isEdit = ref(false)
const formRef = ref(null)

const form = ref({ name: '', description: '', status: 1 })

const rules = {
  name: [{ required: true, message: '请输入科室名称', trigger: 'blur' }]
}

const dialogTitle = ref('新增科室')
const selectedIds = ref([])
const tableRef = ref(null)

function onSelectionChange(rows) {
  selectedIds.value = rows.map(r => r.id)
}

async function handleBatchDelete() {
  if (selectedIds.value.length === 0) return
  await batchDeleteDepartments(selectedIds.value)
  ElMessage.success(`成功删除 ${selectedIds.value.length} 个科室`)
  selectedIds.value = []
  fetchData()
}

async function fetchData() {
  loading.value = true
  try {
    const res = await getDepartments()
    list.value = res.data || []
  } finally {
    loading.value = false
  }
}

function openDialog(row) {
  isEdit.value = !!row
  dialogTitle.value = row ? '编辑科室' : '新增科室'
  if (row) {
    form.value = { ...row }
  }
  dialogVisible.value = true
}

function resetForm() {
  formRef.value?.resetFields()
  form.value = { name: '', description: '', status: 1 }
  isEdit.value = false
}

async function handleSave() {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return
  saving.value = true
  try {
    if (isEdit.value) {
      await updateDepartment(form.value.id, form.value)
      ElMessage.success('更新成功')
    } else {
      await createDepartment(form.value)
      ElMessage.success('创建成功')
    }
    dialogVisible.value = false
    fetchData()
  } finally {
    saving.value = false
  }
}

async function handleDelete(id) {
  await deleteDepartment(id)
  ElMessage.success('删除成功')
  fetchData()
}

onMounted(fetchData)
</script>

<style scoped>
.card-header { display: flex; justify-content: space-between; align-items: center; }
.batch-bar { display: flex; align-items: center; gap: 12px; padding: 10px 16px; background: #f0f2ff; border-radius: 8px; margin-bottom: 12px; font-size: 14px; color: #333; }
.batch-bar b { color: #f56c6c; }
</style>
