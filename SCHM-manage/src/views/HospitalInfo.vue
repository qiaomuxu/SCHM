<template>
  <div>
    <el-card shadow="hover">
      <template #header>
        <span>医院信息设置</span>
      </template>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="120px" style="max-width: 600px;">
        <el-form-item label="医院名称" prop="name">
          <el-input v-model="form.name" placeholder="请输入医院名称" />
        </el-form-item>
        <el-form-item label="地址" prop="address">
          <el-input v-model="form.address" placeholder="请输入地址" />
        </el-form-item>
        <el-form-item label="联系电话" prop="phone">
          <el-input v-model="form.phone" placeholder="请输入联系电话" />
        </el-form-item>
        <el-form-item label="简介" prop="description">
          <el-input v-model="form.description" type="textarea" :rows="3" placeholder="请输入医院简介" />
        </el-form-item>
        <el-form-item label="工作时间" prop="workTime">
          <el-input v-model="form.workTime" placeholder="如：周一至周五 8:00-17:00" />
        </el-form-item>
        <el-form-item label="预约规则" prop="registrationRule">
          <el-input-number v-model="form.registrationRule" :min="1" :max="30" placeholder="可提前几天预约" />
          <span style="margin-left:8px;color:#999;">可提前预约天数</span>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" :loading="saving" @click="handleSave">保存设置</el-button>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { getHospitalInfo, updateHospitalInfo } from '@/api/hospital.js'
import { ElMessage } from 'element-plus'

const formRef = ref(null)
const saving = ref(false)
const form = ref({
  name: '',
  address: '',
  phone: '',
  description: '',
  workTime: '',
  registrationRule: 7
})

const rules = {
  name: [{ required: true, message: '请输入医院名称', trigger: 'blur' }],
  phone: [{ required: true, message: '请输入联系电话', trigger: 'blur' }]
}

async function fetchData() {
  try {
    const res = await getHospitalInfo()
    if (res.data) {
      form.value = { ...res.data }
    }
  } catch (e) { /* ignore */ }
}

async function handleSave() {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return
  saving.value = true
  try {
    await updateHospitalInfo(form.value)
    ElMessage.success('保存成功')
  } finally {
    saving.value = false
  }
}

onMounted(fetchData)
</script>
