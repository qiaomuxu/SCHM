<template>
  <div>
    <el-card shadow="hover">
      <template #header>
        <div class="card-header">
          <span>病历管理</span>
        </div>
      </template>

      <el-tabs v-model="activeTab" @tab-change="fetchData">
        <el-tab-pane label="已创建病历" name="done">
          <el-table :data="records" stripe v-loading="loading" style="width: 100%">
            <el-table-column prop="id" label="编号" width="70" />
            <el-table-column prop="appointmentId" label="预约编号" width="80" />
            <el-table-column prop="studentId" label="学生ID" width="80" />
            <el-table-column prop="doctorName" label="医生" width="100" />
            <el-table-column prop="departmentName" label="科室" width="120" />
            <el-table-column prop="symptoms" label="症状" show-overflow-tooltip />
            <el-table-column prop="diagnosis" label="诊断" show-overflow-tooltip />
            <el-table-column prop="createTime" label="创建时间" width="170" />
            <el-table-column label="操作" width="100" fixed="right">
              <template #default="{ row }">
                <el-button size="small" @click="showDetail(row)">详情</el-button>
              </template>
            </el-table-column>
          </el-table>
          <el-empty v-if="!records.length && !loading" description="暂无病历记录" />
        </el-tab-pane>

        <el-tab-pane :label="'待处理(' + pendingList.length + ')'" name="pending">
          <el-table :data="pendingList" stripe v-loading="pendingLoading" style="width: 100%">
            <el-table-column prop="id" label="编号" width="70" />
            <el-table-column prop="studentId" label="学生ID" width="80" />
            <el-table-column prop="departmentId" label="科室ID" width="80" />
            <el-table-column prop="doctorId" label="医生ID" width="80" />
            <el-table-column prop="appointmentDate" label="日期" width="120" />
            <el-table-column label="时段" width="80">
              <template #default="{ row }">{{ TIME_SLOT_MAP[row.timeSlot] || row.timeSlot }}</template>
            </el-table-column>
            <el-table-column prop="symptoms" label="症状" show-overflow-tooltip />
            <el-table-column label="状态" width="100">
              <template #default="{ row }">
                <el-tag :type="APPOINTMENT_STATUS_MAP[row.status]?.type">{{ APPOINTMENT_STATUS_MAP[row.status]?.label }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column label="操作" width="200" fixed="right">
              <template #default="{ row }">
                <el-button v-if="row.status === 'PENDING'" size="small" type="success" @click="handleConfirm(row.id)">确认</el-button>
                <el-button v-if="row.status === 'PENDING'" size="small" type="danger" @click="handleReject(row.id)">拒绝</el-button>
                <el-button v-if="row.status === 'CONFIRMED' || row.status === 'TREATED'" size="small" type="primary" @click="openRecordDialog(row)">创建病历</el-button>
              </template>
            </el-table-column>
          </el-table>
          <el-empty v-if="!pendingList.length && !pendingLoading" description="暂无待处理预约" />
        </el-tab-pane>
      </el-tabs>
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
    <el-dialog v-model="detailVisible" title="病历详情" width="700px">
      <template v-if="detail">
        <el-descriptions :column="2" border>
          <el-descriptions-item label="编号" :span="1">{{ detail.id }}</el-descriptions-item>
          <el-descriptions-item label="预约编号" :span="1">{{ detail.appointmentId }}</el-descriptions-item>
          <el-descriptions-item label="学生ID" :span="1">{{ detail.studentId }}</el-descriptions-item>
          <el-descriptions-item label="医生" :span="1">{{ detail.doctorName }}</el-descriptions-item>
          <el-descriptions-item label="科室" :span="1">{{ detail.departmentName }}</el-descriptions-item>
          <el-descriptions-item label="创建时间" :span="1">{{ detail.createTime }}</el-descriptions-item>
        </el-descriptions>
        <el-divider />
        <el-form label-width="80px">
          <el-form-item label="症状"><el-input :model-value="detail.symptoms" type="textarea" :rows="2" readonly /></el-form-item>
          <el-form-item label="诊断"><el-input :model-value="detail.diagnosis" type="textarea" :rows="2" readonly /></el-form-item>
          <el-form-item label="处理意见"><el-input :model-value="detail.treatment" type="textarea" :rows="2" readonly /></el-form-item>
          <el-form-item label="用药"><el-input :model-value="detail.medication" type="textarea" :rows="2" readonly /></el-form-item>
          <el-form-item label="处方"><el-input :model-value="detail.prescription" type="textarea" :rows="2" readonly /></el-form-item>
          <el-form-item label="医嘱"><el-input :model-value="detail.advice" type="textarea" :rows="2" readonly /></el-form-item>
        </el-form>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { getAllAppointments, createAppointmentRecord, confirmAppointment, rejectAppointment } from '@/api/appointment.js'
import { getRecordByAppointment } from '@/api/medicalRecord.js'
import { APPOINTMENT_STATUS_MAP, TIME_SLOT_MAP } from '@/utils/index.js'
import { ElMessage } from 'element-plus'

const activeTab = ref('pending')
const records = ref([])
const pendingList = ref([])
const loading = ref(false)
const pendingLoading = ref(false)
const detailVisible = ref(false)
const detail = ref(null)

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

async function fetchData() {
  if (activeTab.value === 'done') {
    await fetchRecords()
  } else {
    await fetchPending()
  }
}

async function fetchRecords() {
  loading.value = true
  try {
    const res = await getAllAppointments('TREATED', null)
    const appointments = res.data || []
    const list = []
    for (const apt of appointments) {
      try {
        const recordRes = await getRecordByAppointment(apt.id)
        if (recordRes.data) list.push(recordRes.data)
      } catch (e) { /* 跳过 */ }
    }
    records.value = list
  } finally {
    loading.value = false
  }
}

async function fetchPending() {
  pendingLoading.value = true
  try {
    // 获取 PENDING、CONFIRMED 和 TREATED 的预约（且没有病历的）
    const [pendingRes, confirmedRes, treatedRes] = await Promise.all([
      getAllAppointments('PENDING', null),
      getAllAppointments('CONFIRMED', null),
      getAllAppointments('TREATED', null)
    ])
    const all = [...(pendingRes.data || []), ...(confirmedRes.data || []), ...(treatedRes.data || [])]
    // 过滤掉已有病历的
    const result = []
    for (const apt of all) {
      try {
        const recordRes = await getRecordByAppointment(apt.id)
        if (!recordRes.data) result.push(apt)
      } catch (e) {
        result.push(apt)
      }
    }
    pendingList.value = result
  } finally {
    pendingLoading.value = false
  }
}

function showDetail(row) {
  detail.value = row
  detailVisible.value = true
}

async function handleConfirm(id) {
  await confirmAppointment(id)
  ElMessage.success('已确认')
  fetchPending()
}

async function handleReject(id) {
  await rejectAppointment(id)
  ElMessage.success('已拒绝')
  fetchPending()
}

function openRecordDialog(row) {
  currentAppointmentId.value = row.id
  recordForm.value.symptoms = row.symptoms || ''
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
    fetchPending()
  } finally {
    recordSaving.value = false
  }
}

onMounted(fetchData)
</script>

<style scoped>
.card-header { display: flex; justify-content: space-between; align-items: center; }
</style>
