<template>
  <div>
    <el-card shadow="hover">
      <template #header>
        <div class="card-header">
          <span>预约管理</span>
          <div>
            <el-button size="small" :type="filterStatus === '' ? 'primary' : ''" @click="filterStatus = ''; fetchData()">全部</el-button>
            <el-button size="small" :type="filterStatus === 'PENDING' ? 'warning' : ''" @click="filterStatus = 'PENDING'; fetchData()">待确认</el-button>
            <el-button size="small" :type="filterStatus === 'CONFIRMED' ? 'success' : ''" @click="filterStatus = 'CONFIRMED'; fetchData()">已确认</el-button>
            <el-button size="small" :type="filterStatus === 'TREATED' ? 'info' : ''" @click="filterStatus = 'TREATED'; fetchData()">已就诊</el-button>
            <el-button size="small" :type="filterStatus === 'CANCELLED' ? 'danger' : ''" @click="filterStatus = 'CANCELLED'; fetchData()">已取消</el-button>
          </div>
        </div>
      </template>

      <el-form :inline="true" class="filter-form">
        <el-form-item label="预约日期">
          <el-date-picker v-model="filterDate" type="date" placeholder="选择日期" value-format="YYYY-MM-DD" @change="fetchData" />
        </el-form-item>
        <el-form-item>
          <el-button @click="filterDate = null; fetchData()">重置</el-button>
        </el-form-item>
      </el-form>

      <el-table :data="list" stripe v-loading="loading" style="width: 100%">
        <el-table-column prop="id" label="编号" width="70" />
        <el-table-column prop="studentId" label="学生ID" width="80" />
        <el-table-column prop="departmentId" label="科室ID" width="80" />
        <el-table-column prop="doctorId" label="医生ID" width="80" />
        <el-table-column prop="appointmentDate" label="预约日期" width="120" />
        <el-table-column label="时段" width="80">
          <template #default="{ row }">{{ TIME_SLOT_MAP[row.timeSlot] || row.timeSlot }}</template>
        </el-table-column>
        <el-table-column prop="symptoms" label="症状" show-overflow-tooltip />
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="APPOINTMENT_STATUS_MAP[row.status]?.type">{{ APPOINTMENT_STATUS_MAP[row.status]?.label || row.status }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="170" />
        <el-table-column label="操作" width="280" fixed="right">
          <template #default="{ row }">
            <el-button v-if="row.status === 'PENDING'" size="small" type="success" @click="handleConfirm(row.id)">确认</el-button>
            <el-button v-if="row.status === 'PENDING'" size="small" type="warning" @click="handleReject(row.id)">拒绝</el-button>
            <el-button v-if="row.status === 'CONFIRMED'" size="small" type="primary" @click="openRecordDialog(row)">创建病历</el-button>
            <el-button v-if="row.status !== 'CANCELLED' && row.status !== 'TREATED'" size="small" type="danger" @click="handleCancel(row.id)">取消</el-button>
            <el-button v-if="row.status === 'TREATED'" size="small" @click="viewRecord(row)">查看病历</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <!-- 创建病历对话框 -->
    <el-dialog v-model="recordDialogVisible" title="创建病历" width="700px" @close="resetRecordForm">
      <el-form ref="recordFormRef" :model="recordForm" :rules="recordRules" label-width="100px">
        <el-form-item label="症状" prop="symptoms">
          <el-input v-model="recordForm.symptoms" type="textarea" :rows="2" placeholder="请输入症状描述" />
        </el-form-item>
        <el-form-item label="诊断" prop="diagnosis">
          <el-input v-model="recordForm.diagnosis" type="textarea" :rows="2" placeholder="请输入诊断结果" />
        </el-form-item>
        <el-form-item label="处理意见" prop="treatment">
          <el-input v-model="recordForm.treatment" type="textarea" :rows="2" placeholder="请输入处理意见" />
        </el-form-item>
        <el-form-item label="用药建议" prop="medication">
          <el-input v-model="recordForm.medication" type="textarea" :rows="2" placeholder="请输入用药建议" />
        </el-form-item>
        <el-form-item label="处方" prop="prescription">
          <el-input v-model="recordForm.prescription" type="textarea" :rows="2" placeholder="请输入处方" />
        </el-form-item>
        <el-form-item label="医嘱" prop="advice">
          <el-input v-model="recordForm.advice" type="textarea" :rows="2" placeholder="请输入医嘱" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="recordDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="recordSaving" @click="handleCreateRecord">创建并完成就诊</el-button>
      </template>
    </el-dialog>

    <!-- 病历详情对话框 -->
    <el-dialog v-model="recordVisible" title="病历详情" width="700px">
      <el-form v-if="record" label-width="100px">
        <el-form-item label="症状">
          <el-input :model-value="record.symptoms" type="textarea" :rows="2" readonly />
        </el-form-item>
        <el-form-item label="诊断">
          <el-input :model-value="record.diagnosis" type="textarea" :rows="2" readonly />
        </el-form-item>
        <el-form-item label="处理意见">
          <el-input :model-value="record.treatment" type="textarea" :rows="2" readonly />
        </el-form-item>
        <el-form-item label="用药">
          <el-input :model-value="record.medication" type="textarea" :rows="2" readonly />
        </el-form-item>
        <el-form-item label="处方">
          <el-input :model-value="record.prescription" type="textarea" :rows="2" readonly />
        </el-form-item>
        <el-form-item label="医嘱">
          <el-input :model-value="record.advice" type="textarea" :rows="2" readonly />
        </el-form-item>
      </el-form>
      <div v-else style="text-align:center;color:#999;padding:40px;">
        暂无病历记录
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { getAllAppointments, confirmAppointment, rejectAppointment, treatAppointment, cancelAppointment, createAppointmentRecord } from '@/api/appointment.js'
import { getRecordByAppointment } from '@/api/medicalRecord.js'
import { APPOINTMENT_STATUS_MAP, TIME_SLOT_MAP } from '@/utils/index.js'
import { ElMessage } from 'element-plus'

const list = ref([])
const loading = ref(false)
const filterStatus = ref('')
const filterDate = ref(null)
const recordVisible = ref(false)
const record = ref(null)

// 创建病历
const recordDialogVisible = ref(false)
const recordSaving = ref(false)
const recordFormRef = ref(null)
const currentAppointmentId = ref(null)
const recordForm = ref({
  symptoms: '', diagnosis: '', treatment: '',
  medication: '', prescription: '', advice: ''
})
const recordRules = {
  symptoms: [{ required: true, message: '请输入症状' }],
  diagnosis: [{ required: true, message: '请输入诊断' }]
}

function openRecordDialog(row) {
  currentAppointmentId.value = row.id
  recordDialogVisible.value = true
}

function resetRecordForm() {
  recordFormRef.value?.resetFields()
  recordForm.value = { symptoms: '', diagnosis: '', treatment: '', medication: '', prescription: '', advice: '' }
}

async function handleCreateRecord() {
  const valid = await recordFormRef.value.validate().catch(() => false)
  if (!valid) return
  recordSaving.value = true
  try {
    await createAppointmentRecord(currentAppointmentId.value, recordForm.value)
    ElMessage.success('病历创建成功')
    recordDialogVisible.value = false
    fetchData()
  } finally {
    recordSaving.value = false
  }
}

async function fetchData() {
  loading.value = true
  try {
    const res = await getAllAppointments(filterStatus.value || null, filterDate.value || null)
    list.value = res.data || []
  } finally {
    loading.value = false
  }
}

async function handleConfirm(id) {
  await confirmAppointment(id)
  ElMessage.success('已确认')
  fetchData()
}

async function handleReject(id) {
  await rejectAppointment(id)
  ElMessage.success('已拒绝')
  fetchData()
}

async function handleTreat(id) {
  await treatAppointment(id)
  ElMessage.success('已标记就诊')
  fetchData()
}

async function handleCancel(id) {
  await cancelAppointment(id)
  ElMessage.success('已取消')
  fetchData()
}

async function viewRecord(row) {
  try {
    const res = await getRecordByAppointment(row.id)
    record.value = res.data
  } catch (e) {
    record.value = null
  }
  recordVisible.value = true
}

onMounted(fetchData)
</script>

<style scoped>
.card-header { display: flex; justify-content: space-between; align-items: center; flex-wrap: wrap; gap: 12px; }
.filter-form { margin-bottom: 16px; }
</style>
