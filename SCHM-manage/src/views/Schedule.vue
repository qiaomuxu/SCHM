<template>
  <div>
    <el-card shadow="hover">
      <template #header>
        <div class="card-header">
          <span>排班管理</span>
          <el-button type="primary" size="small" @click="openBatchDialog">批量排班</el-button>
        </div>
      </template>

      <!-- 筛选区域 -->
      <el-form :inline="true" :model="filters" class="filter-form">
        <el-form-item label="医生">
          <el-select v-model="filters.doctorId" placeholder="选择医生" clearable filterable style="width: 200px">
            <el-option v-for="d in doctors" :key="d.id" :label="d.name" :value="d.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="排班日期">
          <el-date-picker v-model="filters.date" type="date" placeholder="选择日期" value-format="YYYY-MM-DD" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="fetchData">查询</el-button>
          <el-button @click="resetFilters">重置</el-button>
        </el-form-item>
      </el-form>

      <div class="batch-bar" v-if="selectedIds.length > 0">
        <span>已选中 <b>{{ selectedIds.length }}</b> 项</span>
        <el-button size="small" type="danger" plain @click="handleBatchDelete">批量删除</el-button>
        <el-button size="small" @click="selectedIds = []">取消选择</el-button>
      </div>
      <el-table ref="tableRef" :data="list" stripe v-loading="loading" style="width: 100%" @selection-change="onSelectionChange">
        <el-table-column type="selection" width="50" />
        <el-table-column prop="id" label="编号" width="80" />
        <el-table-column label="医生" width="120">
          <template #default="{ row }">{{ getDoctorName(row.doctorId) }}</template>
        </el-table-column>
        <el-table-column prop="date" label="排班日期" width="120" />
        <el-table-column label="时段" width="100">
          <template #default="{ row }">{{ TIME_SLOT_MAP[row.timeSlot] || row.timeSlot }}</template>
        </el-table-column>
        <el-table-column prop="totalSlots" label="总号源" width="80" />
        <el-table-column prop="usedSlots" label="已用号源" width="80" />
        <el-table-column label="余号" width="80">
          <template #default="{ row }">{{ (row.totalSlots || 0) - (row.usedSlots || 0) }}</template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="180" />
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="{ row }">
            <el-button size="small" @click="openEditDialog(row)">编辑</el-button>
            <el-popconfirm title="确定删除此排班吗？" @confirm="handleDelete(row.id)">
              <template #reference>
                <el-button size="small" type="danger">删除</el-button>
              </template>
            </el-popconfirm>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <!-- 新增/编辑排班对话框 -->
    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="450px" @close="resetForm">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-form-item label="医生" prop="doctorId">
          <el-select v-model="form.doctorId" placeholder="选择医生" filterable style="width: 100%">
            <el-option v-for="d in doctors" :key="d.id" :label="d.name" :value="d.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="排班日期" prop="date">
          <el-date-picker v-model="form.date" type="date" placeholder="选择日期" value-format="YYYY-MM-DD" style="width: 100%" />
        </el-form-item>
        <el-form-item label="时段" prop="timeSlot">
          <el-select v-model="form.timeSlot" placeholder="选择时段" style="width: 100%">
            <el-option label="上午" value="MORNING" />
            <el-option label="下午" value="AFTERNOON" />
            <el-option label="晚上" value="EVENING" />
          </el-select>
        </el-form-item>
        <el-form-item label="总号源" prop="totalSlots">
          <el-input-number v-model="form.totalSlots" :min="1" :max="200" style="width: 100%" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="handleSave">保存</el-button>
      </template>
    </el-dialog>

    <!-- 批量排班对话框 -->
    <el-dialog v-model="batchDialogVisible" title="批量排班" width="550px" @close="resetBatchForm">
      <el-form ref="batchFormRef" :model="batchForm" :rules="batchRules" label-width="100px">
        <el-form-item label="医生" prop="doctorId">
          <el-select v-model="batchForm.doctorId" placeholder="选择医生" filterable style="width: 100%">
            <el-option v-for="d in doctors" :key="d.id" :label="d.name" :value="d.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="日期范围" prop="dateRange">
          <el-date-picker v-model="batchForm.dateRange" type="daterange" range-separator="至" start-placeholder="开始日期" end-placeholder="结束日期" value-format="YYYY-MM-DD" style="width: 100%" />
        </el-form-item>
        <el-form-item label="时段" prop="timeSlots">
          <el-checkbox-group v-model="batchForm.timeSlots">
            <el-checkbox label="MORNING">上午</el-checkbox>
            <el-checkbox label="AFTERNOON">下午</el-checkbox>
            <el-checkbox label="EVENING">晚上</el-checkbox>
          </el-checkbox-group>
        </el-form-item>
        <el-form-item label="总号源" prop="totalSlots">
          <el-input-number v-model="batchForm.totalSlots" :min="1" :max="200" style="width: 100%" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="batchDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="batchSaving" @click="handleBatchSave">批量创建</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { getAllSchedules, createSchedule, updateSchedule, deleteSchedule, batchCreateSchedules, batchDeleteSchedules } from '@/api/schedule.js'
import { getDoctors } from '@/api/doctor.js'
import { TIME_SLOT_MAP } from '@/utils/index.js'
import { ElMessage } from 'element-plus'

const list = ref([])
const doctors = ref([])
const loading = ref(false)
const dialogVisible = ref(false)
const saving = ref(false)
const batchDialogVisible = ref(false)
const batchSaving = ref(false)
const isEdit = ref(false)
const formRef = ref(null)
const batchFormRef = ref(null)

const filters = ref({ doctorId: null, date: null })
const form = ref({ doctorId: null, date: '', timeSlot: 'MORNING', totalSlots: 30 })
const batchForm = ref({ doctorId: null, dateRange: null, timeSlots: ['MORNING', 'AFTERNOON'], totalSlots: 30 })

const rules = {
  doctorId: [{ required: true, message: '请选择医生', trigger: 'change' }],
  date: [{ required: true, message: '请选择日期', trigger: 'change' }],
  timeSlot: [{ required: true, message: '请选择时段', trigger: 'change' }],
  totalSlots: [{ required: true, message: '请输入号源数', trigger: 'blur' }]
}

const batchRules = {
  doctorId: [{ required: true, message: '请选择医生', trigger: 'change' }],
  dateRange: [{ required: true, message: '请选择日期范围', trigger: 'change' }],
  timeSlots: [{ required: true, message: '请至少选择一个时段', trigger: 'change' }]
}

function getDoctorName(id) {
  return doctors.value.find(d => d.id === id)?.name || id
}

async function fetchData() {
  loading.value = true
  try {
    const [schedRes, docRes] = await Promise.all([getAllSchedules(filters.value.doctorId, filters.value.date), getDoctors()])
    list.value = schedRes.data || []
    doctors.value = docRes.data || []
  } finally {
    loading.value = false
  }
}

function resetFilters() {
  filters.value = { doctorId: null, date: null }
  fetchData()
}

function openEditDialog(row) {
  isEdit.value = true
  dialogVisible.value = true
  form.value = { doctorId: row.doctorId, date: row.date, timeSlot: row.timeSlot, totalSlots: row.totalSlots, id: row.id }
}

function resetForm() {
  formRef.value?.resetFields()
  form.value = { doctorId: null, date: '', timeSlot: 'MORNING', totalSlots: 30 }
  isEdit.value = false
}

async function handleSave() {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return
  saving.value = true
  try {
    if (isEdit.value) {
      await updateSchedule(form.value.id, form.value)
      ElMessage.success('更新成功')
    } else {
      await createSchedule(form.value)
      ElMessage.success('创建成功')
    }
    dialogVisible.value = false
    fetchData()
  } finally {
    saving.value = false
  }
}

async function handleDelete(id) {
  await deleteSchedule(id)
  ElMessage.success('删除成功')
  fetchData()
}

function openBatchDialog() {
  batchDialogVisible.value = true
}

function resetBatchForm() {
  batchFormRef.value?.resetFields()
  batchForm.value = { doctorId: null, dateRange: null, timeSlots: ['MORNING', 'AFTERNOON'], totalSlots: 30 }
}

async function handleBatchSave() {
  const valid = await batchFormRef.value.validate().catch(() => false)
  if (!valid) return
  batchSaving.value = true
  try {
    const { doctorId, dateRange, timeSlots, totalSlots } = batchForm.value
    const schedules = []
    const startDate = new Date(dateRange[0])
    const endDate = new Date(dateRange[1])
    for (let d = new Date(startDate); d <= endDate; d.setDate(d.getDate() + 1)) {
      const dateStr = d.toISOString().split('T')[0]
      timeSlots.forEach(slot => {
        schedules.push({ doctorId, date: dateStr, timeSlot: slot, totalSlots })
      })
    }
    await batchCreateSchedules(schedules)
    ElMessage.success(`成功创建 ${schedules.length} 条排班记录`)
    batchDialogVisible.value = false
    fetchData()
  } finally {
    batchSaving.value = false
  }
}

const selectedIds = ref([])
const tableRef = ref(null)

function onSelectionChange(rows) {
  selectedIds.value = rows.map(r => r.id)
}

async function handleBatchDelete() {
  if (selectedIds.value.length === 0) return
  await batchDeleteSchedules(selectedIds.value)
  ElMessage.success(`成功删除 ${selectedIds.value.length} 条排班`)
  selectedIds.value = []
  fetchData()
}

onMounted(fetchData)
</script>

<style scoped>
.card-header { display: flex; justify-content: space-between; align-items: center; }
.filter-form { margin-bottom: 16px; }
.batch-bar { display: flex; align-items: center; gap: 12px; padding: 10px 16px; background: #f0f2ff; border-radius: 8px; margin-bottom: 12px; font-size: 14px; color: #333; }
.batch-bar b { color: #f56c6c; }
</style>
